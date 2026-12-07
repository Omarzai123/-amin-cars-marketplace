package com.amincars.service;

import com.amincars.domain.listing.Listing;
import com.amincars.domain.listing.ListingMedia;
import com.amincars.domain.listing.ListingStatus;
import com.amincars.domain.listing.ModerationStatus;
import com.amincars.domain.user.SellerProfile;
import com.amincars.domain.user.UserAccount;
import com.amincars.domain.vehicle.Vehicle;
import com.amincars.dto.listing.ListingRequest;
import com.amincars.dto.listing.ListingView;
import com.amincars.dto.listing.MediaView;
import com.amincars.dto.listing.SellerSummary;
import com.amincars.dto.listing.VehicleView;
import com.amincars.infrastructure.config.AminCarsProperties;
import com.amincars.infrastructure.exception.BusinessRuleException;
import com.amincars.infrastructure.exception.DuplicateResourceException;
import com.amincars.infrastructure.exception.ResourceNotFoundException;
import com.amincars.repository.ListingMediaRepository;
import com.amincars.repository.ListingRepository;
import com.amincars.repository.ListingSpecifications;
import com.amincars.repository.UserAccountRepository;
import com.amincars.repository.VehicleRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class ListingService {

    private static final List<ListingStatus> ACTIVE_STATUSES = List.of(
            ListingStatus.DRAFT,
            ListingStatus.PENDING_REVIEW,
            ListingStatus.PUBLISHED,
            ListingStatus.PAUSED,
            ListingStatus.RESERVED);

    private static final Map<ListingStatus, Set<ListingStatus>> ALLOWED_TRANSITIONS = new EnumMap<>(ListingStatus.class);

    static {
        ALLOWED_TRANSITIONS.put(ListingStatus.DRAFT, EnumSet.of(
                ListingStatus.PENDING_REVIEW, ListingStatus.PUBLISHED, ListingStatus.DELETED));
        ALLOWED_TRANSITIONS.put(ListingStatus.PENDING_REVIEW, EnumSet.of(
                ListingStatus.PUBLISHED, ListingStatus.REJECTED, ListingStatus.DELETED));
        ALLOWED_TRANSITIONS.put(ListingStatus.PUBLISHED, EnumSet.of(
                ListingStatus.PAUSED, ListingStatus.RESERVED, ListingStatus.SOLD,
                ListingStatus.EXPIRED, ListingStatus.ARCHIVED, ListingStatus.DELETED));
        ALLOWED_TRANSITIONS.put(ListingStatus.PAUSED, EnumSet.of(
                ListingStatus.PUBLISHED, ListingStatus.DELETED));
        ALLOWED_TRANSITIONS.put(ListingStatus.RESERVED, EnumSet.of(
                ListingStatus.PUBLISHED, ListingStatus.SOLD, ListingStatus.DELETED));
        ALLOWED_TRANSITIONS.put(ListingStatus.SOLD, EnumSet.of(
                ListingStatus.ARCHIVED, ListingStatus.DELETED));
        ALLOWED_TRANSITIONS.put(ListingStatus.EXPIRED, EnumSet.of(
                ListingStatus.PUBLISHED, ListingStatus.ARCHIVED, ListingStatus.DELETED));
        ALLOWED_TRANSITIONS.put(ListingStatus.ARCHIVED, EnumSet.of(
                ListingStatus.PUBLISHED, ListingStatus.DELETED));
        ALLOWED_TRANSITIONS.put(ListingStatus.REJECTED, EnumSet.of(
                ListingStatus.DRAFT, ListingStatus.DELETED));
        ALLOWED_TRANSITIONS.put(ListingStatus.DELETED, EnumSet.noneOf(ListingStatus.class));
    }

    private final ListingRepository listingRepository;
    private final VehicleRepository vehicleRepository;
    private final UserAccountRepository userRepository;
    private final ListingMediaRepository listingMediaRepository;
    private final AminCarsProperties properties;

    public ListingService(ListingRepository listingRepository, VehicleRepository vehicleRepository,
                          UserAccountRepository userRepository, ListingMediaRepository listingMediaRepository,
                          AminCarsProperties properties) {
        this.listingRepository = listingRepository;
        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
        this.listingMediaRepository = listingMediaRepository;
        this.properties = properties;
    }

    @Transactional
    public ListingView create(String email, ListingRequest req) {
        UserAccount seller = currentUser(email);
        Vehicle vehicle = vehicleRepository.findById(req.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("VEHICLE_NOT_FOUND", "Vehicle not found"));
        if (vehicle.isDeleted()) {
            throw new ResourceNotFoundException("VEHICLE_NOT_FOUND", "Vehicle not found");
        }
        if (!vehicle.getOwnerId().equals(seller.getId())) {
            throw new AccessDeniedException("You can only list your own vehicles");
        }
        if (listingRepository.existsByVehicleIdAndStatusIn(vehicle.getId(), ACTIVE_STATUSES)) {
            throw new DuplicateResourceException("LISTING_ALREADY_EXISTS",
                    "An active listing already exists for this vehicle");
        }

        Listing listing = new Listing(vehicle.getId(), seller, req.title());
        listing.setDescription(req.description());
        listing.setPriceAmount(req.priceAmount());
        listing.setCurrency(normalizeCurrency(req.currency()));
        listing.setNegotiable(Boolean.TRUE.equals(req.negotiable()));
        listing.setProvince(req.province());
        listing.setDistrict(req.district());
        listing.setLatitude(req.latitude());
        listing.setLongitude(req.longitude());
        listing.setStatus(ListingStatus.DRAFT);
        listing.setModerationStatus(properties.getListing().isModerationEnabled()
                ? ModerationStatus.PENDING
                : ModerationStatus.NONE);
        return toView(listingRepository.save(listing));
    }

    @Transactional(readOnly = true)
    public ListingView getPublic(Long id) {
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("LISTING_NOT_FOUND", "Listing not found"));
        if (!listing.getStatus().isPubliclyVisible()) {
            throw new ResourceNotFoundException("LISTING_NOT_FOUND", "Listing not found");
        }
        if (properties.getListing().isModerationEnabled()
                && listing.getModerationStatus() != ModerationStatus.APPROVED) {
            throw new ResourceNotFoundException("LISTING_NOT_FOUND", "Listing not found");
        }
        return toView(listing);
    }

    @Transactional(readOnly = true)
    public Page<ListingView> search(Long makeId, Long modelId, String fuelType, String transmission,
                                    String color, Integer minYear, Integer maxYear,
                                    BigDecimal minPrice, BigDecimal maxPrice, String province,
                                    ListingStatus status, Pageable pageable) {
        Specification<Listing> spec = Specification.allOf(
                ListingSpecifications.notDeleted(),
                ListingSpecifications.publiclyVisible(properties.getListing().isModerationEnabled()),
                ListingSpecifications.vehicleFilters(makeId, modelId, fuelType, transmission, color, minYear, maxYear),
                ListingSpecifications.priceBetween(minPrice, maxPrice),
                ListingSpecifications.province(province),
                ListingSpecifications.status(status));
        return listingRepository.findAll(spec, pageable).map(this::toView);
    }

    @Transactional(readOnly = true)
    public Page<ListingView> myListings(String email, Pageable pageable) {
        Long sellerId = currentUser(email).getId();
        Specification<Listing> spec = Specification.allOf(
                ListingSpecifications.notDeleted(),
                ListingSpecifications.sellerId(sellerId));
        return listingRepository.findAll(spec, pageable).map(this::toView);
    }

    @Transactional
    public ListingView update(String email, Long id, ListingRequest req) {
        Listing listing = ownedListing(email, id);
        if (!listing.getStatus().isEditableBySeller()) {
            throw new BusinessRuleException("LISTING_NOT_EDITABLE",
                    "This listing can no longer be edited");
        }
        listing.setTitle(req.title());
        listing.setDescription(req.description());
        listing.setPriceAmount(req.priceAmount());
        listing.setCurrency(normalizeCurrency(req.currency()));
        listing.setNegotiable(Boolean.TRUE.equals(req.negotiable()));
        listing.setProvince(req.province());
        listing.setDistrict(req.district());
        listing.setLatitude(req.latitude());
        listing.setLongitude(req.longitude());
        return toView(listingRepository.save(listing));
    }

    @Transactional
    public ListingView changeStatus(String email, Long id, ListingStatus target) {
        Listing listing = ownedListing(email, id);
        if (listing.getStatus() == target) {
            return toView(listing);
        }
        Set<ListingStatus> allowed = ALLOWED_TRANSITIONS.getOrDefault(listing.getStatus(),
                EnumSet.noneOf(ListingStatus.class));
        if (!allowed.contains(target)) {
            throw new BusinessRuleException("INVALID_STATUS_TRANSITION",
                    "Cannot change status from " + listing.getStatus() + " to " + target);
        }
        listing.setStatus(target);
        applyStatusTimestamps(listing, target);
        return toView(listingRepository.save(listing));
    }

    @Transactional
    public void delete(String email, Long id) {
        Listing listing = ownedListing(email, id);
        listing.setStatus(ListingStatus.DELETED);
        listingRepository.save(listing);
    }

    @Transactional
    public ListingView duplicate(String email, Long id) {
        Listing source = ownedListing(email, id);
        String copyTitle = source.getTitle() + " (Copy)";
        if (copyTitle.length() > 255) {
            copyTitle = copyTitle.substring(0, 255);
        }
        Listing copy = new Listing(source.getVehicleId(), source.getSeller(), copyTitle);
        copy.setDescription(source.getDescription());
        copy.setPriceAmount(source.getPriceAmount());
        copy.setCurrency(source.getCurrency());
        copy.setNegotiable(source.isNegotiable());
        copy.setProvince(source.getProvince());
        copy.setDistrict(source.getDistrict());
        copy.setLatitude(source.getLatitude());
        copy.setLongitude(source.getLongitude());
        copy.setStatus(ListingStatus.DRAFT);
        copy.setModerationStatus(properties.getListing().isModerationEnabled()
                ? ModerationStatus.PENDING
                : ModerationStatus.NONE);
        return toView(listingRepository.save(copy));
    }

    private Listing ownedListing(String email, Long id) {
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("LISTING_NOT_FOUND", "Listing not found"));
        Long ownerId = currentUser(email).getId();
        if (!listing.getSeller().getId().equals(ownerId)) {
            throw new AccessDeniedException("You can only modify your own listings");
        }
        return listing;
    }

    private UserAccount currentUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("USER_NOT_FOUND", "User not found"));
    }

    private void applyStatusTimestamps(Listing listing, ListingStatus target) {
        Instant now = Instant.now();
        switch (target) {
            case PUBLISHED -> {
                if (listing.getPublishedAt() == null) {
                    listing.setPublishedAt(now);
                }
            }
            case PAUSED -> listing.setPausedAt(now);
            case ARCHIVED -> listing.setArchivedAt(now);
            default -> {
                // no timestamp side effects for other transitions
            }
        }
    }

    private MediaView toMediaView(ListingMedia media) {
        return new MediaView(
                media.getId(),
                media.getPublicId(),
                media.getMediaType().name(),
                media.getContentType(),
                media.getSortOrder(),
                media.isCover());
    }

    private String normalizeCurrency(String currency) {
        return (currency == null || currency.isBlank()) ? "AFN" : currency.toUpperCase();
    }

    private ListingView toView(Listing listing) {
        Vehicle vehicle = vehicleRepository.findById(listing.getVehicleId()).orElse(null);
        VehicleView vehicleView = vehicle == null ? null : new VehicleView(
                vehicle.getId(), vehicle.getPublicId(), vehicle.getMakeId(), vehicle.getModelId(),
                vehicle.getYear(), vehicle.getEngine(), vehicle.getTransmission(), vehicle.getFuelType(),
                vehicle.getMileageKm(), vehicle.getColor(), vehicle.getVin());

        List<ListingMedia> media = listingMediaRepository.findByListingIdOrderBySortOrderAsc(listing.getId());
        List<MediaView> images = media.stream().map(this::toMediaView).toList();
        MediaView primary = media.stream()
                .filter(ListingMedia::isCover)
                .findFirst()
                .map(this::toMediaView)
                .orElse(null);

        UserAccount seller = listing.getSeller();
        boolean dealerVerified = false;
        SellerProfile profile = seller.getSellerProfile();
        dealerVerified = profile != null && profile.isVerified();
        SellerSummary sellerSummary = new SellerSummary(seller.getPublicId(), seller.getFullName(), dealerVerified);

        return new ListingView(
                listing.getId(), listing.getPublicId(), listing.getTitle(), listing.getDescription(),
                listing.getPriceAmount(), listing.getCurrency(), listing.isNegotiable(),
                listing.getProvince(), listing.getDistrict(), listing.getLatitude(), listing.getLongitude(),
                listing.getStatus().name(), listing.getModerationStatus().name(),
                listing.getExpiresAt(), listing.getPublishedAt(), listing.getCreatedAt(),
                vehicleView, images, primary, sellerSummary);
    }
}
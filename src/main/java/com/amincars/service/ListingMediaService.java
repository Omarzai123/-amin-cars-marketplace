package com.amincars.service;

import com.amincars.domain.listing.Listing;
import com.amincars.domain.listing.ListingMedia;
import com.amincars.domain.listing.ListingStatus;
import com.amincars.domain.listing.MediaType;
import com.amincars.domain.user.UserAccount;
import com.amincars.infrastructure.config.AminCarsProperties;
import com.amincars.infrastructure.exception.BusinessRuleException;
import com.amincars.infrastructure.exception.ResourceNotFoundException;
import com.amincars.repository.ListingMediaRepository;
import com.amincars.repository.ListingRepository;
import com.amincars.repository.UserAccountRepository;
import com.amincars.storage.ObjectStorage;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

/**
 * Media operations for the Listing aggregate.
 *
 * <p>Media is stored in the {@code listing_media} table and the binary payload in
 * the configured {@@link ObjectStorage}. The storage write happens before the
 * database insert; if the insert fails the stored object is removed so no orphaned
 * file is left behind.</p>
 */
@Service
public class ListingMediaService {

    private final ListingMediaRepository mediaRepository;
    private final ListingRepository listingRepository;
    private final UserAccountRepository userRepository;
    private final AminCarsProperties properties;
    private final ObjectStorage storage;

    public ListingMediaService(ListingMediaRepository mediaRepository, ListingRepository listingRepository,
                               UserAccountRepository userRepository, AminCarsProperties properties,
                               ObjectStorage storage) {
        this.mediaRepository = mediaRepository;
        this.listingRepository = listingRepository;
        this.userRepository = userRepository;
        this.properties = properties;
        this.storage = storage;
    }

    @Transactional
    public ListingMedia upload(String email, Long listingId, MultipartFile file, MediaType type) {
        UserAccount seller = currentUser(email);
        Listing listing = ownedListing(listingId, seller);

        validate(file, type);

        long existing = mediaRepository.countByListingIdAndMediaType(listingId, type);
        int limit = limitFor(type);
        if (existing >= limit) {
            throw new BusinessRuleException("MEDIA_LIMIT_REACHED",
                    "Maximum number of " + type.name().toLowerCase() + " files reached");
        }

        String key = "listings/" + listingId + "/" + UUID.randomUUID();
        byte[] data;
        try {
            data = file.getBytes();
        } catch (IOException e) {
            throw new BusinessRuleException("INVALID_FILE", "The uploaded file could not be read");
        }

        storage.put(key, data, file.getContentType());

        ListingMedia media;
        try {
            media = mediaRepository.save(new ListingMedia(
                    listingId, type, key, file.getContentType(), file.getSize(), (int) existing, existing == 0));
        } catch (RuntimeException e) {
            storage.delete(key);
            throw e;
        }
        return media;
    }

    @Transactional(readOnly = true)
    public List<ListingMedia> list(String email, Long listingId) {
        UserAccount seller = currentUser(email);
        ownedListing(listingId, seller);
        return mediaRepository.findByListingIdOrderBySortOrderAsc(listingId);
    }

    @Transactional
    public void delete(String email, Long listingId, Long mediaId) {
        UserAccount seller = currentUser(email);
        ownedListing(listingId, seller);
        ListingMedia media = ownedMedia(listingId, mediaId);

        storage.delete(media.getStorageKey());
        mediaRepository.delete(media);

        if (media.isCover()) {
            promoteFirstCover(listingId);
        }
    }

    @Transactional
    public ListingMedia setPrimary(String email, Long listingId, Long mediaId) {
        UserAccount seller = currentUser(email);
        ownedListing(listingId, seller);
        ListingMedia media = ownedMedia(listingId, mediaId);

        List<ListingMedia> all = mediaRepository.findByListingIdOrderBySortOrderAsc(listingId);
        for (ListingMedia item : all) {
            item.setCover(item.getId().equals(media.getId()));
        }
        mediaRepository.saveAll(all);
        return media;
    }

    private void promoteFirstCover(Long listingId) {
        List<ListingMedia> remaining = mediaRepository.findByListingIdOrderBySortOrderAsc(listingId);
        if (remaining.isEmpty()) {
            return;
        }
        ListingMedia next = remaining.get(0);
        next.setCover(true);
        mediaRepository.save(next);
    }

    private Listing ownedListing(Long listingId, UserAccount seller) {
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new ResourceNotFoundException("LISTING_NOT_FOUND", "Listing not found"));
        if (listing.getStatus() == ListingStatus.DELETED) {
            throw new ResourceNotFoundException("LISTING_NOT_FOUND", "Listing not found");
        }
        if (!listing.getSeller().getId().equals(seller.getId())) {
            throw new AccessDeniedException("You can only modify your own listings");
        }
        return listing;
    }

    private ListingMedia ownedMedia(Long listingId, Long mediaId) {
        ListingMedia media = mediaRepository.findById(mediaId)
                .orElseThrow(() -> new ResourceNotFoundException("MEDIA_NOT_FOUND", "Media not found"));
        if (!media.getListingId().equals(listingId)) {
            throw new ResourceNotFoundException("MEDIA_NOT_FOUND", "Media not found");
        }
        return media;
    }

    private UserAccount currentUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("USER_NOT_FOUND", "User not found"));
    }

    private void validate(MultipartFile file, MediaType type) {
        if (file == null || file.isEmpty()) {
            throw new BusinessRuleException("INVALID_FILE", "A file is required");
        }
        String contentType = file.getContentType();
        if (type == MediaType.IMAGE && (contentType == null || !contentType.startsWith("image/"))) {
            throw new BusinessRuleException("INVALID_FILE_TYPE", "Only image files are allowed");
        }
        if (type == MediaType.VIDEO && (contentType == null || !contentType.startsWith("video/"))) {
            throw new BusinessRuleException("INVALID_FILE_TYPE", "Only video files are allowed");
        }
        if (file.getSize() > limitBytesFor(type)) {
            throw new BusinessRuleException("FILE_TOO_LARGE", "The file exceeds the maximum allowed size");
        }
    }

    private int limitFor(MediaType type) {
        return type == MediaType.IMAGE
                ? properties.getListing().getMaxImages()
                : properties.getListing().getMaxVideos();
    }

    private long limitBytesFor(MediaType type) {
        return type == MediaType.IMAGE
                ? properties.getListing().getMaxImageBytes()
                : properties.getListing().getMaxVideoBytes();
    }
}
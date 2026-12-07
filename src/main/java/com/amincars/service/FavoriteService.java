package com.amincars.service;

import com.amincars.domain.listing.Listing;
import com.amincars.domain.listing.ListingStatus;
import com.amincars.domain.vehicle.Favorite;
import com.amincars.infrastructure.exception.DuplicateResourceException;
import com.amincars.infrastructure.exception.ResourceNotFoundException;
import com.amincars.repository.FavoriteRepository;
import com.amincars.repository.ListingRepository;
import com.amincars.repository.UserAccountRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final UserAccountRepository userRepository;
    private final ListingRepository listingRepository;

    public FavoriteService(FavoriteRepository favoriteRepository, UserAccountRepository userRepository,
                           ListingRepository listingRepository) {
        this.favoriteRepository = favoriteRepository;
        this.userRepository = userRepository;
        this.listingRepository = listingRepository;
    }

    private Long userId(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("USER_NOT_FOUND", "User not found"))
                .getId();
    }

    @Transactional
    public Favorite add(String email, Long listingId) {
        Long uid = userId(email);
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new ResourceNotFoundException("LISTING_NOT_FOUND", "Listing not found"));
        if (listing.getStatus() == ListingStatus.DELETED) {
            throw new ResourceNotFoundException("LISTING_NOT_FOUND", "Listing not found");
        }
        if (favoriteRepository.existsByUserIdAndListingId(uid, listingId)) {
            throw new DuplicateResourceException("ALREADY_FAVORITED", "Listing already favorited");
        }
        return favoriteRepository.save(new Favorite(uid, listingId));
    }

    @Transactional
    public void remove(String email, Long listingId) {
        favoriteRepository.deleteByUserIdAndListingId(userId(email), listingId);
    }

    public Page<Favorite> list(String email, Pageable pageable) {
        return favoriteRepository.findByUserId(userId(email), pageable);
    }

    public boolean isFavorite(String email, Long listingId) {
        return favoriteRepository.existsByUserIdAndListingId(userId(email), listingId);
    }
}
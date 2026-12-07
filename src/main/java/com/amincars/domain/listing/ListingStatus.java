package com.amincars.domain.listing;

public enum ListingStatus {
    DRAFT,
    PENDING_REVIEW,
    PUBLISHED,
    PAUSED,
    RESERVED,
    SOLD,
    EXPIRED,
    ARCHIVED,
    REJECTED,
    DELETED;

    public boolean allowsNewOffers() {
        return this == PUBLISHED;
    }

    public boolean isEditableBySeller() {
        return this != DELETED && this != SOLD;
    }

    public boolean isPubliclyVisible() {
        return this == PUBLISHED || this == RESERVED;
    }

    public boolean isActiveInventory() {
        return this == DRAFT
                || this == PENDING_REVIEW
                || this == PUBLISHED
                || this == PAUSED
                || this == RESERVED;
    }
}

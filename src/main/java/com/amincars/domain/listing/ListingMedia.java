package com.amincars.domain.listing;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/**
 * Media attached to a Listing.
 *
 * <p>Mapped to the {@code listing_media} table. Media is owned by the Listing
 * aggregate (the sellable advertisement), not by the Vehicle. The physical
 * record (Vehicle) never owns media directly; a Listing references a Vehicle and
 * owns the media that presents it.</p>
 */
@Entity
@Table(name = "listing_media")
public class ListingMedia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "public_id", nullable = false, unique = true, length = 36, updatable = false, columnDefinition = "CHAR(36)")
    private String publicId;

    @Column(name = "listing_id", nullable = false)
    private Long listingId;

    @Enumerated(EnumType.STRING)
    @Column(name = "media_type", nullable = false, length = 16)
    private MediaType mediaType;

    @Column(name = "storage_key", nullable = false, length = 512)
    private String storageKey;

    @Column(name = "content_type", nullable = false, length = 128)
    private String contentType;

    @Column(name = "byte_size", nullable = false)
    private long byteSize;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    @Column(name = "is_cover", nullable = false)
    private boolean cover;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected ListingMedia() {
    }

    public ListingMedia(Long listingId, MediaType mediaType, String storageKey, String contentType,
                        long byteSize, int sortOrder, boolean cover) {
        this.listingId = listingId;
        this.mediaType = mediaType;
        this.storageKey = storageKey;
        this.contentType = contentType;
        this.byteSize = byteSize;
        this.sortOrder = sortOrder;
        this.cover = cover;
    }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        if (createdAt == null) {
            createdAt = now;
        }
        if (publicId == null) {
            publicId = UUID.randomUUID().toString();
        }
    }

    public Long getId() {
        return id;
    }

    public String getPublicId() {
        return publicId;
    }

    public Long getListingId() {
        return listingId;
    }

    public MediaType getMediaType() {
        return mediaType;
    }

    public String getStorageKey() {
        return storageKey;
    }

    public String getContentType() {
        return contentType;
    }

    public long getByteSize() {
        return byteSize;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public boolean isCover() {
        return cover;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setCover(boolean cover) {
        this.cover = cover;
    }
}
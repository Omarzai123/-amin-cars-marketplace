package com.amincars.domain.messaging;

import com.amincars.domain.shared.PublicAuditedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "conversations")
public class Conversation extends PublicAuditedEntity {

    @Column(name = "buyer_id", nullable = false)
    private Long buyerId;

    @Column(name = "seller_id", nullable = false)
    private Long sellerId;

    @Column(name = "listing_id", nullable = false)
    private Long listingId;

    protected Conversation() {
    }

    public Conversation(Long buyerId, Long sellerId, Long listingId) {
        this.buyerId = buyerId;
        this.sellerId = sellerId;
        this.listingId = listingId;
    }

    public Long getBuyerId() { return buyerId; }
    public Long getSellerId() { return sellerId; }
    public Long getListingId() { return listingId; }
}

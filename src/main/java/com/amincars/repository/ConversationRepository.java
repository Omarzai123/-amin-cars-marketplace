package com.amincars.repository;

import com.amincars.domain.messaging.Conversation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {
    Page<Conversation> findByBuyerIdOrSellerId(Long buyerId, Long sellerId, Pageable pageable);
}

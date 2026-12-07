package com.amincars.service;

import com.amincars.domain.messaging.Conversation;
import com.amincars.domain.messaging.Message;
import com.amincars.infrastructure.exception.ResourceNotFoundException;
import com.amincars.repository.ConversationRepository;
import com.amincars.repository.MessageRepository;
import com.amincars.repository.UserAccountRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MessagingService {

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final UserAccountRepository userRepository;

    public MessagingService(ConversationRepository conversationRepository, MessageRepository messageRepository,
                            UserAccountRepository userRepository) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
    }

    private Long userId(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"))
                .getId();
    }

    @Transactional
    public Conversation startConversation(String email, Long sellerId, Long listingId) {
        Long buyerId = userId(email);
        return conversationRepository.save(new Conversation(buyerId, sellerId, listingId));
    }

    public Page<Conversation> myConversations(String email, Pageable pageable) {
        Long uid = userId(email);
        return conversationRepository.findByBuyerIdOrSellerId(uid, uid, pageable);
    }

    public Page<Message> messages(Long conversationId, Pageable pageable) {
        Conversation conv = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException("CONVERSATION_NOT_FOUND", "Conversation not found"));
        String principalName = SecurityContextHolder.getContext().getAuthentication() != null
                ? SecurityContextHolder.getContext().getAuthentication().getName()
                : null;
        if (principalName == null) {
            throw new AccessDeniedException("Authentication required");
        }
        Long uid = userId(principalName);
        if (!conv.getBuyerId().equals(uid) && !conv.getSellerId().equals(uid)) {
            throw new AccessDeniedException("Not a participant");
        }
        return messageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId, pageable);
    }

    @Transactional
    public Message send(String email, Long conversationId, String content) {
        Long senderId = userId(email);
        Conversation conv = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException("CONVERSATION_NOT_FOUND", "Conversation not found"));
        if (!conv.getBuyerId().equals(senderId) && !conv.getSellerId().equals(senderId)) {
            throw new AccessDeniedException("Not a participant");
        }
        return messageRepository.save(new Message(conversationId, senderId, content));
    }

    @Transactional
    public void markRead(Long conversationId) {
        Conversation conv = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException("CONVERSATION_NOT_FOUND", "Conversation not found"));
        String principalName = SecurityContextHolder.getContext().getAuthentication() != null
                ? SecurityContextHolder.getContext().getAuthentication().getName()
                : null;
        if (principalName == null) {
            throw new AccessDeniedException("Authentication required");
        }
        Long uid = userId(principalName);
        if (!conv.getBuyerId().equals(uid) && !conv.getSellerId().equals(uid)) {
            throw new AccessDeniedException("Not a participant");
        }
        Page<Message> msgs = messageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId, Pageable.unpaged());
        for (Message m : msgs) {
            if (!m.isRead()) m.markRead();
        }
        messageRepository.saveAll(msgs);
    }
}

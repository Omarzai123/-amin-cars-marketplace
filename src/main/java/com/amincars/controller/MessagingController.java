package com.amincars.controller;

import com.amincars.domain.messaging.Conversation;
import com.amincars.domain.messaging.Message;
import com.amincars.service.MessagingService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/conversations")
@Validated
public class MessagingController {

    private final MessagingService messagingService;

    public MessagingController(MessagingService messagingService) {
        this.messagingService = messagingService;
    }

    @PostMapping
    public ResponseEntity<Conversation> start(Authentication auth, @RequestBody StartConversationRequest req) {
        return ResponseEntity.ok(messagingService.startConversation(auth.getName(), req.sellerId(), req.listingId()));
    }

    @GetMapping
    public ResponseEntity<Page<Conversation>> list(Authentication auth,
                                                  @RequestParam(defaultValue = "0") int page,
                                                  @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(messagingService.myConversations(auth.getName(), PageRequest.of(page, size)));
    }

    @GetMapping("/{conversationId}/messages")
    public ResponseEntity<Page<Message>> messages(@PathVariable Long conversationId,
                                                 @RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "50") int size) {
        return ResponseEntity.ok(messagingService.messages(conversationId, PageRequest.of(page, size)));
    }

    @PostMapping("/{conversationId}/messages")
    public ResponseEntity<Message> send(Authentication auth, @PathVariable Long conversationId,
                                       @Valid @RequestBody SendMessageRequest req) {
        return ResponseEntity.ok(messagingService.send(auth.getName(), conversationId, req.content()));
    }

    @PatchMapping("/{conversationId}/read")
    public ResponseEntity<Void> read(@PathVariable Long conversationId) {
        messagingService.markRead(conversationId);
        return ResponseEntity.noContent().build();
    }

    public record StartConversationRequest(Long sellerId, Long listingId) {}

    public record SendMessageRequest(@NotBlank String content) {}
}

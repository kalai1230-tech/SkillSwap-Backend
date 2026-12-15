package com.skillswap.backend.controller;

import com.skillswap.backend.Message;
import com.skillswap.backend.repository.MessageRepository;

import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/api/messages")
@CrossOrigin(origins = "*")
public class MessageController {

    private final MessageRepository messageRepository;

    public MessageController(MessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    // Send Message
    @PostMapping
    public Message sendMessage(@RequestBody Message message) {

        message.setSentAt(LocalDateTime.now().toString());
        message.setRead(false);
        return messageRepository.save(message);
    }

    // Get Chat Messages
    @GetMapping
    public List<Message> getMessages(
            @RequestParam Long user1,
            @RequestParam Long user2) {

        return messageRepository
                .findBySenderIdAndReceiverIdOrReceiverIdAndSenderId(
                        user1, user2, user1, user2
                );
    }
    // Get Unread Message Count
    @GetMapping("/unread-count")
    public long getUnreadCount(@RequestParam Long userId) {
        return messageRepository.countUnreadMessages(userId);
    }
    // Mark Messages As Read
    @PutMapping("/mark-read")
    public ResponseEntity<Void> markMessagesAsRead(
            @RequestParam Long receiverId,
            @RequestParam Long senderId) {

        messageRepository.markMessagesAsRead(receiverId, senderId);

        return ResponseEntity.noContent().build();
    }
    // Delete Own Message
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMessage(
            @PathVariable Long id,
            @RequestParam Long senderId) {

        return messageRepository.findById(id)
                .map(message -> {
                    if (!message.getSenderId().equals(senderId)) {
                        return ResponseEntity.status(403).<Void>build();
                    }

                    messageRepository.delete(message);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
    // Edit Own Message
    @PutMapping("/{id}")
    public ResponseEntity<Message> editMessage(
            @PathVariable Long id,
            @RequestParam Long senderId,
            @RequestBody Message updatedMessage) {

        return messageRepository.findById(id)
                .map(message -> {

                    if (!message.getSenderId().equals(senderId)) {
                        return ResponseEntity.status(403)
                                .<Message>build();
                    }

                    message.setMessageText(updatedMessage.getMessageText());

                    Message savedMessage = messageRepository.save(message);

                    return ResponseEntity.ok(savedMessage);
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
package com.roomsync.messaging.application;

import com.roomsync.messaging.MessageReceivedEvent;
import com.roomsync.messaging.domain.Conversation;
import com.roomsync.messaging.domain.ConversationRepository;
import com.roomsync.messaging.domain.Message;
import com.roomsync.messaging.domain.MessageRepository;
import com.roomsync.shared.exception.SystemException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final ChatLimitsService chatLimitsService;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public Message sendMessage(String senderId, String recipientId, String content) {
        UUID senderUUID = UUID.fromString(senderId);
        UUID recipientUUID = UUID.fromString(recipientId);

        Optional<Conversation> convOpt = conversationRepository.findByParticipants(senderUUID, recipientUUID);
        Conversation conversation;

        if (convOpt.isEmpty()) {
            if (!chatLimitsService.canInitiateChat(senderId)) {
                throw new SystemException("MSG_001", "You have reached your limit of free chat initiations", HttpStatus.FORBIDDEN);
            }
            chatLimitsService.incrementChatCount(senderId);

            conversation = Conversation.builder()
                    .userOneId(senderUUID)
                    .userTwoId(recipientUUID)
                    .build();
            conversation = conversationRepository.save(conversation);
        } else {
            conversation = convOpt.get();
        }

        Message message = Message.builder()
                .conversation(conversation)
                .senderId(senderUUID)
                .content(content)
                .build();

        message = messageRepository.save(message);

        eventPublisher.publishEvent(new MessageReceivedEvent(message.getId(), recipientUUID));

        return message;
    }

    @Transactional(readOnly = true)
    public Page<Message> getMessages(String userId, String conversationId, Pageable pageable) {
        Conversation conversation = conversationRepository.findById(UUID.fromString(conversationId))
                .orElseThrow(() -> new SystemException("MSG_002", "Conversation not found", HttpStatus.NOT_FOUND));

        if (!conversation.getUserOneId().toString().equals(userId) && !conversation.getUserTwoId().toString().equals(userId)) {
            throw new SystemException("MSG_003", "Not authorized to view this conversation", HttpStatus.FORBIDDEN);
        }

        return messageRepository.findByConversationIdOrderByCreatedAtDesc(conversation.getId(), pageable);
    }
}

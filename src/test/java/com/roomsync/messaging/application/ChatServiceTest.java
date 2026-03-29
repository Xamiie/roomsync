package com.roomsync.messaging.application;

import com.roomsync.messaging.domain.Conversation;
import com.roomsync.messaging.domain.ConversationRepository;
import com.roomsync.messaging.domain.Message;
import com.roomsync.messaging.domain.MessageRepository;
import com.roomsync.shared.exception.SystemException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.context.ApplicationEventPublisher;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ChatServiceTest {

    @Mock
    private ConversationRepository conversationRepository;
    @Mock
    private MessageRepository messageRepository;
    @Mock
    private ChatLimitsService chatLimitsService;
    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private ChatService chatService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void sendMessage_ShouldThrowIfLimitReached() {
        String senderId = UUID.randomUUID().toString();
        String recipientId = UUID.randomUUID().toString();

        when(conversationRepository.findByParticipants(any(), any())).thenReturn(Optional.empty());
        when(chatLimitsService.canInitiateChat(senderId)).thenReturn(false);

        assertThrows(SystemException.class, () -> chatService.sendMessage(senderId, recipientId, "Hello"));
    }

    @Test
    void sendMessage_ShouldCreateConversationAndSendMessage() {
        String senderId = UUID.randomUUID().toString();
        String recipientId = UUID.randomUUID().toString();

        when(conversationRepository.findByParticipants(any(), any())).thenReturn(Optional.empty());
        when(chatLimitsService.canInitiateChat(senderId)).thenReturn(true);

        Conversation savedConv = Conversation.builder().id(UUID.randomUUID()).userOneId(UUID.fromString(senderId)).userTwoId(UUID.fromString(recipientId)).build();
        when(conversationRepository.save(any())).thenReturn(savedConv);

        Message savedMsg = Message.builder().id(UUID.randomUUID()).build();
        when(messageRepository.save(any())).thenReturn(savedMsg);

        Message result = chatService.sendMessage(senderId, recipientId, "Hello");

        assertNotNull(result);
        verify(chatLimitsService).incrementChatCount(senderId);
        verify(eventPublisher).publishEvent(any(com.roomsync.messaging.MessageReceivedEvent.class));
    }
}

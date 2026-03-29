package com.roomsync.messaging;

import java.util.UUID;

public record MessageReceivedEvent(UUID messageId, UUID recipientId) {}

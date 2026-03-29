package com.roomsync.shared.response;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.*;

class ApiResponseTest {

    @Test
    void shouldCreateSuccessResponse() {
        String data = "TestData";
        String message = "Success message";

        ApiResponse<String> response = ApiResponse.success(data, message);

        assertNotNull(response.getTimestamp());
        assertEquals(HttpStatus.OK.value(), response.getStatus());
        assertEquals(message, response.getMessage());
        assertEquals(data, response.getData());
        assertNull(response.getError());
    }
}

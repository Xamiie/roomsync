package com.roomsync.shared.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.roomsync.shared.response.ErrorResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.concurrent.TimeUnit;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();
        String method = request.getMethod();

        if (path.startsWith("/api/v1/auth/login") && "POST".equalsIgnoreCase(method)) {
            if (!isAllowed(request, "login", 5, 15, TimeUnit.MINUTES)) {
                sendRateLimitError(response);
                return;
            }
        } else if (path.startsWith("/api/v1/auth/register") && "POST".equalsIgnoreCase(method)) {
            if (!isAllowed(request, "register", 3, 1, TimeUnit.HOURS)) {
                sendRateLimitError(response);
                return;
            }
        } else if (path.startsWith("/search/")) {
            if (!isAllowed(request, "search", 30, 1, TimeUnit.MINUTES)) {
                sendRateLimitError(response);
                return;
            }
        } else if (path.startsWith("/api/")) {
            if (!isAllowed(request, "api", 100, 1, TimeUnit.MINUTES)) {
                sendRateLimitError(response);
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private boolean isAllowed(HttpServletRequest request, String routeKey, int maxRequests, long window, TimeUnit unit) {
        String identifier = request.getRemoteAddr();
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            identifier = authHeader.substring(7, Math.min(30, authHeader.length()));
        }

        String key = "rate:" + routeKey + ":" + identifier;
        long currentTimestamp = Instant.now().toEpochMilli();
        long windowMillis = unit.toMillis(window);

        // Remove old requests outside the window
        redisTemplate.opsForZSet().removeRangeByScore(key, 0, currentTimestamp - windowMillis);

        Long currentCount = redisTemplate.opsForZSet().zCard(key);
        if (currentCount != null && currentCount >= maxRequests) {
            return false;
        }

        // Add current request
        redisTemplate.opsForZSet().add(key, String.valueOf(currentTimestamp), currentTimestamp);
        redisTemplate.expire(key, window, unit);

        return true;
    }

    private void sendRateLimitError(HttpServletResponse response) throws IOException {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType("application/json");

        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.TOO_MANY_REQUESTS.value())
                .error(HttpStatus.TOO_MANY_REQUESTS.getReasonPhrase())
                .code("SYS_002")
                .message("Rate limit exceeded")
                .build();

        response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
    }
}

package com.tietoevry.membermanagement.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleMemberNotFound_returns404() {
        HttpServletRequest req = mock(HttpServletRequest.class);
        when(req.getRequestURI()).thenReturn("/members/123");

        ResponseEntity<ErrorResponse> res =
                handler.handleMemberNotFound(new MemberNotFoundException("not found"), req);

        assertEquals(404, res.getStatusCode().value());
        assertNotNull(res.getBody());
        assertEquals("/members/123", res.getBody().getPath());
    }

    @Test
    void handleAccessDenied_returns403() {
        HttpServletRequest req = mock(HttpServletRequest.class);
        when(req.getRequestURI()).thenReturn("/members");

        ResponseEntity<ErrorResponse> res =
                handler.handleAccessDenied(new AccessDeniedException("Access Denied"), req);

        assertEquals(403, res.getStatusCode().value());
        assertNotNull(res.getBody());
        assertEquals("/members", res.getBody().getPath());
    }

    @Test
    void handleGeneric_returns500() {
        HttpServletRequest req = mock(HttpServletRequest.class);
        when(req.getRequestURI()).thenReturn("/x");

        ResponseEntity<ErrorResponse> res =
                handler.handleGeneric(new RuntimeException("boom"), req);

        assertEquals(500, res.getStatusCode().value());
        assertNotNull(res.getBody());
        assertEquals("/x", res.getBody().getPath());
    }
}

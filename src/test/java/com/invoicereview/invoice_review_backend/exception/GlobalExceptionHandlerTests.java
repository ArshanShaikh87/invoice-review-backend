
package com.invoicereview.invoice_review_backend.exception;
import org.springframework.http.HttpInputMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTests {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void shouldHandleIllegalArgumentException() {
        var response = handler.handleIllegalArgumentException(
                new IllegalArgumentException("Invalid invoice")
        );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Invalid invoice", response.getBody().message());
    }

    @Test
    void shouldHandleIllegalStateException() {
        var response = handler.handleIllegalStateException(
                new IllegalStateException("Duplicate invoice")
        );

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("Duplicate invoice", response.getBody().message());
    }

    @Test
    void shouldHandleGenericException() {
        var response = handler.handleGenericException(
                new RuntimeException("Internal database details")
        );

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("An unexpected error occurred.", response.getBody().message());
    }

    @Test
    void shouldHandleResponseStatusException() {
        var exception = new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Invoice not found"
        );

        var response = handler.handleResponseStatusException(exception);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Invoice not found", response.getBody().message());
    }

    @Test
    void shouldHandleInvalidRequestBody() {
        HttpInputMessage inputMessage = mock(HttpInputMessage.class);

        var response = handler.handleInvalidRequestBody(
                new HttpMessageNotReadableException(
                        "Malformed JSON",
                        inputMessage
                )
        );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(
                "Invalid or malformed request body.",
                response.getBody().message()
        );
    }

    @Test
    void shouldHandleMaxUploadSizeExceeded() {
        var response = handler.handleMaxUploadSizeExceeded(
                new MaxUploadSizeExceededException(5 * 1024 * 1024)
        );

        assertEquals(HttpStatus.PAYLOAD_TOO_LARGE, response.getStatusCode());
        assertEquals(
                "Uploaded file exceeds the maximum allowed size of 5 MB.",
                response.getBody().message()
        );
    }
}

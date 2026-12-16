package com.example.testproject.api;

// This file belongs to the com.example.testproject.api package.

// Spring's enum for standard HTTP response codes, such as 400 Bad Request.
import org.springframework.http.HttpStatus;
// Combines an HTTP status with the response body returned to the client.
import org.springframework.http.ResponseEntity;
// Represents one invalid request property reported by Spring validation.
import org.springframework.validation.FieldError;
// Thrown when a controller argument fails validation before controller logic runs.
import org.springframework.web.bind.MethodArgumentNotValidException;
// Marks a method as responsible for handling a particular exception type.
import org.springframework.web.bind.annotation.ExceptionHandler;
// Applies exception handling to controller classes in the selected package.
import org.springframework.web.bind.annotation.RestControllerAdvice;
// Carries an HTTP status and optional reason when application code rejects a request.
import org.springframework.web.server.ResponseStatusException;

// LinkedHashMap keeps inserted fields in a predictable order in the JSON response.
import java.util.LinkedHashMap;
// Map types describe the key/value structures used to build JSON response bodies.
import java.util.Map;

/**
 * Converts selected exceptions from API controllers into consistent JSON responses.
 * This advice is limited to the API package so page controllers can keep their own error behavior.
 */
// Register this class as shared controller advice for controllers under the API package.
/**
 * ApiErrorHandler is an application class responsible for api error handler.
 */
@RestControllerAdvice(basePackages = "com.example.testproject.api")
public class ApiErrorHandler {

    /**
     * Handles request-body or parameter validation failures raised by Spring MVC.
     * The response contains a stable error code, a general explanation, and one message per field.
     *
     * @param exception validation details collected while Spring was binding the request
     * @return HTTP 400 with a JSON object describing the invalid fields
     */
    // Route MethodArgumentNotValidException instances to this method.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    // Implement the invalid request operation.
    public ResponseEntity<Map<String, Object>> invalidRequest(MethodArgumentNotValidException exception) {
        // Store field names and their first validation message for the response's "fields" property.
        Map<String, String> fields = new LinkedHashMap<>();
        // Spring can report several errors for one field; iterate through all reported field errors.
        for (FieldError error : exception.getBindingResult().getFieldErrors()) {
            // Keep only the first message for each field to avoid duplicate field entries.
            // getDefaultMessage() is the human-readable constraint message, such as "must not be blank".
            fields.putIfAbsent(error.getField(), error.getDefaultMessage());
        }

        // Build the outer JSON object; Object values allow its "fields" value to be a nested map.
        Map<String, Object> body = new LinkedHashMap<>();
        // Give clients a machine-readable identifier they can branch on in application code.
        body.put("error", "validation_failed");
        // Provide a stable summary that does not depend on individual validation annotations.
        body.put("message", "One or more request fields are invalid.");
        // Include the field-to-message map so clients can show errors beside the relevant inputs.
        body.put("fields", fields);
        // Return the conventional 400 status because the client supplied invalid input.
        return ResponseEntity.badRequest().body(body);
    }

    /**
     * Handles an application exception that already specifies the HTTP status to return.
     * The status phrase becomes a normalized error code unless a more specific reason is supplied.
     *
     * @param exception the status and optional explanatory reason produced by application logic
     * @return a JSON error object using the status carried by the exception
     */
    // Route ResponseStatusException instances to this method.
    @ExceptionHandler(ResponseStatusException.class)
    // Implement the status error operation.
    public ResponseEntity<Map<String, String>> statusError(ResponseStatusException exception) {
        // Convert Spring's HttpStatusCode value to the standard HttpStatus enum for its reason phrase.
        HttpStatus status = HttpStatus.valueOf(exception.getStatusCode().value());
        // Set the HTTP status and create a two-property JSON response body.
        return ResponseEntity.status(status).body(Map.of(
                // Turn a phrase such as "Not Found" into a stable machine-friendly code: "not_found".
                "error", status.getReasonPhrase().toLowerCase().replace(' ', '_'),
                // Prefer the application's specific explanation; fall back to the standard status phrase
                // when the exception did not include a reason.
                "message", exception.getReason() == null ? status.getReasonPhrase() : exception.getReason()));
    }
}

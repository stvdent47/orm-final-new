package mephi.ormfinalnew.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    LocalDateTime timestamp,
    int status,
    String errorCode,
    String message,
    String path,
    List<FieldError> details
) {
    public ErrorResponse(int status, String errorCode, String message, String path) {
        this(LocalDateTime.now(), status, errorCode, message, path, null);
    }

    public ErrorResponse(int status, String errorCode, String message, String path, List<FieldError> details) {
        this(LocalDateTime.now(), status, errorCode, message, path, details);
    }

    public record FieldError(
        String field,
        Object rejectedValue,
        String message
    ) {}
}

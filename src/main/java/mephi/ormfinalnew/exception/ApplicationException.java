package mephi.ormfinalnew.exception;

import lombok.Getter;

@Getter
public abstract class ApplicationException extends RuntimeException {
    private final String errorCode;

    protected ApplicationException(String message) {
        super(message);
        this.errorCode = getClass().getSimpleName();
    }

    protected ApplicationException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = getClass().getSimpleName();
    }

    protected ApplicationException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    protected ApplicationException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }
}

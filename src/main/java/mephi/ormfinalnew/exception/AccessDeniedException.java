package mephi.ormfinalnew.exception;

public class AccessDeniedException extends ApplicationException {
    private static final String ERROR_CODE = "ACCESS_DENIED";

    public AccessDeniedException(String message) {
        super(ERROR_CODE, message);
    }

    public AccessDeniedException(String action, String resource) {
        super(ERROR_CODE, String.format("Access denied: cannot %s on %s", action, resource));
    }
}

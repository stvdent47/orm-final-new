package mephi.ormfinalnew.exception;

public class DuplicateEntityException extends ApplicationException {

    private static final String ERROR_CODE = "DUPLICATE_ENTITY";

    public DuplicateEntityException(String entityName, String field, String value) {
        super(ERROR_CODE, String.format("%s with %s '%s' already exists", entityName, field, value));
    }

    public DuplicateEntityException(String message) {
        super(ERROR_CODE, message);
    }
}

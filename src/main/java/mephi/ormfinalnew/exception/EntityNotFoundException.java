package mephi.ormfinalnew.exception;

public class EntityNotFoundException extends ApplicationException {
    private static final String ERROR_CODE = "ENTITY_NOT_FOUND";

    public EntityNotFoundException(String entityName, Long id) {
        super(ERROR_CODE, String.format("%s with id '%d' not found", entityName, id));
    }

    public EntityNotFoundException(String entityName, String identifier) {
        super(ERROR_CODE, String.format("%s with identifier '%s' not found", entityName, identifier));
    }

    public EntityNotFoundException(String message) {
        super(ERROR_CODE, message);
    }
}

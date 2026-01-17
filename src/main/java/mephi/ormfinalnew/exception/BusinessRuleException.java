package mephi.ormfinalnew.exception;

public class BusinessRuleException extends ApplicationException {
    private static final String ERROR_CODE = "BUSINESS_RULE_VIOLATION";

    public BusinessRuleException(String message) {
        super(ERROR_CODE, message);
    }

    public BusinessRuleException(String errorCode, String message) {
        super(errorCode, message);
    }
}

package co.com.sarmiento.model.exception;

public class CustomValidationException extends RuntimeException {
    public CustomValidationException(String message) {
        super(message);
    }

    public CustomValidationException(String property, String message) {
        super(property+": "+message);
    }
}

package co.com.sarmiento.model.exception;

public class EmailAlreadyExistsException extends CustomValidationException {
    private static final String DEFAULT_MESSAGE = "Email %s already exists";
    private final String email;

    public EmailAlreadyExistsException(String email) {
        super(String.format(DEFAULT_MESSAGE, email));
        this.email = email;
    }

    public EmailAlreadyExistsException(String property, String message) {
        super(property, message);
        this.email = message; // Assuming the second parameter contains the email
    }

    public String getEmail() {
        return email;
    }
}

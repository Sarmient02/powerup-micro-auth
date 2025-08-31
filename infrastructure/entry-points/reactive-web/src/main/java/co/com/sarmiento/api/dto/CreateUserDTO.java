package co.com.sarmiento.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

@Schema(name = "CreateUserDTO", description = "DTO for creating a new user")
public record CreateUserDTO(
        @Schema(description = "First name of the user", example = "John")
        @NotBlank(message = "First name is required") String firstName,

        @Schema(description = "Last name of the user", example = "Doe")
        @NotBlank(message = "Last name is required") String lastName,

        @Schema(description = "Email address of the user", example = "test@user.com")
        @NotBlank(message = "Email is required") @Email(message = "Email should be valid") String email,

        @Schema(description = "Identity document number of the user", example = "123456789")
        @Positive(message = "Identity document must be positive") Long identityDocument,

        @Schema(description = "Birth date of the user in format YYYY-MM-DD", example = "2005-02-22")
        @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Birth date must be in the format DD-MM-YYYY") String birthDate,

        @Schema(description = "Address of the user", example = "123 Main St")
        String address,

        @Schema(description = "Phone number of the user", example = "987654321")
        Long phone,

        @Schema(description = "Base salary of the user", example = "50000.00")
        @NotNull(message = "Base salary is required") @DecimalMin(value = "0.0") @DecimalMax("15000000") BigDecimal baseSalary
) {
}
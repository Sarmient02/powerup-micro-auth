package co.com.sarmiento.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(name = "UserDTO", description = "DTO representing a user")
public record UserDTO(@Schema(description = "Unique identifier of the user", example = "1") Long id,
                      @Schema(description = "First name of the user", example = "John") String firstName,
                      @Schema(description = "Last name of the user", example = "Doe") String lastName,
                      @Schema(description = "Email address of the user", example = "test@user.com") String email,
                      @Schema(description = "Identity document number of the user", example = "123456789") Long identityDocument,
                      @Schema(description = "Birth date of the user", example = "1990-01-01") String birthDate,
                      @Schema(description = "Address of the user", example = "123 Main St") String address,
                      @Schema(description = "Phone number of the user", example = "987654321") Long phone,
                      @Schema(description = "Role ID associated with the user", example = "2") Long idRole,
                      @Schema(description = "Base salary of the user", example = "50000.00") BigDecimal baseSalary) {
}

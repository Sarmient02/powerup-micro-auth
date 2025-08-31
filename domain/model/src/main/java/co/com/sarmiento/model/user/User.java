package co.com.sarmiento.model.user;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class User {

    private Long id;

    private String firstName;

    private String lastName;

    private Long identityDocument;

    private String email;

    private LocalDate birthDate;

    private String address;

    private Long phone;

    private Long idRole;

    private BigDecimal baseSalary;

}
package co.com.sarmiento.usecase.user;

import co.com.sarmiento.model.exception.EmailAlreadyExistsException;
import co.com.sarmiento.model.exception.SalaryOutOfRangeException;
import co.com.sarmiento.model.user.User;
import co.com.sarmiento.model.user.gateways.UserRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

@RequiredArgsConstructor
public class UserUseCase {

    private final UserRepository userRepository;

    private static final BigDecimal MIN_BASE_SALARY = BigDecimal.valueOf(0);
    private static final BigDecimal MAX_BASE_SALARY = BigDecimal.valueOf(15000000);

    public Mono<User> saveUser(User user) {
        return Mono.just(user)
                .flatMap(u -> validateEmailNotExists(u).thenReturn(u))
                .flatMap(u -> validateSalaryRange(u).thenReturn(u))
                .flatMap(userRepository::save);
    }

    private Mono<Void> validateEmailNotExists(User user) {
        return userRepository.existsByEmail(user.getEmail())
                .flatMap(exists -> Boolean.TRUE.equals(exists)
                        ? Mono.error(new EmailAlreadyExistsException(user.getEmail()))
                        : Mono.empty());
    }

    private Mono<Void> validateSalaryRange(User user) {
        return (user.getBaseSalary().compareTo(MIN_BASE_SALARY) < 0 || user.getBaseSalary().compareTo(MAX_BASE_SALARY) > 0)
                ? Mono.error(new SalaryOutOfRangeException(user.getBaseSalary(), MIN_BASE_SALARY, MAX_BASE_SALARY))
                : Mono.empty();
    }

}
package co.com.sarmiento.usecase.user;

import co.com.sarmiento.model.exception.EmailAlreadyExistsException;
import co.com.sarmiento.model.exception.SalaryOutOfRangeException;
import co.com.sarmiento.model.user.User;
import co.com.sarmiento.model.user.gateways.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserUseCaseTest {

    private UserRepository userRepository;
    private UserUseCase userUseCase;

    @BeforeEach
    void setUp() {
        userRepository = Mockito.mock(UserRepository.class);
        userUseCase = new UserUseCase(userRepository);
    }

    private User makeUser(String email, BigDecimal salary) {
        return User.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .identityDocument(123456789L)
                .email(email)
                .address("Calle 123")
                .phone(3001234567L)
                .idRole(2L)
                .baseSalary(salary)
                .build();
    }

    @Test
    void shouldSaveUserSuccessfully() {
        // Arrange
        User user = makeUser("ok@test.com", BigDecimal.valueOf(5_000_000));
        when(userRepository.existsByEmail(user.getEmail())).thenReturn(Mono.just(false));
        when(userRepository.save(any(User.class))).thenReturn(Mono.just(user));

        // Act & Assert
        StepVerifier.create(userUseCase.saveUser(user))
                .expectNext(user)
                .verifyComplete();

        verify(userRepository).existsByEmail(user.getEmail());
        verify(userRepository).save(user);
    }

    @Test
    void shouldFailWhenEmailAlreadyExists() {
        // Arrange
        User user = makeUser("dup@test.com", BigDecimal.valueOf(4_000_000));
        when(userRepository.existsByEmail(user.getEmail())).thenReturn(Mono.just(true));

        // Act & Assert
        StepVerifier.create(userUseCase.saveUser(user))
                .expectError(EmailAlreadyExistsException.class)
                .verify();

        verify(userRepository).existsByEmail(user.getEmail());
        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldFailWhenSalaryBelowMinimum() {
        // Arrange
        User user = makeUser("low@test.com", BigDecimal.valueOf(-1));
        when(userRepository.existsByEmail(user.getEmail())).thenReturn(Mono.just(false));

        // Act & Assert
        StepVerifier.create(userUseCase.saveUser(user))
                .expectError(SalaryOutOfRangeException.class)
                .verify();

        verify(userRepository).existsByEmail(user.getEmail());
        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldFailWhenSalaryAboveMaximum() {
        // Arrange
        User user = makeUser("high@test.com", BigDecimal.valueOf(20_000_000));
        when(userRepository.existsByEmail(user.getEmail())).thenReturn(Mono.just(false));

        // Act & Assert
        StepVerifier.create(userUseCase.saveUser(user))
                .expectError(SalaryOutOfRangeException.class)
                .verify();

        verify(userRepository).existsByEmail(user.getEmail());
        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldSaveWhenSalaryIsExactlyMinimum() {
        // Arrange
        User user = makeUser("min@test.com", BigDecimal.ZERO); // 0 está permitido
        when(userRepository.existsByEmail(user.getEmail())).thenReturn(Mono.just(false));
        when(userRepository.save(any(User.class))).thenReturn(Mono.just(user));

        // Act & Assert
        StepVerifier.create(userUseCase.saveUser(user))
                .expectNext(user)
                .verifyComplete();

        verify(userRepository).existsByEmail(user.getEmail());
        verify(userRepository).save(user);
    }

    @Test
    void shouldSaveWhenSalaryIsExactlyMaximum() {
        // Arrange
        User user = makeUser("max@test.com", BigDecimal.valueOf(15_000_000)); // 15,000,000 permitido
        when(userRepository.existsByEmail(user.getEmail())).thenReturn(Mono.just(false));
        when(userRepository.save(any(User.class))).thenReturn(Mono.just(user));

        // Act & Assert
        StepVerifier.create(userUseCase.saveUser(user))
                .expectNext(user)
                .verifyComplete();

        verify(userRepository).existsByEmail(user.getEmail());
        verify(userRepository).save(user);
    }

}
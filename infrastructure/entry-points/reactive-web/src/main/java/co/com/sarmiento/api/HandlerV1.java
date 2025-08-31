package co.com.sarmiento.api;

import co.com.sarmiento.api.dto.CreateUserDTO;
import co.com.sarmiento.api.mapper.UserDTOMapper;
import co.com.sarmiento.usecase.user.UserUseCase;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.util.Set;

@Component
@RequiredArgsConstructor
@Log4j2
public class HandlerV1 {

    private final UserUseCase userUseCase;
    private final UserDTOMapper userDTOMapper;
    private final Validator validator;

    @Transactional
    public Mono<ServerResponse> listenSaveUser(ServerRequest request) {
        return request.bodyToMono(CreateUserDTO.class)
                .doOnSubscribe(s -> log.info("Begining process to save user"))
                .doOnNext(s -> log.info("Validating user data: {}", s))
                .map(this::validate)
                .doOnNext(s -> log.info("User data is valid: {}", s))
                .map(userDTOMapper::toModel)
                .flatMap(userUseCase::saveUser)
                .doOnNext(s -> log.info("User saved successfully: {}", s))
                .doOnError(throwable -> log.error("Error while saving user", throwable))
                .map(userDTOMapper::toResponse)
                .flatMap(savedUserDto -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(savedUserDto));
    }

    private <T> T validate(T object) {
        Set<ConstraintViolation<T>> violations = validator.validate(object);
        if (violations.isEmpty()) {
            return object;
        }
        throw new ConstraintViolationException(violations);
    }
}

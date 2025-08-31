package co.com.sarmiento.api.exception;

import co.com.sarmiento.api.dto.ApiError;
import co.com.sarmiento.model.exception.CustomValidationException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.boot.autoconfigure.web.WebProperties;
import org.springframework.boot.autoconfigure.web.reactive.error.AbstractErrorWebExceptionHandler;
import org.springframework.boot.web.reactive.error.ErrorAttributes;
import org.springframework.context.ApplicationContext;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerCodecConfigurer;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.server.*;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Component
@Order(-2)
public class GlobalExceptionHandler extends AbstractErrorWebExceptionHandler {

    public GlobalExceptionHandler(ErrorAttributes errorAttributes,
                                  WebProperties webProperties,
                                  ApplicationContext applicationContext,
                                  ServerCodecConfigurer configurer) {
        super(errorAttributes, webProperties.getResources(), applicationContext);
        this.setMessageWriters(configurer.getWriters());
        this.setMessageReaders(configurer.getReaders());
    }

    @Override
    protected RouterFunction<ServerResponse> getRoutingFunction(ErrorAttributes errorAttributes) {
        return RouterFunctions.route(RequestPredicates.all(), this::renderErrorResponse);
    }

    private Mono<ServerResponse> renderErrorResponse(ServerRequest request) {
        Throwable error = getError(request);

        HttpStatus status = determineHttpStatus(error);
        String message = determineMessage(error);

        ApiError apiError = new ApiError(
                request.path(),
                message,
                status.value(),
                status.getReasonPhrase(),
                LocalDateTime.now()
        );

        return ServerResponse.status(status)
                .contentType(MediaType.APPLICATION_JSON)
                .body(BodyInserters.fromValue(apiError));
    }

    private HttpStatus determineHttpStatus(Throwable error) {
        if (error instanceof CustomValidationException || error instanceof ConstraintViolationException) {
            return HttpStatus.BAD_REQUEST;
        }
        if (error instanceof DataIntegrityViolationException data) {
            return HttpStatus.CONFLICT;
        }
        return HttpStatus.INTERNAL_SERVER_ERROR;
    }

    private String determineMessage(Throwable error) {
        if (error instanceof ConstraintViolationException cve) {
            return cve.getConstraintViolations().stream()
                    .map(cv -> cv.getPropertyPath() + ": " + cv.getMessage())
                    .reduce((a, b) -> a + "; " + b)
                    .orElse("Validation error");
        }
        if (error instanceof DataIntegrityViolationException data) {
            String rootMessage = data.getRootCause() != null ? data.getRootCause().getMessage() : data.getMessage();
            if (rootMessage != null) {
                if (rootMessage.toLowerCase().contains("unique constraint") ||
                        rootMessage.toLowerCase().contains("duplicate key"))
                    return "This record already exists. Please use a different identifier.";
                if (rootMessage.toLowerCase().contains("foreign key constraint"))
                    return "This operation cannot be completed because the data is referenced by other records.";
            }
            return "The operation could not be completed due to a data conflict. Please verify your information and try again.";
        }
        return error.getMessage();
    }

}

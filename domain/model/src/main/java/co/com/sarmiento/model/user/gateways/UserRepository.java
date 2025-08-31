package co.com.sarmiento.model.user.gateways;

import co.com.sarmiento.model.user.User;
import reactor.core.publisher.Mono;

public interface UserRepository {

    Mono<User> save(User user);

    Mono<Boolean> existsByEmail(String email);

}

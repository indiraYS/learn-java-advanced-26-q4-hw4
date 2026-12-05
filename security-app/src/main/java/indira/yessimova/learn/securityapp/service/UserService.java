package indira.yessimova.learn.securityapp.service;

import indira.yessimova.learn.securityapp.db.entity.User;
import indira.yessimova.learn.securityapp.model.CreateUserDto;
import jakarta.annotation.Nonnull;

import java.util.List;
import java.util.Optional;

public interface UserService {
    Optional<User> find(String email);

    boolean loginFailed(@Nonnull String email);

    void loggedIn(@Nonnull String email);

    void register(@Nonnull CreateUserDto user);

    List<User> findLockedUsers();
}

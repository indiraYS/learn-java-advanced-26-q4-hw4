package indira.yessimova.learn.securityapp.service;

import indira.yessimova.learn.securityapp.db.entity.User;
import indira.yessimova.learn.securityapp.db.repo.UserRepository;
import indira.yessimova.learn.securityapp.model.CreateUserDto;
import jakarta.annotation.Nonnull;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {
    // already has an built-in salt when hash generated
    private final PasswordEncoder encoder = new BCryptPasswordEncoder(12);

    private UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Optional<User> find(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    @Transactional
    public boolean loginFailed(@Nonnull String email) {
        var user = userRepository.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));

        var failedAttempts = user.getAttempts() + 1;
        var isBlocked = false;
        if (failedAttempts >= 3) {
            user.setBlockUntil(LocalDateTime.now().plusMinutes(5));
            user.setAttempts(0);
            isBlocked = true;
        }
        user.setAttempts(failedAttempts);
        userRepository.save(user);

        return isBlocked;
    }

    @Override
    @Transactional
    public void loggedIn(@Nonnull String email) {
        var user = userRepository.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
        if (user.getAttempts() > 0 || user.getBlockUntil() != null) {
            user.setAttempts(0);
            user.setBlockUntil(null);
            userRepository.save(user);
        }
    }

    @Transactional
    @Override
    public void register(@Nonnull CreateUserDto user) {
        if (find(user.email()).isPresent()) {
            return;
        }
        final var password = encoder.encode(user.password());
        var newUser = new User();
        newUser.setEmail(user.email());
        newUser.setPassword(password);
        newUser.setPermissions(user.permissions());
        userRepository.save(newUser);
    }

    @Override
    public List<User> findLockedUsers() {
        return userRepository.findAllByBlockUntilIsNotNullAndBlockUntilIsAfter(LocalDateTime.now());
    }
}

package com.lcs.account.user.service;

import com.lcs.account.shared.security.EmailNormalizer;
import com.lcs.account.shared.security.PasswordNormalizer;
import com.lcs.account.user.exception.UserExceptions;
import com.lcs.account.user.model.User;
import com.lcs.account.user.repository.UserRepository;
import java.time.Clock;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The accounts: who exists and with which credentials. */
@Service
public class UserService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final Clock clock;

    public UserService(UserRepository users, PasswordEncoder encoder, Clock clock) {
        this.users = users;
        this.encoder = encoder;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public Optional<User> findById(long id) {
        return users.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        return users.findByEmail(EmailNormalizer.normalize(email));
    }

    /** A new account; the e-mail is stored in its one normalised spelling. */
    @Transactional
    public User register(String name, String email, String password) {
        String normalized = EmailNormalizer.normalize(email);
        if (users.existsByEmail(normalized)) {
            throw new UserExceptions.EmailTakenException();
        }
        return users.insert(normalized, name.strip(), hash(password), clock.instant());
    }

    @Transactional
    public void changePassword(long userId, String password) {
        users.updatePasswordHash(userId, hash(password));
    }

    /** Changes the password only when {@code currentPassword} is the one stored. */
    @Transactional
    public void changePassword(long userId, String currentPassword, String newPassword) {
        User user = users.findById(userId)
                .orElseThrow(() -> new IllegalStateException("Signed-in user " + userId + " no longer exists."));
        if (!encoder.matches(PasswordNormalizer.normalize(currentPassword), user.passwordHash())) {
            throw new UserExceptions.CurrentPasswordWrongException();
        }
        users.updatePasswordHash(userId, hash(newPassword));
    }

    /** Stores a hash the encoder already produced (the re-hash of an older hash after a successful sign-in). */
    @Transactional
    public void replacePasswordHash(long userId, String encodedPassword) {
        users.updatePasswordHash(userId, encodedPassword);
    }

    private String hash(String password) {
        return encoder.encode(PasswordNormalizer.normalize(password));
    }
}

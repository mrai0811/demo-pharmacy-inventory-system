package com.pharmacy.service;

import com.pharmacy.entity.User;
import com.pharmacy.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class UserService {

    private final UserRepository repo;
    private final PasswordEncoder encoder;
    private final ActivityLogService log;

    public UserService(UserRepository repo, PasswordEncoder encoder, ActivityLogService log) {
        this.repo = repo;
        this.encoder = encoder;
        this.log = log;
    }

    public User register(String username, String password, String fullName,
                         String email, User.Role role) {
        if (repo.existsByUsername(username))
            throw new RuntimeException("Username already taken: " + username);
        if (email != null && !email.isBlank() && repo.existsByEmail(email))
            throw new RuntimeException("Email already registered: " + email);

        User user = new User();
        user.setUsername(username.trim().toLowerCase());
        user.setPassword(encoder.encode(password));
        user.setFullName(fullName.trim());
        user.setEmail(email != null ? email.trim() : "");
        user.setRole(role);
        user.setActive(true);

        User saved = repo.save(user);
        log.log("USER_REGISTERED", "USER", saved.getFullName(),
            "New " + role.name() + " account created: " + username);
        return saved;
    }

    public User findByUsername(String username) {
        return repo.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found: " + username));
    }

    public List<User> getAll() { return repo.findAll(); }

    public void deactivate(Long id) {
        User u = repo.findById(id).orElseThrow();
        u.setActive(false);
        repo.save(u);
        log.log("USER_DEACTIVATED", "USER", u.getFullName(), "Account deactivated");
    }

    public boolean isFirstUser() { return repo.count() == 0; }
}

package com.pharmacy.controller;

import com.pharmacy.entity.User;
import com.pharmacy.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:8081", allowCredentials = "true")
public class AuthController {

    private final AuthenticationManager authManager;
    private final UserService userService;

    public AuthController(AuthenticationManager authManager, UserService userService) {
        this.authManager = authManager;
        this.userService = userService;
    }

    @PostMapping("/signin")
    public ResponseEntity<?> signin(@RequestBody Map<String, String> body,
                                     HttpServletRequest request,
                                     HttpServletResponse response) {
        String username = body.get("username");
        String password = body.get("password");

        if (username == null || password == null)
            return ResponseEntity.badRequest().body(Map.of("error", "Username and password required."));

        try {
            Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(username.trim().toLowerCase(), password));

            SecurityContextHolder.getContext().setAuthentication(auth);

            // Store in session
            HttpSession session = request.getSession(true);
            session.setAttribute(
                HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                SecurityContextHolder.getContext());

            User user = userService.findByUsername(username.trim().toLowerCase());

            return ResponseEntity.ok(Map.of(
                "username", user.getUsername(),
                "fullName", user.getFullName(),
                "role",     user.getRole().name(),
                "message",  "Login successful"
            ));
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(401).body(Map.of("error", "Invalid username or password."));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody Map<String, String> body) {
        try {
            String username = body.get("username");
            String password = body.get("password");
            String fullName = body.get("fullName");
            String email    = body.get("email");
            String roleStr  = body.get("role");

            if (username == null || username.isBlank())
                return ResponseEntity.badRequest().body(Map.of("error", "Username is required."));
            if (password == null || password.length() < 6)
                return ResponseEntity.badRequest().body(Map.of("error", "Password must be at least 6 characters."));
            if (fullName == null || fullName.isBlank())
                return ResponseEntity.badRequest().body(Map.of("error", "Full name is required."));

            // First user ever → always ADMIN; otherwise use requested role
            User.Role role;
            if (userService.isFirstUser()) {
                role = User.Role.ADMIN;
            } else {
                try { role = User.Role.valueOf(roleStr != null ? roleStr.toUpperCase() : "PHARMACIST"); }
                catch (Exception e) { role = User.Role.PHARMACIST; }
            }

            User saved = userService.register(username, password, fullName, email, role);
            return ResponseEntity.ok(Map.of(
                "username", saved.getUsername(),
                "fullName", saved.getFullName(),
                "role",     saved.getRole().name(),
                "message",  "Account created successfully."
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/signout")
    public ResponseEntity<?> signout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok(Map.of("message", "Signed out successfully."));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()
                || auth.getPrincipal().equals("anonymousUser"))
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));

        User user = userService.findByUsername(auth.getName());
        return ResponseEntity.ok(Map.of(
            "username", user.getUsername(),
            "fullName", user.getFullName(),
            "role",     user.getRole().name()
        ));
    }
}

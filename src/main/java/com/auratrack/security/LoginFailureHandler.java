package com.auratrack.security;
import com.auratrack.repository.UserRepository;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.io.IOException;
import java.time.LocalDateTime;
@Component @RequiredArgsConstructor
public class LoginFailureHandler implements AuthenticationFailureHandler {
    private final UserRepository userRepository;
    @Override @Transactional
    public void onAuthenticationFailure(HttpServletRequest req, HttpServletResponse res, AuthenticationException ex) throws IOException {
        String email = req.getParameter("email");
        if (email != null && !email.isBlank()) {
            userRepository.findByEmail(email).ifPresent(u -> {
                u.setFailedAttempts(u.getFailedAttempts() + 1);
                if (u.getFailedAttempts() >= 5) { u.setLockedUntil(LocalDateTime.now().plusMinutes(15)); u.setFailedAttempts(0); }
                userRepository.save(u);
            });
        }
        res.sendRedirect(req.getContextPath() + "/login?error=true");
    }
}

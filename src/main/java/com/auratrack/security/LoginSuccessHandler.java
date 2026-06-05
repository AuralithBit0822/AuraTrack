package com.auratrack.security;
import com.auratrack.repository.UserRepository;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.io.IOException;
@Component @RequiredArgsConstructor
public class LoginSuccessHandler implements AuthenticationSuccessHandler {
    private final UserRepository userRepository;
    @Override @Transactional
    public void onAuthenticationSuccess(HttpServletRequest req, HttpServletResponse res, Authentication auth) throws IOException {
        UserPrincipal p = (UserPrincipal) auth.getPrincipal();
        userRepository.findById(p.getId()).ifPresent(u -> { u.setFailedAttempts(0); userRepository.save(u); });
        if (p.isMustChangePassword()) { res.sendRedirect(req.getContextPath() + "/change-password"); return; }
        String url = switch (p.getRole()) {
            case SUPER_ADMIN -> "/super/dashboard";
            case ADMIN       -> "/admin/dashboard";
            case TEACHER     -> "/teacher/dashboard";
            case STUDENT     -> "/student/dashboard";
            case PARENT      -> "/parent/dashboard";
            case HOD         -> "/hod/dashboard";
        };
        res.sendRedirect(req.getContextPath() + url);
    }
}

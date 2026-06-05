package com.auratrack.controller;
import com.auratrack.security.UserPrincipal;
import com.auratrack.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller @RequiredArgsConstructor
public class AuthController {
    private final UserService userService;
    @GetMapping("/") public String root() { return "redirect:/login"; }
    @GetMapping("/favicon.ico") public ResponseEntity<Void> favicon() { return ResponseEntity.noContent().build(); }
    @GetMapping("/login")
    public String login(@RequestParam(required=false) String error,
                        @RequestParam(required=false) String logout,
                        @RequestParam(required=false) String expired, Model m) {
        if (error != null)   m.addAttribute("error", "Invalid email or password. Account may be locked after 5 attempts.");
        if (logout != null)  m.addAttribute("msg", "You have been logged out successfully.");
        if (expired != null) m.addAttribute("msg", "Your session has expired. Please login again.");
        return "auth/login";
    }
    @GetMapping("/change-password")
    public String changePassForm(@AuthenticationPrincipal UserPrincipal p, Model m) {
        m.addAttribute("principal", p); return "auth/change-password";
    }
    @PostMapping("/change-password")
    public String changePass(@AuthenticationPrincipal UserPrincipal p,
                             @RequestParam String newPassword, @RequestParam String confirmPassword,
                             RedirectAttributes ra) {
        if (!newPassword.equals(confirmPassword)) { ra.addFlashAttribute("error", "Passwords do not match."); return "redirect:/change-password"; }
        if (newPassword.length() < 8) { ra.addFlashAttribute("error", "Password must be at least 8 characters."); return "redirect:/change-password"; }
        if (!newPassword.matches(".*[A-Z].*") || !newPassword.matches(".*[0-9].*")) {
            ra.addFlashAttribute("error", "Password must contain at least one uppercase letter and one number.");
            return "redirect:/change-password";
        }
        userService.changePassword(p.getId(), newPassword);
        ra.addFlashAttribute("msg", "Password changed successfully. Please login again.");
        return "redirect:/login?logout";
    }
}

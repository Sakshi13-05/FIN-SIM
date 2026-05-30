package com.finsim.web;

import com.finsim.model.User;
import com.finsim.service.BankingService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final BankingService bankingService;

    public AuthController(BankingService bankingService) {
        this.bankingService = bankingService;
    }

    @GetMapping("/")
    public String landing() {
        return "landing";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session,
                        RedirectAttributes redirectAttributes) {
        return bankingService.authenticate(username, password)
                .map(user -> {
                    session.setAttribute("username", user.getUsername());
                    session.setAttribute("role", "USER");
                    return "redirect:/home";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Invalid username or password");
                    return "redirect:/login";
                });
    }

    @GetMapping("/signup")
    public String signupPage() {
        return "signup";
    }

    @PostMapping("/signup")
    public String signup(@RequestParam String username,
                         @RequestParam String password,
                         @RequestParam String confirmPassword,
                         @RequestParam String phone,
                         @RequestParam String email,
                         @RequestParam String gender,
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {
        if (!password.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "Passwords do not match");
            return "redirect:/signup";
        }
        try {
            User user = new User(username, password, phone, email, gender);
            bankingService.register(user);
            session.setAttribute("username", username);
            session.setAttribute("role", "USER");
            redirectAttributes.addFlashAttribute("success", "Signup successful");
            return "redirect:/home";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/signup";
        }
    }

    @GetMapping("/admin/login")
    public String adminLoginPage() {
        return "admin-login";
    }

    @PostMapping("/admin/login")
    public String adminLogin(@RequestParam String username,
                           @RequestParam String password,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        if ("admin".equals(username) && "pass".equals(password)) {
            session.setAttribute("username", "admin");
            session.setAttribute("role", "ADMIN");
            return "redirect:/admin/dashboard";
        }
        redirectAttributes.addFlashAttribute("error", "Admin login failed");
        return "redirect:/admin/login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}

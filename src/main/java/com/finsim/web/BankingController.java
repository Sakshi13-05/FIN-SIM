package com.finsim.web;

import com.finsim.model.Transaction;
import com.finsim.model.User;
import com.finsim.service.BankingService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class BankingController {

    private final BankingService bankingService;

    public BankingController(BankingService bankingService) {
        this.bankingService = bankingService;
    }

    @GetMapping("/home")
    public String home(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        String username = requireUser(session, redirectAttributes);
        if (username == null) {
            return "redirect:/login";
        }
        User user = bankingService.findUser(username).orElseThrow();
        model.addAttribute("user", user);
        return "home";
    }

    @GetMapping("/deposit")
    public String depositPage(HttpSession session, RedirectAttributes redirectAttributes) {
        return requireUser(session, redirectAttributes) != null ? "deposit" : "redirect:/login";
    }

    @PostMapping("/deposit")
    public String deposit(@RequestParam double amount,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {
        String username = requireUser(session, redirectAttributes);
        if (username == null) {
            return "redirect:/login";
        }
        try {
            bankingService.deposit(username, amount);
            redirectAttributes.addFlashAttribute("success", "Successfully deposited");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/home";
    }

    @GetMapping("/withdraw")
    public String withdrawPage(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        String username = requireUser(session, redirectAttributes);
        if (username == null) {
            return "redirect:/login";
        }
        User user = bankingService.findUser(username).orElseThrow();
        model.addAttribute("wlimit", user.getWlimit());
        return "withdraw";
    }

    @PostMapping("/withdraw")
    public String withdraw(@RequestParam double amount,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        String username = requireUser(session, redirectAttributes);
        if (username == null) {
            return "redirect:/login";
        }
        try {
            bankingService.withdraw(username, amount);
            redirectAttributes.addFlashAttribute("success", "Successfully withdrawn");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/home";
    }

    @GetMapping("/transfer")
    public String transferPage(HttpSession session, RedirectAttributes redirectAttributes) {
        return requireUser(session, redirectAttributes) != null ? "transfer" : "redirect:/login";
    }

    @PostMapping("/transfer")
    public String transfer(@RequestParam String receiver,
                           @RequestParam double amount,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        String username = requireUser(session, redirectAttributes);
        if (username == null) {
            return "redirect:/login";
        }
        if (receiver.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Receiver cannot be empty");
            return "redirect:/transfer";
        }
        try {
            bankingService.transfer(username, receiver.trim(), amount);
            redirectAttributes.addFlashAttribute("success", "Successfully transferred");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/home";
    }

    @GetMapping("/passbook")
    public String passbook(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        String username = requireUser(session, redirectAttributes);
        if (username == null) {
            return "redirect:/login";
        }
        List<Transaction> transactions = bankingService.getPassbook(username);
        model.addAttribute("transactions", transactions);
        return "passbook";
    }

    @GetMapping("/profile")
    public String profilePage(HttpSession session, RedirectAttributes redirectAttributes) {
        return requireUser(session, redirectAttributes) != null ? "profile" : "redirect:/login";
    }

    @PostMapping("/profile")
    public String updateProfile(@RequestParam String field,
                                @RequestParam String value,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        String username = requireUser(session, redirectAttributes);
        if (username == null) {
            return "redirect:/login";
        }
        if (value.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Value cannot be empty");
            return "redirect:/profile";
        }
        try {
            bankingService.updateProfile(username, field.toLowerCase(), value.trim());
            redirectAttributes.addFlashAttribute("success", "Successfully updated");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/profile";
    }

    private String requireUser(HttpSession session, RedirectAttributes redirectAttributes) {
        if (!"USER".equals(session.getAttribute("role"))) {
            redirectAttributes.addFlashAttribute("error", "Please log in first");
            return null;
        }
        return (String) session.getAttribute("username");
    }
}

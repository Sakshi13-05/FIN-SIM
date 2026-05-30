package com.finsim.web;

import com.finsim.model.User;
import com.finsim.service.BankingService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminController {

    private final BankingService bankingService;

    public AdminController(BankingService bankingService) {
        this.bankingService = bankingService;
    }

    @GetMapping("/admin/dashboard")
    public String dashboard(@RequestParam(required = false) Double minBalance,
                            @RequestParam(required = false) Double maxBalance,
                            HttpSession session,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        if (!"ADMIN".equals(session.getAttribute("role"))) {
            redirectAttributes.addFlashAttribute("error", "Admin access required");
            return "redirect:/admin/login";
        }

        List<User> users = (minBalance != null || maxBalance != null)
                ? bankingService.filterUsersByBalance(minBalance, maxBalance)
                : bankingService.getAllUsers();

        model.addAttribute("users", users);
        model.addAttribute("minBalance", minBalance);
        model.addAttribute("maxBalance", maxBalance);
        return "admin-dashboard";
    }
}

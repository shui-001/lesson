package edu.neusoft.mall.chronic_disease_diet_assistant.controller;

import edu.neusoft.mall.chronic_disease_diet_assistant.model.UserAccount;
import edu.neusoft.mall.chronic_disease_diet_assistant.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AccountController {

    private final UserService userService;

    public AccountController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/account")
    public String account(HttpSession session, Model model) {
        model.addAttribute("user", userService.findById((Long) session.getAttribute("loginUserId")));
        return "account/form";
    }

    @PostMapping("/account")
    public String update(@ModelAttribute UserAccount user, HttpSession session, RedirectAttributes redirectAttributes) {
        user.setId((Long) session.getAttribute("loginUserId"));
        userService.updateProfile(user);
        redirectAttributes.addFlashAttribute("message", "用户信息已更新");
        return "redirect:/account";
    }

    @GetMapping("/account/password")
    public String passwordForm() {
        return "account/password";
    }

    @PostMapping("/account/password")
    public String changePassword(@RequestParam String oldPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "两次输入的新密码不一致");
            return "redirect:/account/password";
        }
        try {
            userService.changePassword((Long) session.getAttribute("loginUserId"), oldPassword, newPassword);
            redirectAttributes.addFlashAttribute("message", "密码已修改，请重新登录");
            session.invalidate();
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/account/password";
        }
    }
}

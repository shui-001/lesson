package edu.neusoft.mall.chronic_disease_diet_assistant.controller;

import edu.neusoft.mall.chronic_disease_diet_assistant.model.UserAccount;
import edu.neusoft.mall.chronic_disease_diet_assistant.service.OperationLogService;
import edu.neusoft.mall.chronic_disease_diet_assistant.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final UserService userService;
    private final OperationLogService operationLogService;

    public AuthController(UserService userService, OperationLogService operationLogService) {
        this.userService = userService;
        this.operationLogService = operationLogService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        @RequestParam(defaultValue = UserService.ROLE_USER) String role,
                        HttpSession session,
                        Model model) {
        try {
            UserAccount user = userService.login(username, password, role);
            session.setAttribute("loginUserId", user.getId());
            session.setAttribute("loginUsername", user.getUsername());
            session.setAttribute("loginUserRole", user.getRole());
            session.setAttribute("loginUserMember", user.isMember());
            operationLogService.log(user, "登录系统", "用户", user.getId(), "登录身份：" + user.getRole());
            return "redirect:/dashboard";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return "auth/login";
        }
    }

    @GetMapping("/register")
    public String registerPage() {
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String username,
                           @RequestParam String password,
                           @RequestParam(required = false) String realName,
                           @RequestParam(required = false) String phone,
                           @RequestParam(defaultValue = UserService.ROLE_USER) String role,
                           @RequestParam(required = false) String adminCode,
                           Model model) {
        try {
            UserAccount user = userService.register(username, password, realName, phone, role, adminCode);
            operationLogService.log(user, "注册账号", "用户", user.getId(), "注册角色：" + user.getRole());
            model.addAttribute("message", "注册成功，请登录");
            return "auth/login";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return "auth/register";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}

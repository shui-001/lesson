package edu.neusoft.mall.chronic_disease_diet_assistant.controller;

import edu.neusoft.mall.chronic_disease_diet_assistant.model.HealthAiChatMessage;
import edu.neusoft.mall.chronic_disease_diet_assistant.service.HealthAiChatService;
import edu.neusoft.mall.chronic_disease_diet_assistant.service.OperationLogService;
import edu.neusoft.mall.chronic_disease_diet_assistant.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class HealthAiChatController {
    private final HealthAiChatService chatService;
    private final OperationLogService operationLogService;

    public HealthAiChatController(HealthAiChatService chatService, OperationLogService operationLogService) {
        this.chatService = chatService;
        this.operationLogService = operationLogService;
    }

    @GetMapping("/health-chat")
    public String index(HttpSession session, Model model) {
        if (!isUser(session)) return "redirect:/admin";
        model.addAttribute("messages", chatService.history(currentUserId(session)));
        return "health-chat/index";
    }

    @PostMapping("/health-chat")
    public String ask(@RequestParam String question, HttpSession session, RedirectAttributes attributes) {
        if (!isUser(session)) return "redirect:/admin";
        try {
            HealthAiChatMessage answer = chatService.ask(currentUserId(session), question);
            operationLogService.log(session, "提交 AI 健康问答", "AI 健康问答", answer.getId(), "已使用本人健康信息生成回答");
        } catch (IllegalArgumentException exception) {
            attributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/health-chat";
    }

    @PostMapping("/health-chat/clear")
    public String clear(HttpSession session, RedirectAttributes attributes) {
        if (!isUser(session)) return "redirect:/admin";
        int deleted = chatService.clearHistory(currentUserId(session));
        if (deleted > 0) operationLogService.log(session, "清空 AI 健康问答历史", "AI 健康问答", null, "已清空本人问答历史");
        attributes.addFlashAttribute("message", "问答历史已清空");
        return "redirect:/health-chat";
    }

    private boolean isUser(HttpSession session) { return UserService.ROLE_USER.equals(session.getAttribute("loginUserRole")); }
    private Long currentUserId(HttpSession session) { return (Long) session.getAttribute("loginUserId"); }
}

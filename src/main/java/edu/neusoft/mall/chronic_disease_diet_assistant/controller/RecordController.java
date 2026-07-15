package edu.neusoft.mall.chronic_disease_diet_assistant.controller;

import edu.neusoft.mall.chronic_disease_diet_assistant.service.DietRecommendationService;
import edu.neusoft.mall.chronic_disease_diet_assistant.service.OperationLogService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RecordController {

    private final DietRecommendationService recommendationService;
    private final OperationLogService operationLogService;

    public RecordController(DietRecommendationService recommendationService, OperationLogService operationLogService) {
        this.recommendationService = recommendationService;
        this.operationLogService = operationLogService;
    }

    @GetMapping("/records")
    public String list(HttpSession session, Model model) {
        model.addAttribute("records", recommendationService.findRecords(currentUserId(session)));
        return "records/list";
    }

    @GetMapping("/records/{id}")
    public String detail(@PathVariable Long id, HttpSession session, Model model) {
        model.addAttribute("record", recommendationService.findRecord(id, currentUserId(session)));
        model.addAttribute("mealDays", recommendationService.findMealDays(id));
        return "records/detail";
    }

    @PostMapping("/records/{id}/delete")
    public String delete(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            recommendationService.deleteRecord(id, currentUserId(session));
            operationLogService.log(session, "删除推荐记录", "推荐记录", id, "删除推荐历史");
            redirectAttributes.addFlashAttribute("message", "推荐记录已删除");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/records";
    }

    private Long currentUserId(HttpSession session) {
        return (Long) session.getAttribute("loginUserId");
    }
}

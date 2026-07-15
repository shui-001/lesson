package edu.neusoft.mall.chronic_disease_diet_assistant.controller;

import edu.neusoft.mall.chronic_disease_diet_assistant.model.HealthProfile;
import edu.neusoft.mall.chronic_disease_diet_assistant.service.DietRecommendationService;
import edu.neusoft.mall.chronic_disease_diet_assistant.service.HealthProfileService;
import edu.neusoft.mall.chronic_disease_diet_assistant.service.OperationLogService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ProfileController {

    private final HealthProfileService profileService;
    private final DietRecommendationService recommendationService;
    private final OperationLogService operationLogService;

    public ProfileController(HealthProfileService profileService,
                             DietRecommendationService recommendationService,
                             OperationLogService operationLogService) {
        this.profileService = profileService;
        this.recommendationService = recommendationService;
        this.operationLogService = operationLogService;
    }

    @GetMapping("/profiles")
    public String list(HttpSession session, Model model) {
        model.addAttribute("profiles", profileService.list(currentUserId(session)));
        return "profiles/list";
    }

    @GetMapping("/profiles/new")
    public String create(Model model) {
        model.addAttribute("profile", new HealthProfile());
        model.addAttribute("diseases", recommendationService.getSupportedDiseases());
        return "profiles/form";
    }

    @GetMapping("/profiles/{id}/edit")
    public String edit(@PathVariable Long id, HttpSession session, Model model) {
        model.addAttribute("profile", profileService.find(id, currentUserId(session)));
        model.addAttribute("diseases", recommendationService.getSupportedDiseases());
        return "profiles/form";
    }

    @PostMapping("/profiles")
    public String save(@ModelAttribute HealthProfile profile, HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            boolean creating = profile.getId() == null;
            profileService.save(profile, currentUserId(session));
            operationLogService.log(session, creating ? "新增健康档案" : "保存健康档案", "健康档案", profile.getId(), profile.getProfileName());
            redirectAttributes.addFlashAttribute("message", "健康档案已保存");
            return "redirect:/profiles";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/profiles/new";
        }
    }

    @PostMapping("/profiles/{id}/delete")
    public String delete(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        profileService.delete(id, currentUserId(session));
        operationLogService.log(session, "删除健康档案", "健康档案", id, "删除档案");
        redirectAttributes.addFlashAttribute("message", "健康档案已删除");
        return "redirect:/profiles";
    }

    private Long currentUserId(HttpSession session) {
        return (Long) session.getAttribute("loginUserId");
    }
}

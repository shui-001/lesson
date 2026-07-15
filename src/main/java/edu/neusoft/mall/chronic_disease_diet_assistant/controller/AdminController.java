package edu.neusoft.mall.chronic_disease_diet_assistant.controller;

import edu.neusoft.mall.chronic_disease_diet_assistant.service.DietRecommendationService;
import edu.neusoft.mall.chronic_disease_diet_assistant.service.FoodItemService;
import edu.neusoft.mall.chronic_disease_diet_assistant.service.HealthIndicatorService;
import edu.neusoft.mall.chronic_disease_diet_assistant.service.HealthProfileService;
import edu.neusoft.mall.chronic_disease_diet_assistant.service.MembershipService;
import edu.neusoft.mall.chronic_disease_diet_assistant.service.OperationLogService;
import edu.neusoft.mall.chronic_disease_diet_assistant.service.UserService;
import edu.neusoft.mall.chronic_disease_diet_assistant.service.AiProviderConfigService;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.AiProviderConfig;
import edu.neusoft.mall.chronic_disease_diet_assistant.service.DeepSeekDietRecommendationClient;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminController {

    private final UserService userService;
    private final HealthProfileService profileService;
    private final HealthIndicatorService indicatorService;
    private final DietRecommendationService recommendationService;
    private final FoodItemService foodItemService;
    private final MembershipService membershipService;
    private final OperationLogService operationLogService;
    private final AiProviderConfigService aiProviderConfigService;
    private final DeepSeekDietRecommendationClient deepSeekClient;

    public AdminController(UserService userService,
                           HealthProfileService profileService,
                           HealthIndicatorService indicatorService,
                           DietRecommendationService recommendationService,
                           FoodItemService foodItemService,
                           MembershipService membershipService,
                           OperationLogService operationLogService,
                           AiProviderConfigService aiProviderConfigService,
                           DeepSeekDietRecommendationClient deepSeekClient) {
        this.userService = userService;
        this.profileService = profileService;
        this.indicatorService = indicatorService;
        this.recommendationService = recommendationService;
        this.foodItemService = foodItemService;
        this.membershipService = membershipService;
        this.operationLogService = operationLogService;
        this.aiProviderConfigService = aiProviderConfigService;
        this.deepSeekClient = deepSeekClient;
    }

    @GetMapping("/admin")
    public String dashboard(Model model) {
        model.addAttribute("userCount", userService.countAll());
        model.addAttribute("profileCount", profileService.countAll());
        model.addAttribute("indicatorCount", indicatorService.countAll());
        model.addAttribute("recordCount", recommendationService.countAllRecords());
        model.addAttribute("foodCount", foodItemService.countAll());
        model.addAttribute("pendingMembershipCount", membershipService.countPending());
        return "admin/dashboard";
    }

    @GetMapping("/admin/users")
    public String users(Model model) {
        model.addAttribute("users", userService.findAll());
        return "admin/users";
    }

    @PostMapping("/admin/users/{id}/role")
    public String updateRole(@PathVariable Long id,
                             @RequestParam String role,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        try {
            userService.updateRole(id, role, (Long) session.getAttribute("loginUserId"));
            operationLogService.log(session, "调整用户角色", "用户", id, "新角色：" + role);
            redirectAttributes.addFlashAttribute("message", "用户角色已更新");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/admin/profiles")
    public String profiles(Model model) {
        model.addAttribute("profiles", profileService.listAll());
        return "admin/profiles";
    }

    @GetMapping("/admin/indicators")
    public String indicators(Model model) {
        model.addAttribute("records", indicatorService.listAll());
        return "admin/indicators";
    }

    @GetMapping("/admin/records")
    public String records(Model model) {
        model.addAttribute("records", recommendationService.findAllRecords());
        return "admin/records";
    }

    @GetMapping("/admin/rules")
    public String rules(Model model) {
        model.addAttribute("diseases", recommendationService.getSupportedDiseases());
        return "admin/rules";
    }

    @GetMapping("/admin/logs")
    public String logs(Model model) {
        model.addAttribute("logs", operationLogService.recent());
        model.addAttribute("user", null);
        return "admin/logs";
    }

    @GetMapping("/admin/users/{id}/logs")
    public String userLogs(@PathVariable Long id, Model model) {
        model.addAttribute("logs", operationLogService.findByOperatorId(id));
        model.addAttribute("user", userService.findById(id));
        return "admin/logs";
    }

    @GetMapping("/admin/memberships")
    public String memberships(Model model) {
        model.addAttribute("requests", membershipService.pendingRequests());
        return "admin/memberships";
    }

    @GetMapping("/admin/ai-config")
    public String aiConfig(Model model) {
        model.addAttribute("config", aiProviderConfigService.getForAdminDisplay());
        model.addAttribute("encryptionAvailable", aiProviderConfigService.canEncrypt());
        return "admin/ai-config";
    }

    @PostMapping("/admin/ai-config")
    public String saveAiConfig(AiProviderConfig config, HttpSession session, RedirectAttributes attributes) {
        try {
            aiProviderConfigService.save(config, (Long) session.getAttribute("loginUserId"));
            operationLogService.log(session, "更新 AI 配置", "AI 配置", null, "DeepSeek 配置已更新");
            attributes.addFlashAttribute("message", "AI 配置已保存并立即生效");
        } catch (IllegalArgumentException | IllegalStateException exception) {
            attributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/ai-config";
    }

    @PostMapping("/admin/ai-config/test")
    public String testAiConnection(HttpSession session, RedirectAttributes attributes) {
        boolean connected = deepSeekClient.testConnection();
        operationLogService.log(session, "测试 AI 连接", "AI 配置", null, connected ? "连接成功" : "连接失败");
        if (connected) attributes.addFlashAttribute("message", "DeepSeek 连接成功");
        else attributes.addFlashAttribute("error", "DeepSeek 连接失败，请检查保存的配置");
        return "redirect:/admin/ai-config";
    }

    @PostMapping("/admin/memberships/{id}/approve")
    public String approveMembership(@PathVariable Long id,
                                    HttpSession session,
                                    RedirectAttributes redirectAttributes) {
        try {
            var request = membershipService.approve(id, (Long) session.getAttribute("loginUserId"));
            operationLogService.log(session, "确认会员支付", "会员申请", id, "已为用户ID " + request.getUserId() + " 开通会员");
            redirectAttributes.addFlashAttribute("message", "已确认支付并开通会员。");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/memberships";
    }
}

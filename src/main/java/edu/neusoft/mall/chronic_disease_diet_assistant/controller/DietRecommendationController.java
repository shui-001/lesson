package edu.neusoft.mall.chronic_disease_diet_assistant.controller;

import edu.neusoft.mall.chronic_disease_diet_assistant.model.DietRecommendationRequest;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.DietRecommendationResult;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.HealthIndicatorRecord;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.HealthProfile;
import edu.neusoft.mall.chronic_disease_diet_assistant.service.DietRecommendationService;
import edu.neusoft.mall.chronic_disease_diet_assistant.service.HealthIndicatorService;
import edu.neusoft.mall.chronic_disease_diet_assistant.service.HealthProfileService;
import edu.neusoft.mall.chronic_disease_diet_assistant.service.MembershipService;
import edu.neusoft.mall.chronic_disease_diet_assistant.service.OperationLogService;
import edu.neusoft.mall.chronic_disease_diet_assistant.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class DietRecommendationController {

    private final DietRecommendationService recommendationService;
    private final HealthProfileService profileService;
    private final HealthIndicatorService indicatorService;
    private final MembershipService membershipService;
    private final OperationLogService operationLogService;

    public DietRecommendationController(DietRecommendationService recommendationService,
                                        HealthProfileService profileService,
                                        HealthIndicatorService indicatorService,
                                        MembershipService membershipService,
                                        OperationLogService operationLogService) {
        this.recommendationService = recommendationService;
        this.profileService = profileService;
        this.indicatorService = indicatorService;
        this.membershipService = membershipService;
        this.operationLogService = operationLogService;
    }

    @GetMapping("/recommendations")
    public String index(@RequestParam(required = false) Long profileId,
                        @RequestParam(defaultValue = "false") boolean useLatestIndicator,
                        HttpSession session,
                        Model model,
                        RedirectAttributes redirectAttributes) {
        if (!canUseRecommendation(session)) {
            redirectAttributes.addFlashAttribute("error", "饮食推荐为会员专属功能，请先成为会员并等待管理员确认开通。");
            return "redirect:/membership";
        }
        DietRecommendationRequest request = defaultRequest();
        Long userId = currentUserId(session);
        if (profileId != null) {
            HealthProfile profile = profileService.find(profileId, userId);
            request.setProfileId(profile.getId());
            request.setPatientName(profile.getProfileName());
            request.setDiseases(profile.diseaseList());
            request.setHeightCm(profile.getHeightCm());
            request.setWeightKg(profile.getWeightKg());
        }
        if (useLatestIndicator) {
            if (fillFromLatestIndicator(request, userId)) {
                model.addAttribute("message", "已带入最近一次健康指标记录");
            } else {
                model.addAttribute("error", "当前账号还没有健康指标记录，请先在“指标趋势”中新增记录");
            }
        }
        model.addAttribute("request", request);
        model.addAttribute("diseases", recommendationService.getSupportedDiseases());
        model.addAttribute("profiles", profileService.list(userId));
        return "recommendations/form";
    }

    @PostMapping("/recommendations")
    public String recommend(@ModelAttribute("request") DietRecommendationRequest request,
                            HttpSession session,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        if (!canUseRecommendation(session)) {
            redirectAttributes.addFlashAttribute("error", "饮食推荐为会员专属功能，请先成为会员并等待管理员确认开通。");
            return "redirect:/membership";
        }
        Long userId = currentUserId(session);
        fillFromProfileIfNeeded(request, userId);
        DietRecommendationResult result = recommendationService.generateForUser(request, userId);
        operationLogService.log(session, "生成饮食推荐", "饮食推荐", null, request.getPatientName());
        model.addAttribute("request", request);
        model.addAttribute("result", result);
        model.addAttribute("diseases", recommendationService.getSupportedDiseases());
        model.addAttribute("profiles", profileService.list(userId));
        return "recommendations/form";
    }

    private boolean canUseRecommendation(HttpSession session) {
        if (UserService.ROLE_ADMIN.equals(session.getAttribute("loginUserRole"))) {
            return true;
        }
        Long userId = currentUserId(session);
        boolean member = membershipService.isMember(userId);
        session.setAttribute("loginUserMember", member);
        return member;
    }

    private DietRecommendationRequest defaultRequest() {
        DietRecommendationRequest request = new DietRecommendationRequest();
        request.setPatientName("王熙");
        request.setDiseases(List.of("diabetes"));
        request.setFastingGlucose(6.1);
        request.setHba1c(6.2);
        request.setSystolicPressure(128);
        request.setDiastolicPressure(82);
        request.setTotalCholesterol(4.8);
        request.setTriglyceride(1.5);
        request.setUricAcid(360.0);
        request.setHeightCm(170.0);
        request.setWeightKg(65.0);
        request.setPreference("少盐、少油、清淡");
        return request;
    }

    private void fillFromProfileIfNeeded(DietRecommendationRequest request, Long userId) {
        if (request.getProfileId() == null) {
            return;
        }
        HealthProfile profile = profileService.find(request.getProfileId(), userId);
        if (!List.of().equals(profile.diseaseList()) && (request.getDiseases() == null || request.getDiseases().isEmpty())) {
            request.setDiseases(profile.diseaseList());
        }
        if (request.getHeightCm() == null) {
            request.setHeightCm(profile.getHeightCm());
        }
        if (request.getWeightKg() == null) {
            request.setWeightKg(profile.getWeightKg());
        }
        if (request.getPatientName() == null || request.getPatientName().isBlank()) {
            request.setPatientName(profile.getProfileName());
        }
    }

    private boolean fillFromLatestIndicator(DietRecommendationRequest request, Long userId) {
        HealthIndicatorRecord indicator = indicatorService.latest(userId);
        if (indicator == null) {
            return false;
        }
        request.setFastingGlucose(indicator.getFastingGlucose());
        request.setHba1c(indicator.getHba1c());
        request.setSystolicPressure(indicator.getSystolicPressure());
        request.setDiastolicPressure(indicator.getDiastolicPressure());
        request.setTotalCholesterol(indicator.getTotalCholesterol());
        request.setTriglyceride(indicator.getTriglyceride());
        request.setUricAcid(indicator.getUricAcid());
        request.setHeightCm(indicator.getHeightCm());
        request.setWeightKg(indicator.getWeightKg());
        return true;
    }

    private Long currentUserId(HttpSession session) {
        return (Long) session.getAttribute("loginUserId");
    }
}

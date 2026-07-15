package edu.neusoft.mall.chronic_disease_diet_assistant.controller;

import edu.neusoft.mall.chronic_disease_diet_assistant.model.MembershipRequest;
import edu.neusoft.mall.chronic_disease_diet_assistant.service.MembershipService;
import edu.neusoft.mall.chronic_disease_diet_assistant.service.OperationLogService;
import edu.neusoft.mall.chronic_disease_diet_assistant.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class MembershipController {

    private final MembershipService membershipService;
    private final OperationLogService operationLogService;

    public MembershipController(MembershipService membershipService, OperationLogService operationLogService) {
        this.membershipService = membershipService;
        this.operationLogService = operationLogService;
    }

    @GetMapping("/membership")
    public String index(HttpSession session, Model model) {
        if (UserService.ROLE_ADMIN.equals(session.getAttribute("loginUserRole"))) {
            return "redirect:/admin/memberships";
        }
        Long userId = currentUserId(session);
        boolean member = membershipService.isMember(userId);
        MembershipRequest latestRequest = membershipService.latestRequest(userId);
        session.setAttribute("loginUserMember", member);
        model.addAttribute("isMember", member);
        model.addAttribute("latestRequest", latestRequest);
        return "membership/index";
    }

    @PostMapping("/membership/paid")
    public String paid(HttpSession session, RedirectAttributes redirectAttributes) {
        if (UserService.ROLE_ADMIN.equals(session.getAttribute("loginUserRole"))) {
            redirectAttributes.addFlashAttribute("error", "管理员无需提交会员申请。");
            return "redirect:/admin/memberships";
        }
        try {
            MembershipRequest request = membershipService.submitPaid(currentUserId(session));
            operationLogService.log(session, "提交会员支付确认", "会员申请", request.getId(), "用户已点击已支付，等待管理员确认");
            redirectAttributes.addFlashAttribute("message", "已提交支付确认，请等待管理员审核开通会员。");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/membership";
    }

    private Long currentUserId(HttpSession session) {
        return (Long) session.getAttribute("loginUserId");
    }
}

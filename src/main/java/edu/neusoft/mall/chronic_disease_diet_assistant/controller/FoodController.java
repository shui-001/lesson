package edu.neusoft.mall.chronic_disease_diet_assistant.controller;

import edu.neusoft.mall.chronic_disease_diet_assistant.model.FoodItem;
import edu.neusoft.mall.chronic_disease_diet_assistant.service.DietRecommendationService;
import edu.neusoft.mall.chronic_disease_diet_assistant.service.FoodItemService;
import edu.neusoft.mall.chronic_disease_diet_assistant.service.OperationLogService;
import edu.neusoft.mall.chronic_disease_diet_assistant.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class FoodController {

    private final FoodItemService foodItemService;
    private final DietRecommendationService recommendationService;
    private final OperationLogService operationLogService;

    public FoodController(FoodItemService foodItemService,
                          DietRecommendationService recommendationService,
                          OperationLogService operationLogService) {
        this.foodItemService = foodItemService;
        this.recommendationService = recommendationService;
        this.operationLogService = operationLogService;
    }

    @GetMapping("/foods")
    public String list(@RequestParam(defaultValue = "") String keyword,
                       @RequestParam(defaultValue = "") String category,
                       @RequestParam(defaultValue = "") String suitableDisease,
                       @RequestParam(defaultValue = "1") int page,
                       HttpSession session,
                       Model model) {
        model.addAttribute("keyword", keyword);
        model.addAttribute("category", category);
        model.addAttribute("suitableDisease", suitableDisease);
        model.addAttribute("pageResult", foodItemService.search(keyword, category, suitableDisease, page, 8));
        model.addAttribute("categories", foodItemService.findAllCategories());
        model.addAttribute("diseases", recommendationService.getSupportedDiseases());
        model.addAttribute("isAdmin", isAdmin(session));
        return "foods/list";
    }

    @GetMapping("/foods/new")
    public String create(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("error", "只有管理员可以维护食物库");
            return "redirect:/foods";
        }
        model.addAttribute("food", new FoodItem());
        return "foods/form";
    }

    @GetMapping("/foods/{id}/edit")
    public String edit(@PathVariable Long id, HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("error", "只有管理员可以维护食物库");
            return "redirect:/foods";
        }
        model.addAttribute("food", foodItemService.find(id));
        return "foods/form";
    }

    @PostMapping("/foods")
    public String save(@ModelAttribute FoodItem foodItem, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("error", "只有管理员可以维护食物库");
            return "redirect:/foods";
        }
        try {
            boolean creating = foodItem.getId() == null;
            foodItemService.save(foodItem);
            operationLogService.log(session, creating ? "新增食物" : "保存食物", "食物", foodItem.getId(), foodItem.getName());
            redirectAttributes.addFlashAttribute("message", "食物信息已保存");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/foods";
    }

    @PostMapping("/foods/{id}/delete")
    public String delete(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("error", "只有管理员可以维护食物库");
            return "redirect:/foods";
        }
        foodItemService.delete(id);
        operationLogService.log(session, "删除食物", "食物", id, "删除食物");
        redirectAttributes.addFlashAttribute("message", "食物信息已删除");
        return "redirect:/foods";
    }

    private boolean isAdmin(HttpSession session) {
        return UserService.ROLE_ADMIN.equals(session.getAttribute("loginUserRole"));
    }
}

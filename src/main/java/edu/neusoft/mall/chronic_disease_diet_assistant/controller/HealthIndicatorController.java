package edu.neusoft.mall.chronic_disease_diet_assistant.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.HealthIndicatorRecord;
import edu.neusoft.mall.chronic_disease_diet_assistant.service.HealthIndicatorService;
import edu.neusoft.mall.chronic_disease_diet_assistant.service.OperationLogService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Controller
public class HealthIndicatorController {

    private final HealthIndicatorService indicatorService;
    private final OperationLogService operationLogService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public HealthIndicatorController(HealthIndicatorService indicatorService, OperationLogService operationLogService) {
        this.indicatorService = indicatorService;
        this.operationLogService = operationLogService;
    }

    @GetMapping("/indicators")
    public String list(HttpSession session, Model model) throws JsonProcessingException {
        Long userId = currentUserId(session);
        List<HealthIndicatorRecord> records = indicatorService.list(userId);
        HealthIndicatorRecord latest = records.isEmpty() ? null : records.get(0);

        model.addAttribute("indicator", defaultIndicator());
        model.addAttribute("records", records);
        model.addAttribute("latestIndicator", latest);
        model.addAttribute("recordCount", records.size());
        model.addAttribute("abnormalCount", indicatorService.abnormalCount(latest));
        model.addAttribute("warnings", indicatorService.warnings(latest));
        model.addAttribute("chartLabels", objectMapper.writeValueAsString(chartLabels(records)));
        model.addAttribute("glucoseValues", objectMapper.writeValueAsString(chartValues(records, "glucose")));
        model.addAttribute("systolicValues", objectMapper.writeValueAsString(chartValues(records, "systolic")));
        model.addAttribute("diastolicValues", objectMapper.writeValueAsString(chartValues(records, "diastolic")));
        model.addAttribute("uricAcidValues", objectMapper.writeValueAsString(chartValues(records, "uricAcid")));
        return "indicators/list";
    }

    @PostMapping("/indicators")
    public String save(@ModelAttribute("indicator") HealthIndicatorRecord record,
                       HttpSession session,
                       RedirectAttributes redirectAttributes) {
        try {
            indicatorService.save(record, currentUserId(session));
            operationLogService.log(session, "新增指标记录", "指标记录", record.getId(), String.valueOf(record.getRecordDate()));
            redirectAttributes.addFlashAttribute("message", "指标记录已保存");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/indicators";
    }

    @PostMapping("/indicators/{id}/delete")
    public String delete(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            indicatorService.delete(id, currentUserId(session));
            operationLogService.log(session, "删除指标记录", "指标记录", id, "删除指标记录");
            redirectAttributes.addFlashAttribute("message", "指标记录已删除");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/indicators";
    }

    private List<String> chartLabels(List<HealthIndicatorRecord> records) {
        List<HealthIndicatorRecord> ordered = latestSeven(records);
        return ordered.stream().map(record -> record.getRecordDate().toString()).toList();
    }

    private List<Double> chartValues(List<HealthIndicatorRecord> records, String type) {
        List<Double> values = new ArrayList<>();
        for (HealthIndicatorRecord record : latestSeven(records)) {
            values.add(switch (type) {
                case "glucose" -> record.getFastingGlucose();
                case "systolic" -> record.getSystolicPressure() == null ? null : record.getSystolicPressure().doubleValue();
                case "diastolic" -> record.getDiastolicPressure() == null ? null : record.getDiastolicPressure().doubleValue();
                case "uricAcid" -> record.getUricAcid();
                default -> null;
            });
        }
        return values;
    }

    private List<HealthIndicatorRecord> latestSeven(List<HealthIndicatorRecord> records) {
        List<HealthIndicatorRecord> copy = new ArrayList<>(records.subList(0, Math.min(records.size(), 7)));
        Collections.reverse(copy);
        return copy;
    }

    private Long currentUserId(HttpSession session) {
        return (Long) session.getAttribute("loginUserId");
    }

    private HealthIndicatorRecord defaultIndicator() {
        HealthIndicatorRecord record = new HealthIndicatorRecord();
        record.setRecordDate(LocalDate.now());
        record.setFastingGlucose(6.1);
        record.setHba1c(6.0);
        record.setSystolicPressure(120);
        record.setDiastolicPressure(80);
        record.setTotalCholesterol(5.2);
        record.setTriglyceride(1.7);
        record.setUricAcid(420.0);
        record.setHeightCm(170.0);
        record.setWeightKg(65.0);
        return record;
    }
}

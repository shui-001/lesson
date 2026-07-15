package edu.neusoft.mall.chronic_disease_diet_assistant.model;

public class HealthRiskSummary {

    private Double bmi;
    private String bmiLabel;
    private int abnormalCount;
    private String riskLevel;
    private String riskLabel;
    private String advice;

    public Double getBmi() {
        return bmi;
    }

    public void setBmi(Double bmi) {
        this.bmi = bmi;
    }

    public String getBmiLabel() {
        return bmiLabel;
    }

    public void setBmiLabel(String bmiLabel) {
        this.bmiLabel = bmiLabel;
    }

    public int getAbnormalCount() {
        return abnormalCount;
    }

    public void setAbnormalCount(int abnormalCount) {
        this.abnormalCount = abnormalCount;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    public String getRiskLabel() {
        return riskLabel;
    }

    public void setRiskLabel(String riskLabel) {
        this.riskLabel = riskLabel;
    }

    public String getAdvice() {
        return advice;
    }

    public void setAdvice(String advice) {
        this.advice = advice;
    }

    public boolean hasBmi() {
        return bmi != null;
    }
}

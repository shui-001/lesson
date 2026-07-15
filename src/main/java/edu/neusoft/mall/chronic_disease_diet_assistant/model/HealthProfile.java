package edu.neusoft.mall.chronic_disease_diet_assistant.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class HealthProfile {

    private Long id;
    private Long userId;
    private String profileName;
    private String gender;
    private Integer age;
    private Double heightCm;
    private Double weightKg;
    private String diseases;
    private String note;
    private String ownerUsername;
    private LocalDateTime createdAt;

    public List<String> diseaseList() {
        if (diseases == null || diseases.isBlank()) {
            return new ArrayList<>();
        }
        return new ArrayList<>(Arrays.asList(diseases.split(",")));
    }

    public List<String> getDiseaseList() {
        return diseaseList();
    }

    public void setDiseaseList(List<String> diseaseList) {
        this.diseases = diseaseList == null ? "" : String.join(",", diseaseList);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getProfileName() {
        return profileName;
    }

    public void setProfileName(String profileName) {
        this.profileName = profileName;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public Double getHeightCm() {
        return heightCm;
    }

    public void setHeightCm(Double heightCm) {
        this.heightCm = heightCm;
    }

    public Double getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(Double weightKg) {
        this.weightKg = weightKg;
    }

    public String getDiseases() {
        return diseases;
    }

    public void setDiseases(String diseases) {
        this.diseases = diseases;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getOwnerUsername() {
        return ownerUsername;
    }

    public void setOwnerUsername(String ownerUsername) {
        this.ownerUsername = ownerUsername;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

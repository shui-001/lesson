package edu.neusoft.mall.chronic_disease_diet_assistant.service;

import edu.neusoft.mall.chronic_disease_diet_assistant.mapper.HealthProfileMapper;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.HealthProfile;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class HealthProfileService {

    private final HealthProfileMapper profileMapper;

    public HealthProfileService(HealthProfileMapper profileMapper) {
        this.profileMapper = profileMapper;
    }

    public List<HealthProfile> list(Long userId) {
        return profileMapper.findByUserId(userId);
    }

    public List<HealthProfile> listAll() {
        return profileMapper.findAll();
    }

    public int countAll() {
        return profileMapper.countAll();
    }

    public HealthProfile find(Long id, Long userId) {
        HealthProfile profile = profileMapper.findByIdAndUserId(id, userId);
        if (profile == null) {
            throw new IllegalArgumentException("健康档案不存在");
        }
        return profile;
    }

    public void save(HealthProfile profile, Long userId) {
        if (!StringUtils.hasText(profile.getProfileName())) {
            throw new IllegalArgumentException("档案名称不能为空");
        }
        profile.setUserId(userId);
        if (profile.getId() == null) {
            profileMapper.insert(profile);
        } else {
            profileMapper.update(profile);
        }
    }

    public void delete(Long id, Long userId) {
        profileMapper.delete(id, userId);
    }
}

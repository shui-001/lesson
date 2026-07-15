package edu.neusoft.mall.chronic_disease_diet_assistant.service;

import edu.neusoft.mall.chronic_disease_diet_assistant.mapper.MembershipRequestMapper;
import edu.neusoft.mall.chronic_disease_diet_assistant.mapper.UserAccountMapper;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.MembershipRequest;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.UserAccount;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MembershipService {

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_APPROVED = "APPROVED";

    private final MembershipRequestMapper requestMapper;
    private final UserAccountMapper userMapper;

    public MembershipService(MembershipRequestMapper requestMapper, UserAccountMapper userMapper) {
        this.requestMapper = requestMapper;
        this.userMapper = userMapper;
    }

    public boolean isMember(Long userId) {
        UserAccount user = userMapper.findById(userId);
        return user != null && user.isMember();
    }

    public MembershipRequest latestRequest(Long userId) {
        return requestMapper.findLatestByUserId(userId);
    }

    public MembershipRequest submitPaid(Long userId) {
        if (isMember(userId)) {
            throw new IllegalArgumentException("当前账号已经是会员");
        }
        MembershipRequest latest = latestRequest(userId);
        if (latest != null && STATUS_PENDING.equals(latest.getStatus())) {
            return latest;
        }
        MembershipRequest request = new MembershipRequest();
        request.setUserId(userId);
        request.setStatus(STATUS_PENDING);
        requestMapper.insert(request);
        return request;
    }

    public List<MembershipRequest> pendingRequests() {
        return requestMapper.findPending();
    }

    public int countPending() {
        return requestMapper.countPending();
    }

    public MembershipRequest approve(Long requestId, Long adminId) {
        MembershipRequest request = requestMapper.findById(requestId);
        if (request == null) {
            throw new IllegalArgumentException("会员申请不存在");
        }
        if (!STATUS_PENDING.equals(request.getStatus())) {
            throw new IllegalArgumentException("该会员申请已处理");
        }
        int updated = requestMapper.approve(requestId, adminId);
        if (updated == 0) {
            throw new IllegalArgumentException("该会员申请已处理");
        }
        userMapper.updateMember(request.getUserId(), true);
        return request;
    }
}

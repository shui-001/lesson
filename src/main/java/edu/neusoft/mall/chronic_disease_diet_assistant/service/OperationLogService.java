package edu.neusoft.mall.chronic_disease_diet_assistant.service;

import edu.neusoft.mall.chronic_disease_diet_assistant.mapper.OperationLogMapper;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.OperationLog;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.UserAccount;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OperationLogService {

    private final OperationLogMapper logMapper;

    public OperationLogService(OperationLogMapper logMapper) {
        this.logMapper = logMapper;
    }

    public void log(HttpSession session, String action, String targetType, Long targetId, String detail) {
        OperationLog log = new OperationLog();
        log.setOperatorId((Long) session.getAttribute("loginUserId"));
        log.setOperatorUsername((String) session.getAttribute("loginUsername"));
        log.setOperatorRole((String) session.getAttribute("loginUserRole"));
        log.setAction(action);
        log.setTargetType(targetType);
        log.setTargetId(targetId);
        log.setDetail(detail);
        logMapper.insert(log);
    }

    public void log(UserAccount user, String action, String targetType, Long targetId, String detail) {
        OperationLog log = new OperationLog();
        log.setOperatorId(user.getId());
        log.setOperatorUsername(user.getUsername());
        log.setOperatorRole(user.getRole());
        log.setAction(action);
        log.setTargetType(targetType);
        log.setTargetId(targetId);
        log.setDetail(detail);
        logMapper.insert(log);
    }

    public List<OperationLog> recent() {
        return logMapper.findRecent(100);
    }

    public List<OperationLog> findByOperatorId(Long operatorId) {
        return logMapper.findByOperatorId(operatorId);
    }
}

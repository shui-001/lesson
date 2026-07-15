package edu.neusoft.mall.chronic_disease_diet_assistant.config;

import edu.neusoft.mall.chronic_disease_diet_assistant.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AdminInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        if (session != null && UserService.ROLE_ADMIN.equals(session.getAttribute("loginUserRole"))) {
            return true;
        }
        response.sendRedirect("/dashboard");
        return false;
    }
}

package com.portal.academia.config;

import com.portal.academia.entity.User;
import com.portal.academia.repository.UserRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class ActiveAccountInterceptor implements HandlerInterceptor {

    private final UserRepository userRepository;

    public ActiveAccountInterceptor(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) throws Exception {

        String uri = request.getRequestURI();

        if (!uri.startsWith("/student/")
                && !uri.startsWith("/recruiter/")) {
            return true;
        }

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("/login");
            return false;
        }

        Long userId = (Long) session.getAttribute("userId");

        User user = userRepository.findById(userId).orElse(null);

        if (user == null || !Boolean.TRUE.equals(user.getActive())) {
            session.invalidate();
            response.sendRedirect("/login?deactivated");
            return false;
        }

        return true;
    }
}
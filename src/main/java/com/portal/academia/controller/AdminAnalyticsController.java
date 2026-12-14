
package com.portal.academia.controller;

import com.portal.academia.entity.User;
import com.portal.academia.repository.UserRepository;
import com.portal.academia.service.AdminAnalyticsService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/analytics")
public class AdminAnalyticsController {

    private final AdminAnalyticsService analyticsService;
    private final UserRepository userRepository;

    public AdminAnalyticsController(
            AdminAnalyticsService analyticsService,
            UserRepository userRepository) {

        this.analyticsService = analyticsService;
        this.userRepository = userRepository;
    }

    // Validate admin session against database
    private User getAuthorizedAdmin(HttpSession session) {

        Object userId = session.getAttribute("userId");
        Object userRole = session.getAttribute("userRole");

        if (!(userId instanceof Long)
                || !"ADMIN".equals(userRole)) {

            session.invalidate();
            return null;
        }

        User admin = userRepository.findById((Long) userId)
                .orElse(null);

        if (admin == null
                || !"ADMIN".equals(admin.getRole())
                || !Boolean.TRUE.equals(admin.getActive())) {

            session.invalidate();
            return null;
        }

        return admin;
    }

    @GetMapping
    public String showAnalytics(
            Model model,
            HttpSession session) {

        User admin = getAuthorizedAdmin(session);

        if (admin == null) {
            return "redirect:/login";
        }

        model.addAttribute("adminName", admin.getName());

        // Existing analytics
        model.addAttribute(
                "departmentPlacementRates",
                analyticsService.getDepartmentPlacementRates()
        );

        model.addAttribute(
                "topRecruitingCompanies",
                analyticsService.getTopRecruitingCompanies()
        );

        model.addAttribute(
                "inDemandSkills",
                analyticsService.getInDemandSkills()
        );

        // PPO analytics
        model.addAttribute(
                "ppoStatistics",
                analyticsService.getPPOStatistics()
        );

        model.addAttribute(
                "companyPPOStatistics",
                analyticsService.getCompanyWisePPOStatistics()
        );

        return "admin-analytics";
    }
}

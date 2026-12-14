
package com.portal.academia.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class LogoutController {

    @PostMapping("/logout")
    public String logout(HttpServletRequest request) {

        // Get the existing session without creating a new one.
        HttpSession session = request.getSession(false);

        // Invalidate the session and remove all stored login details.
        if (session != null) {
            session.invalidate();
        }

        // Redirect to the login page.
        return "redirect:/login?logout";
    }
}

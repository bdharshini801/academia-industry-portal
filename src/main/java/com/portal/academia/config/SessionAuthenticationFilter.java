
package com.portal.academia.config;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import com.portal.academia.entity.User;
import com.portal.academia.repository.UserRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

public class SessionAuthenticationFilter extends OncePerRequestFilter {

    private final UserRepository userRepository;

    private static final Set<String> ALLOWED_ROLES =
            Set.of("STUDENT", "RECRUITER", "ADMIN");

    public SessionAuthenticationFilter(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session != null) {
            Object sessionUserId = session.getAttribute("userId");
            Object sessionRoleValue = session.getAttribute("userRole");

            if (sessionUserId instanceof Number number) {

                User user = userRepository.findById(number.longValue())
                        .orElse(null);

                String sessionRole = sessionRoleValue instanceof String
                        ? ((String) sessionRoleValue).toUpperCase(Locale.ROOT)
                        : "";

                String databaseRole = user != null && user.getRole() != null
                        ? user.getRole().toUpperCase(Locale.ROOT)
                        : "";

                boolean validUser =
                        user != null
                        && Boolean.TRUE.equals(user.getActive())
                        && ALLOWED_ROLES.contains(databaseRole)
                        && databaseRole.equals(sessionRole);

                if (validUser) {
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    user.getEmail(),
                                    null,
                                    List.of(new SimpleGrantedAuthority(
                                            "ROLE_" + databaseRole))
                            );

                    authentication.setDetails(
                            new WebAuthenticationDetailsSource()
                                    .buildDetails(request)
                    );

                    SecurityContextHolder.getContext()
                            .setAuthentication(authentication);

                } else {
                    SecurityContextHolder.clearContext();
                    session.invalidate();
                }

            } else if (sessionUserId != null || sessionRoleValue != null) {
                SecurityContextHolder.clearContext();
                session.invalidate();
            }
        }

        filterChain.doFilter(request, response);
    }
}


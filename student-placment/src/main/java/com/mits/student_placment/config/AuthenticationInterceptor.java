package com.mits.student_placment.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthenticationInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) throws Exception {

        String path = request.getRequestURI();
        String method = request.getMethod();

        HttpSession session = request.getSession(false);

        boolean studentLoggedIn =
                session != null &&
                session.getAttribute("studentId") != null;

        boolean adminLoggedIn =
                session != null &&
                session.getAttribute("adminId") != null;

        // Public endpoints
        if (path.equals("/api/students/register") ||
            path.equals("/api/students/login") ||
            path.equals("/api/admin/login")) {

            return true;
        }

        // Disable temporary admin setup
        if (path.equals("/api/admin/setup")) {
            response.sendError(403, "Admin setup is disabled");
            return false;
        }

        // Student-only endpoints
        boolean studentEndpoint =
                path.equals("/api/students/me") ||
                path.equals("/api/students/logout") ||
                path.equals("/api/students/me/resume") ||
                path.equals("/api/students/me/profile-completion") ||
                path.equals("/api/students/me/recommended-drives") ||
                path.equals("/api/applications/my") ||
                path.matches("/api/applications/apply/\\d+") ||
                path.matches("/api/drives/\\d+/eligibility");

        if (studentEndpoint) {

            if (!studentLoggedIn) {
                response.sendError(401, "Student login required");
                return false;
            }

            if (adminLoggedIn) {
                response.sendError(403, "Student access required");
                return false;
            }

            return true;
        }

        // Admin-only endpoints
        boolean adminEndpoint =
                path.startsWith("/api/admin/") ||
                path.equals("/api/applications") ||
                path.equals("/api/applications/") ||
                path.matches("/api/applications/\\d+/status") ||
                path.equals("/api/students") ||
                path.equals("/api/students/") ||
                path.matches("/api/students/\\d+/resume");

        boolean managementOperation =
                method.equals("POST") ||
                method.equals("PUT") ||
                method.equals("DELETE");

        if (managementOperation &&
            (path.startsWith("/api/companies") ||
             path.startsWith("/api/drives"))) {

            adminEndpoint = true;
        }

        if (adminEndpoint) {

            if (!adminLoggedIn) {
                response.sendError(401, "Admin login required");
                return false;
            }

            if (studentLoggedIn) {
                response.sendError(403, "Admin access required");
                return false;
            }

            return true;
        }

        // Public GET browsing
        if (method.equals("GET") &&
            (path.startsWith("/api/companies") ||
             path.startsWith("/api/drives"))) {

            return true;
        }

        response.sendError(403, "Access denied");
        return false;
    }
}
package com.smartfps.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Runs before every /api/admin/** and /api/customer/** call.
 * Checks the login stored in the session:
 *   not logged in -> 401, wrong role -> 403.
 */
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession session = request.getSession(false);
        String role = (session == null) ? null : (String) session.getAttribute("role");
        String needed = request.getRequestURI().startsWith("/api/admin") ? "ADMIN" : "CUSTOMER";

        if (role == null) {
            sendError(response, 401, "Please login first");
            return false;
        }
        if (!role.equals(needed)) {
            sendError(response, 403, "Access denied for your role");
            return false;
        }
        return true;
    }

    private void sendError(HttpServletResponse response, int status, String message) throws Exception {
        response.setStatus(status);
        response.setContentType("application/json");
        response.getWriter().write("{\"error\":\"" + message + "\"}");
    }
}

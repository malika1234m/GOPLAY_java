package com.goplay.core;

import com.fasterxml.jackson.databind.ObjectMapper;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;

/**
 * Base Controller class providing common controller functionality
 * All controllers should extend this class
 */
public abstract class BaseController {
    protected HttpServletRequest request;
    protected HttpServletResponse response;
    public HttpSession session;
    protected ObjectMapper objectMapper;

    public BaseController() {
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Initialize controller with request and response
     */
    public void init(HttpServletRequest request, HttpServletResponse response) {
        this.request = request;
        this.response = response;
        this.session = request.getSession();
    }

    /**
     * Render a view
     */
    public void view(String viewPath, Map<String, Object> data) throws ServletException, IOException {
        // Set all data as request attributes
        if (data != null) {
            for (Map.Entry<String, Object> entry : data.entrySet()) {
                request.setAttribute(entry.getKey(), entry.getValue());
            }
        }

        // Forward to JSP
        String jspPath = "/WEB-INF/views/" + viewPath + ".jsp";
        RequestDispatcher dispatcher = request.getRequestDispatcher(jspPath);
        dispatcher.forward(request, response);
    }

    /**
     * Render a view without data
     */
    public void view(String viewPath) throws ServletException, IOException {
        view(viewPath, null);
    }

    /**
     * Return JSON response
     */
    public void json(Object data) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        out.print(objectMapper.writeValueAsString(data));
        out.flush();
    }

    /**
     * Return JSON response with status code
     */
    public void json(Object data, int statusCode) throws IOException {
        response.setStatus(statusCode);
        json(data);
    }

    /**
     * Return success JSON response
     */
    public void jsonSuccess(String message, Object data) throws IOException {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", message);
        response.put("data", data);
        json(response);
    }

    /**
     * Return error JSON response
     */
    public void jsonError(String message, int statusCode) throws IOException {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        json(response, statusCode);
    }

    /**
     * Redirect to another URL
     */
    public void redirect(String url) throws IOException {
        response.sendRedirect(url);
    }

    /**
     * Get parameter from request
     */
    public String getParam(String name) {
        return request.getParameter(name);
    }

    /**
     * Get parameter with default value
     */
    public String getParam(String name, String defaultValue) {
        String value = request.getParameter(name);
        return value != null ? value : defaultValue;
    }

    /**
     * Get integer parameter
     */
    public Integer getIntParam(String name) {
        String value = request.getParameter(name);
        if (value != null) {
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    /**
     * Get long parameter
     */
    public Long getLongParam(String name) {
        String value = request.getParameter(name);
        if (value != null) {
            try {
                return Long.parseLong(value);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    /**
     * Get double parameter
     */
    public Double getDoubleParam(String name) {
        String value = request.getParameter(name);
        if (value != null) {
            try {
                return Double.parseDouble(value);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    /**
     * Set session attribute
     */
    public void setSession(String name, Object value) {
        session.setAttribute(name, value);
    }

    /**
     * Get session attribute
     */
    public Object getSession(String name) {
        return session.getAttribute(name);
    }

    /**
     * Remove session attribute
     */
    public void removeSession(String name) {
        session.removeAttribute(name);
    }

    /**
     * Get current user ID from session
     */
    public Long getCurrentUserId() {
        Object userId = getSession("user_id");
        if (userId instanceof Long) {
            return (Long) userId;
        } else if (userId instanceof Integer) {
            return ((Integer) userId).longValue();
        }
        return null;
    }

    /**
     * Get current user role from session
     */
    public String getCurrentUserRole() {
        return (String) getSession("user_role");
    }

    /**
     * Check if user is authenticated
     */
    public boolean isAuthenticated() {
        return getCurrentUserId() != null;
    }

    /**
     * Check if user has a specific role
     */
    public boolean hasRole(String role) {
        String userRole = getCurrentUserRole();
        return userRole != null && userRole.equalsIgnoreCase(role);
    }

    /**
     * Require authentication - redirect to login if not authenticated
     */
    public boolean requireAuth() throws IOException {
        if (!isAuthenticated()) {
            redirect("/auth/login");
            return false;
        }
        return true;
    }

    /**
     * Require specific role - redirect if not authorized
     */
    public boolean requireRole(String role) throws IOException {
        if (!isAuthenticated()) {
            redirect("/auth/login");
            return false;
        }
        if (!hasRole(role)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied");
            return false;
        }
        return true;
    }

    /**
     * Get request method
     */
    public String getMethod() {
        return request.getMethod();
    }

    /**
     * Check if request is POST
     */
    public boolean isPost() {
        return "POST".equalsIgnoreCase(getMethod());
    }

    /**
     * Check if request is GET
     */
    public boolean isGet() {
        return "GET".equalsIgnoreCase(getMethod());
    }

    /**
     * Check if request is AJAX
     */
    public boolean isAjax() {
        String requestedWith = request.getHeader("X-Requested-With");
        return "XMLHttpRequest".equals(requestedWith);
    }
}

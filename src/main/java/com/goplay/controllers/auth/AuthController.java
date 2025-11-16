package com.goplay.controllers.auth;

import com.goplay.core.BaseController;
import com.goplay.models.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * Authentication Controller
 * Handles user login, registration, and logout
 */
@WebServlet(name = "AuthController", urlPatterns = {"/auth/*"})
public class AuthController extends HttpServlet {
    private BaseController baseController = new BaseController() {};
    private User userModel = new User();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        baseController.init(request, response);
        String action = getAction(request);

        try {
            switch (action) {
                case "login":
                    showLogin();
                    break;
                case "register":
                    showRegister();
                    break;
                case "logout":
                    logout();
                    break;
                default:
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        baseController.init(request, response);
        String action = getAction(request);

        try {
            switch (action) {
                case "login":
                    processLogin();
                    break;
                case "register":
                    processRegister();
                    break;
                default:
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Show login page
     */
    private void showLogin() throws ServletException, IOException {
        if (baseController.isAuthenticated()) {
            baseController.redirect("/");
            return;
        }
        baseController.view("auth/login");
    }

    /**
     * Show registration page
     */
    private void showRegister() throws ServletException, IOException {
        if (baseController.isAuthenticated()) {
            baseController.redirect("/");
            return;
        }
        baseController.view("auth/register");
    }

    /**
     * Process login
     */
    private void processLogin() throws SQLException, IOException {
        String emailOrUsername = baseController.getParam("email");
        String password = baseController.getParam("password");

        // Validate input
        if (emailOrUsername == null || password == null ||
            emailOrUsername.trim().isEmpty() || password.trim().isEmpty()) {
            baseController.jsonError("Email and password are required", HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        // Authenticate user
        User user = userModel.authenticate(emailOrUsername, password);

        if (user != null) {
            // Set session
            baseController.setSession("user_id", user.getId());
            baseController.setSession("user_role", user.getRole());
            baseController.setSession("user_name", user.getFullName());

            // Return success response
            Map<String, Object> data = new HashMap<>();
            data.put("user_id", user.getId());
            data.put("role", user.getRole());
            data.put("redirect", getRedirectUrl(user.getRole()));

            baseController.jsonSuccess("Login successful", data);
        } else {
            baseController.jsonError("Invalid credentials", HttpServletResponse.SC_UNAUTHORIZED);
        }
    }

    /**
     * Process registration
     */
    private void processRegister() throws SQLException, IOException, ServletException {
        String username = baseController.getParam("username");
        String email = baseController.getParam("email");
        String password = baseController.getParam("password");
        String confirmPassword = baseController.getParam("confirm_password");
        String fullName = baseController.getParam("full_name");
        String phone = baseController.getParam("phone");
        String role = baseController.getParam("role", "user");

        // Validate input
        if (username == null || email == null || password == null || fullName == null ||
            username.trim().isEmpty() || email.trim().isEmpty() ||
            password.trim().isEmpty() || fullName.trim().isEmpty()) {
            baseController.jsonError("All fields are required", HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        // Validate password match
        if (!password.equals(confirmPassword)) {
            baseController.jsonError("Passwords do not match", HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        // Check if email exists
        if (userModel.emailExists(email)) {
            baseController.jsonError("Email already exists", HttpServletResponse.SC_CONFLICT);
            return;
        }

        // Check if username exists
        if (userModel.usernameExists(username)) {
            baseController.jsonError("Username already exists", HttpServletResponse.SC_CONFLICT);
            return;
        }

        // Create user
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(password);
        user.setFullName(fullName);
        user.setPhone(phone);
        user.setRole(role);

        long userId = user.create();

        if (userId > 0) {
            // Set session
            baseController.setSession("user_id", userId);
            baseController.setSession("user_role", role);
            baseController.setSession("user_name", fullName);

            // Return success response
            Map<String, Object> data = new HashMap<>();
            data.put("user_id", userId);
            data.put("role", role);
            data.put("redirect", getRedirectUrl(role));

            baseController.jsonSuccess("Registration successful", data);
        } else {
            baseController.jsonError("Registration failed", HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Logout
     */
    private void logout() throws IOException {
        baseController.session.invalidate();
        baseController.redirect("/auth/login");
    }

    /**
     * Get redirect URL based on user role
     */
    private String getRedirectUrl(String role) {
        switch (role.toLowerCase()) {
            case "admin":
                return "/admin/dashboard";
            case "coach":
                return "/coach/dashboard";
            case "ground_owner":
                return "/ground/dashboard";
            case "shop_owner":
                return "/shop/dashboard";
            default:
                return "/";
        }
    }

    /**
     * Extract action from request path
     */
    private String getAction(HttpServletRequest request) {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            return "login";
        }
        return pathInfo.substring(1).split("/")[0];
    }
}

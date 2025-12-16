package com.goplay.controllers;

import com.goplay.core.BaseController;
import com.goplay.models.Coach;
import com.goplay.models.Ground;
import com.goplay.models.Product;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Home Controller
 * Handles home page and general routes
 */
@WebServlet(name = "HomeController", urlPatterns = {"", "/", "/home", "/about", "/contact"})
public class HomeController extends HttpServlet {
    private BaseController baseController = new BaseController() {};
    private Coach coachModel = new Coach();
    private Ground groundModel = new Ground();
    private Product productModel = new Product();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        baseController.init(request, response);
        String path = request.getServletPath();

        try {
            switch (path) {
                case "":
                case "/":
                case "/home":
                    showHome();
                    break;
                case "/about":
                    showAbout();
                    break;
                case "/contact":
                    showContact();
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
     * Show home page with featured content
     */
    private void showHome() throws ServletException, IOException {
        Map<String, Object> data = new HashMap<>();

        try {
            // Get featured coaches (handle empty results gracefully)
            List<Coach> topCoaches = coachModel.getTopRated(6);
            data.put("featured_coaches", topCoaches != null ? topCoaches : new ArrayList<Coach>());

            // Get featured grounds (handle empty results gracefully)
            List<Ground> topGrounds = groundModel.getTopRated(6);
            data.put("featured_grounds", topGrounds != null ? topGrounds : new ArrayList<Ground>());

            // Get featured products (handle empty results gracefully)
            List<Product> topProducts = productModel.getTopSelling(6);
            data.put("featured_products", topProducts != null ? topProducts : new ArrayList<Product>());
        } catch (SQLException e) {
            // Log the error but don't crash the page
            e.printStackTrace();
            data.put("featured_coaches", new ArrayList<Coach>());
            data.put("featured_grounds", new ArrayList<Ground>());
            data.put("featured_products", new ArrayList<Product>());
        }

        // Get current user info if authenticated
        if (baseController.isAuthenticated()) {
            data.put("user_id", baseController.getCurrentUserId());
            data.put("user_role", baseController.getCurrentUserRole());
        }

        baseController.view("home/index", data);
    }

    /**
     * Show about page
     */
    private void showAbout() throws ServletException, IOException {
        baseController.view("home/about");
    }

    /**
     * Show contact page
     */
    private void showContact() throws ServletException, IOException {
        baseController.view("home/contact");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        baseController.init(request, response);
        String path = request.getServletPath();

        try {
            if ("/contact".equals(path)) {
                processContactForm();
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Process contact form submission
     */
    private void processContactForm() throws IOException {
        String name = baseController.getParam("name");
        String email = baseController.getParam("email");
        String subject = baseController.getParam("subject");
        String message = baseController.getParam("message");

        // Validate input
        if (name == null || email == null || subject == null || message == null ||
            name.trim().isEmpty() || email.trim().isEmpty() ||
            subject.trim().isEmpty() || message.trim().isEmpty()) {
            baseController.jsonError("All fields are required", HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        // TODO: Send email or save to database
        // For now, just return success
        baseController.jsonSuccess("Message sent successfully", null);
    }
}

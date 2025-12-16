package com.goplay.controllers;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet(name = "TestController", urlPatterns = {"/test"})
public class TestController extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
        out.println("<h1>Test Page - GoPlay is Running!</h1>");
        out.println("<p>If you see this, the servlet container is working.</p>");
        out.println("<ul>");
        out.println("<li><a href='" + request.getContextPath() + "/auth/login'>Login Page</a></li>");
        out.println("<li><a href='" + request.getContextPath() + "/auth/register'>Register Page</a></li>");
        out.println("</ul>");
    }
}

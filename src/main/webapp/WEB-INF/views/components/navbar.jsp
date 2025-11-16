<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<nav class="navbar">
    <div class="container">
        <div class="navbar-brand">
            <a href="${pageContext.request.contextPath}/">
                <img src="${pageContext.request.contextPath}/assets/images/logo.png" alt="GoPlay">
                <span>GoPlay</span>
            </a>
        </div>

        <ul class="navbar-menu">
            <li><a href="${pageContext.request.contextPath}/">Home</a></li>
            <li><a href="${pageContext.request.contextPath}/grounds">Grounds</a></li>
            <li><a href="${pageContext.request.contextPath}/coaches">Coaches</a></li>
            <li><a href="${pageContext.request.contextPath}/shop">Shop</a></li>
            <li><a href="${pageContext.request.contextPath}/about">About</a></li>
        </ul>

        <div class="navbar-actions">
            <c:choose>
                <c:when test="${not empty sessionScope.user_id}">
                    <a href="${pageContext.request.contextPath}/cart" class="btn-icon">
                        <span class="icon">🛒</span>
                    </a>
                    <div class="user-menu">
                        <button class="user-button">
                            <span>${sessionScope.user_name}</span>
                        </button>
                        <div class="dropdown">
                            <a href="${pageContext.request.contextPath}/profile">Profile</a>
                            <a href="${pageContext.request.contextPath}/bookings">My Bookings</a>
                            <a href="${pageContext.request.contextPath}/orders">My Orders</a>
                            <a href="${pageContext.request.contextPath}/auth/logout">Logout</a>
                        </div>
                    </div>
                </c:when>
                <c:otherwise>
                    <a href="${pageContext.request.contextPath}/auth/login" class="btn btn-outline">Login</a>
                    <a href="${pageContext.request.contextPath}/auth/register" class="btn btn-primary">Register</a>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</nav>

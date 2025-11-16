<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>GoPlay - Sports Facility & Coach Booking Platform</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/main.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/home.css">
</head>
<body>
    <%@ include file="../components/navbar.jsp" %>

    <!-- Hero Section -->
    <section class="hero">
        <div class="hero-content">
            <h1>Book Sports Facilities & Coaches</h1>
            <p>Find the perfect ground for your game or a professional coach to level up your skills</p>
            <div class="hero-search">
                <input type="text" placeholder="Search for sports, venues, or coaches...">
                <button class="btn btn-primary">Search</button>
            </div>
        </div>
    </section>

    <!-- Featured Coaches -->
    <section class="featured-section">
        <div class="container">
            <h2>Featured Coaches</h2>
            <div class="cards-grid">
                <c:forEach items="${featured_coaches}" var="coach">
                    <div class="card coach-card">
                        <div class="card-image">
                            <img src="${pageContext.request.contextPath}/assets/images/coaches/default.png" alt="${coach.specialization}">
                        </div>
                        <div class="card-content">
                            <h3>${coach.specialization} Coach</h3>
                            <p>${coach.bio}</p>
                            <div class="card-meta">
                                <span class="rating">⭐ ${coach.rating}</span>
                                <span class="price">$${coach.hourlyRate}/hr</span>
                            </div>
                            <a href="${pageContext.request.contextPath}/coaches/${coach.id}" class="btn btn-outline">
                                View Profile
                            </a>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </div>
    </section>

    <!-- Featured Grounds -->
    <section class="featured-section">
        <div class="container">
            <h2>Featured Grounds</h2>
            <div class="cards-grid">
                <c:forEach items="${featured_grounds}" var="ground">
                    <div class="card ground-card">
                        <div class="card-image">
                            <img src="${pageContext.request.contextPath}/assets/images/grounds/${ground.sportType}.jpg" alt="${ground.name}">
                        </div>
                        <div class="card-content">
                            <h3>${ground.name}</h3>
                            <p>${ground.city}, ${ground.state}</p>
                            <div class="card-meta">
                                <span class="sport-type">${ground.sportType}</span>
                                <span class="rating">⭐ ${ground.rating}</span>
                            </div>
                            <p class="price">$${ground.pricePerHour}/hour</p>
                            <a href="${pageContext.request.contextPath}/grounds/${ground.id}" class="btn btn-outline">
                                Book Now
                            </a>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </div>
    </section>

    <!-- Featured Products -->
    <section class="featured-section">
        <div class="container">
            <h2>Shop Sports Equipment</h2>
            <div class="cards-grid">
                <c:forEach items="${featured_products}" var="product">
                    <div class="card product-card">
                        <div class="card-image">
                            <img src="${pageContext.request.contextPath}/assets/images/products/default.jpg" alt="${product.name}">
                        </div>
                        <div class="card-content">
                            <h3>${product.name}</h3>
                            <p class="category">${product.category}</p>
                            <div class="card-meta">
                                <span class="rating">⭐ ${product.rating}</span>
                                <span class="stock">${product.stock} in stock</span>
                            </div>
                            <p class="price">$${product.price}</p>
                            <button class="btn btn-primary add-to-cart" data-product-id="${product.id}">
                                Add to Cart
                            </button>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </div>
    </section>

    <%@ include file="../components/footer.jsp" %>

    <script src="${pageContext.request.contextPath}/js/main.js"></script>
</body>
</html>

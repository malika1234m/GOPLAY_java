# GoPlay Sports Platform - Java MVC

A comprehensive sports facility and coach booking platform with e-commerce functionality, built using Java MVC architecture.

## Overview

GoPlay is a multi-purpose sports platform that allows users to:
- **Book Sports Facilities**: Reserve grounds for various sports
- **Hire Coaches**: Find and book professional coaches
- **Shop Equipment**: Purchase sports equipment and gear
- **Manage Bookings**: Track and manage reservations
- **Process Payments**: Secure payment processing for bookings and orders

## Technology Stack

- **Backend**: Java Servlet API (Java 11+)
- **Frontend**: JSP (JavaServer Pages), HTML5, CSS3, JavaScript
- **Database**: MySQL 8.0+
- **Build Tool**: Maven
- **Server**: Apache Tomcat 9.0+
- **ORM**: JDBC with custom BaseModel
- **Password Hashing**: BCrypt
- **JSON Processing**: Jackson

## Project Structure

```
GOPLAY_java/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/goplay/
│   │   │       ├── core/              # Core framework classes
│   │   │       │   ├── Database.java
│   │   │       │   ├── BaseModel.java
│   │   │       │   └── BaseController.java
│   │   │       ├── models/            # Data models
│   │   │       │   ├── User.java
│   │   │       │   ├── Coach.java
│   │   │       │   ├── Ground.java
│   │   │       │   ├── Product.java
│   │   │       │   ├── Booking.java
│   │   │       │   └── Payment.java
│   │   │       ├── controllers/       # Request handlers
│   │   │       │   ├── auth/
│   │   │       │   │   └── AuthController.java
│   │   │       │   ├── HomeController.java
│   │   │       │   └── ...
│   │   │       ├── config/            # Configuration classes
│   │   │       └── utils/             # Utility classes
│   │   ├── resources/
│   │   │   ├── application.properties
│   │   │   └── db/migration/          # SQL migration scripts
│   │   └── webapp/
│   │       ├── WEB-INF/
│   │       │   ├── web.xml
│   │       │   └── views/             # JSP templates
│   │       │       ├── auth/
│   │       │       ├── home/
│   │       │       ├── components/
│   │       │       └── ...
│   │       └── assets/                # Static resources
│   │           ├── css/
│   │           ├── js/
│   │           └── images/
│   └── test/
│       └── java/
└── pom.xml
```

## Features

### User Management
- User registration and authentication
- Multi-role system (User, Coach, Ground Owner, Shop Owner, Admin)
- Profile management
- Password encryption with BCrypt

### Booking System
- **Ground Booking**: Reserve sports facilities by date and time
- **Coach Booking**: Schedule sessions with professional coaches
- Time slot management
- Booking status tracking (pending, confirmed, cancelled, completed)
- Payment integration

### E-Commerce
- Product catalog with categories
- Shopping cart functionality
- Order management
- Inventory tracking
- Product reviews and ratings

### Payment Processing
- Multiple payment methods support
- Transaction tracking
- Payment status management
- Revenue analytics

### Admin Panel
- User management
- Content approval (coaches, grounds, shops)
- Platform analytics
- System configuration

## Prerequisites

- Java Development Kit (JDK) 11 or higher
- Apache Maven 3.6+
- MySQL 8.0+
- Apache Tomcat 9.0+
- Git (optional)

## Installation & Setup

### 1. Clone the Project

```bash
cd /path/to/GOPLAY_java
```

### 2. Database Setup

Create the MySQL database:

```sql
CREATE DATABASE goplay CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Run the migration scripts in order:

```bash
mysql -u root -p goplay < src/main/resources/db/migration/001_create_users_table.sql
mysql -u root -p goplay < src/main/resources/db/migration/002_create_coaches_table.sql
mysql -u root -p goplay < src/main/resources/db/migration/003_create_grounds_table.sql
mysql -u root -p goplay < src/main/resources/db/migration/004_create_shops_table.sql
mysql -u root -p goplay < src/main/resources/db/migration/005_create_products_table.sql
mysql -u root -p goplay < src/main/resources/db/migration/006_create_bookings_table.sql
mysql -u root -p goplay < src/main/resources/db/migration/007_create_payments_table.sql
mysql -u root -p goplay < src/main/resources/db/migration/008_create_orders_table.sql
mysql -u root -p goplay < src/main/resources/db/migration/009_create_cart_table.sql
mysql -u root -p goplay < src/main/resources/db/migration/010_create_reviews_table.sql
```

Or run all at once:

```bash
cat src/main/resources/db/migration/*.sql | mysql -u root -p goplay
```

### 3. Configure Database Connection

Edit `src/main/resources/application.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/goplay?useSSL=false&serverTimezone=UTC
db.username=your_username
db.password=your_password
```

### 4. Build the Project

```bash
mvn clean install
```

### 5. Deploy to Tomcat

#### Option 1: Using Maven Tomcat Plugin

Add to `pom.xml`:

```xml
<plugin>
    <groupId>org.apache.tomcat.maven</groupId>
    <artifactId>tomcat7-maven-plugin</artifactId>
    <version>2.2</version>
    <configuration>
        <port>8080</port>
        <path>/goplay</path>
    </configuration>
</plugin>
```

Run:

```bash
mvn tomcat7:run
```

#### Option 2: Manual Deployment

1. Build the WAR file: `mvn clean package`
2. Copy `target/goplay.war` to Tomcat's `webapps/` directory
3. Start Tomcat
4. Access at: `http://localhost:8080/goplay`

### 6. Create Admin User

Run this SQL to create an admin account:

```sql
INSERT INTO users (username, email, password, full_name, role, created_at, updated_at)
VALUES (
    'admin',
    'admin@goplay.com',
    '$2a$10$YourHashedPasswordHere',  -- Use BCrypt to hash 'admin123'
    'System Administrator',
    'admin',
    NOW(),
    NOW()
);
```

## API Endpoints

### Authentication
- `GET /auth/login` - Show login page
- `POST /auth/login` - Process login
- `GET /auth/register` - Show registration page
- `POST /auth/register` - Process registration
- `GET /auth/logout` - Logout user

### Home & General
- `GET /` - Home page
- `GET /about` - About page
- `GET /contact` - Contact page

### Coaches
- `GET /coaches` - List all coaches
- `GET /coaches/{id}` - Coach details
- `POST /coaches/book` - Book a coach session

### Grounds
- `GET /grounds` - List all grounds
- `GET /grounds/{id}` - Ground details
- `POST /grounds/book` - Book a ground

### Shop
- `GET /shop` - Product catalog
- `GET /shop/products/{id}` - Product details
- `POST /cart/add` - Add to cart
- `GET /cart` - View cart
- `POST /checkout` - Process order

### User Dashboard
- `GET /profile` - User profile
- `GET /bookings` - User bookings
- `GET /orders` - User orders

## Database Schema

### Key Tables

**users**
- id, username, email, password, full_name, phone, role, profile_image

**coaches**
- id, user_id, specialization, bio, experience, rating, hourly_rate, status

**grounds**
- id, owner_id, name, sport_type, address, city, price_per_hour, rating, status

**products**
- id, shop_id, name, description, price, stock, category, rating

**bookings**
- id, user_id, ground_id, coach_id, booking_date, time_slot, total_amount, status

**payments**
- id, user_id, booking_id, order_id, amount, payment_method, status

## Development

### Running Tests

```bash
mvn test
```

### Code Style

- Follow Java naming conventions
- Use meaningful variable and method names
- Add JavaDoc comments for public methods
- Keep methods focused and single-purpose

### Adding New Features

1. Create model in `src/main/java/com/goplay/models/`
2. Create controller in `src/main/java/com/goplay/controllers/`
3. Create views in `src/main/webapp/WEB-INF/views/`
4. Add routes in controller's `@WebServlet` annotation
5. Update database schema if needed

## Security Considerations

- All passwords are hashed using BCrypt
- SQL injection prevention using PreparedStatements
- Session management for authentication
- CSRF protection (to be implemented)
- Input validation on both client and server side

## Performance Optimization

- Database connection pooling (consider HikariCP)
- Query optimization with proper indexing
- Caching frequently accessed data
- Static resource compression
- CDN for assets (production)

## Troubleshooting

### Database Connection Issues
- Verify MySQL is running
- Check credentials in `application.properties`
- Ensure database exists and migrations are run

### Build Failures
- Check Java version: `java -version`
- Clean and rebuild: `mvn clean install`
- Update dependencies: `mvn clean install -U`

### Deployment Issues
- Verify Tomcat is running
- Check Tomcat logs in `logs/catalina.out`
- Ensure WAR is in `webapps/` directory

## Migration from PHP Version

This Java version mirrors the PHP GoPlay implementation with:
- Same database schema
- Equivalent features and functionality
- Similar MVC architecture
- Improved type safety with Java
- Better IDE support and tooling

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Write/update tests
5. Submit a pull request

## License

This project is for educational purposes.

## Support

For issues and questions:
- Check documentation
- Review code comments
- Contact: support@goplay.com

## Roadmap

- [ ] Implement remaining controllers
- [ ] Add Spring Framework support
- [ ] Implement REST API
- [ ] Add payment gateway integration
- [ ] Mobile app API
- [ ] Real-time notifications
- [ ] Advanced analytics dashboard
- [ ] Multi-language support

---

**Built with Java MVC Architecture**

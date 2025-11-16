# GoPlay Java MVC - Quick Start Guide

Get up and running with GoPlay in 5 minutes!

## Prerequisites

- Java 11+ installed
- Maven installed
- MySQL installed and running

## Quick Setup

### 1. Create Database (1 minute)

```bash
mysql -u root -p
```

```sql
CREATE DATABASE goplay CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
exit;
```

### 2. Run Migrations (1 minute)

```bash
cd /path/to/GOPLAY_java
cat src/main/resources/db/migration/*.sql | mysql -u root -p goplay
```

### 3. Configure Database (30 seconds)

Edit `src/main/resources/application.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/goplay?useSSL=false&serverTimezone=UTC
db.username=root
db.password=your_password
```

### 4. Build Project (1 minute)

```bash
mvn clean install
```

### 5. Run Application (30 seconds)

```bash
mvn tomcat7:run
```

### 6. Access Application

Open browser: `http://localhost:8080/goplay`

## Quick Test

### Create Test User

```sql
mysql -u root -p goplay

INSERT INTO users (username, email, password, full_name, role, created_at, updated_at)
VALUES (
    'demo',
    'demo@goplay.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMye7FRNXu8VITaWnH6d9KzLpF3qJzOMh5q',
    'Demo User',
    'user',
    NOW(),
    NOW()
);
```

### Login

- URL: `http://localhost:8080/goplay/auth/login`
- Email: `demo@goplay.com`
- Password: `password123`

## Project Structure

```
GOPLAY_java/
├── src/main/java/com/goplay/
│   ├── core/           # Framework (Database, BaseModel, BaseController)
│   ├── models/         # Data models (User, Coach, Ground, etc.)
│   ├── controllers/    # Request handlers
│   └── config/         # Configuration
├── src/main/resources/
│   ├── application.properties
│   └── db/migration/   # SQL scripts
└── src/main/webapp/WEB-INF/views/
    ├── auth/           # Login, Register
    ├── home/           # Home page
    └── components/     # Navbar, Footer
```

## Common Commands

### Development

```bash
# Run application
mvn tomcat7:run

# Build WAR
mvn clean package

# Run tests
mvn test

# Clean build
mvn clean install
```

### Database

```bash
# Access MySQL
mysql -u root -p goplay

# View tables
SHOW TABLES;

# View users
SELECT * FROM users;
```

## Troubleshooting

### Port 8080 in use?

Change port in `pom.xml`:

```xml
<configuration>
    <port>8081</port>
    <path>/goplay</path>
</configuration>
```

### Can't connect to database?

1. Check MySQL is running: `sudo service mysql status`
2. Verify credentials in `application.properties`
3. Test: `mysql -u root -p`

### Build fails?

```bash
mvn clean install -U
```

## Next Steps

1. Read [README.md](README.md) for full documentation
2. Check [SETUP_GUIDE.md](SETUP_GUIDE.md) for detailed setup
3. Review [PROJECT_SUMMARY.md](PROJECT_SUMMARY.md) for architecture

## Key URLs

- Home: `http://localhost:8080/goplay/`
- Login: `http://localhost:8080/goplay/auth/login`
- Register: `http://localhost:8080/goplay/auth/register`

## Default Credentials

After running the test user SQL:

- Email: `demo@goplay.com`
- Password: `password123`

---

**That's it! You're ready to develop!** 🚀

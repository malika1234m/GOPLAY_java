# GoPlay Java MVC - Complete Setup Guide

This guide will walk you through setting up the GoPlay Sports Platform Java application from scratch.

## Table of Contents
1. [Prerequisites Installation](#prerequisites-installation)
2. [Database Setup](#database-setup)
3. [Project Configuration](#project-configuration)
4. [Building the Application](#building-the-application)
5. [Deployment Options](#deployment-options)
6. [Verification](#verification)
7. [Common Issues](#common-issues)

---

## Prerequisites Installation

### 1. Install Java Development Kit (JDK)

**Windows:**
1. Download JDK 11 or higher from [Oracle](https://www.oracle.com/java/technologies/downloads/) or [OpenJDK](https://adoptium.net/)
2. Run the installer
3. Set JAVA_HOME environment variable:
   ```cmd
   setx JAVA_HOME "C:\Program Files\Java\jdk-11"
   setx PATH "%PATH%;%JAVA_HOME%\bin"
   ```
4. Verify: `java -version`

**macOS:**
```bash
brew install openjdk@11
echo 'export PATH="/usr/local/opt/openjdk@11/bin:$PATH"' >> ~/.zshrc
source ~/.zshrc
java -version
```

**Linux (Ubuntu/Debian):**
```bash
sudo apt update
sudo apt install openjdk-11-jdk
java -version
```

### 2. Install Apache Maven

**Windows:**
1. Download from [Maven Downloads](https://maven.apache.org/download.cgi)
2. Extract to `C:\Program Files\Apache\maven`
3. Add to PATH:
   ```cmd
   setx PATH "%PATH%;C:\Program Files\Apache\maven\bin"
   ```
4. Verify: `mvn -version`

**macOS:**
```bash
brew install maven
mvn -version
```

**Linux:**
```bash
sudo apt install maven
mvn -version
```

### 3. Install MySQL Server

**Windows:**
1. Download [MySQL Installer](https://dev.mysql.com/downloads/installer/)
2. Run installer and select "Server only" or "Developer Default"
3. Set root password during installation
4. Start MySQL service

**macOS:**
```bash
brew install mysql
brew services start mysql
mysql_secure_installation
```

**Linux:**
```bash
sudo apt install mysql-server
sudo systemctl start mysql
sudo mysql_secure_installation
```

### 4. Install Apache Tomcat

**All Platforms:**
1. Download [Tomcat 9](https://tomcat.apache.org/download-90.cgi)
2. Extract to desired location:
   - Windows: `C:\Program Files\Apache\Tomcat`
   - macOS/Linux: `/usr/local/tomcat`
3. Set environment variable:
   ```bash
   export CATALINA_HOME=/usr/local/tomcat
   ```

---

## Database Setup

### 1. Create Database

```bash
# Login to MySQL
mysql -u root -p

# Create database
CREATE DATABASE goplay CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# Create a dedicated user (recommended)
CREATE USER 'goplay_user'@'localhost' IDENTIFIED BY 'secure_password';
GRANT ALL PRIVILEGES ON goplay.* TO 'goplay_user'@'localhost';
FLUSH PRIVILEGES;

# Exit MySQL
exit;
```

### 2. Run Migration Scripts

Navigate to the project directory:

```bash
cd /path/to/GOPLAY_java

# Run all migrations
for file in src/main/resources/db/migration/*.sql; do
    echo "Running $file..."
    mysql -u goplay_user -p goplay < "$file"
done
```

Or manually:

```bash
mysql -u goplay_user -p goplay < src/main/resources/db/migration/001_create_users_table.sql
mysql -u goplay_user -p goplay < src/main/resources/db/migration/002_create_coaches_table.sql
# ... continue for all migration files
```

### 3. Verify Database Setup

```bash
mysql -u goplay_user -p goplay

# List tables
SHOW TABLES;

# Check a table structure
DESCRIBE users;

# Exit
exit;
```

Expected tables:
- users
- coaches
- grounds
- shops
- products
- bookings
- payments
- orders
- order_items
- cart
- reviews

---

## Project Configuration

### 1. Update Database Configuration

Edit `src/main/resources/application.properties`:

```properties
# Database Configuration
db.url=jdbc:mysql://localhost:3306/goplay?useSSL=false&serverTimezone=UTC
db.username=goplay_user
db.password=your_secure_password

# Application Configuration
app.environment=development
```

### 2. Configure Tomcat (Optional)

If using Maven Tomcat plugin, add to `pom.xml` (already included):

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

---

## Building the Application

### 1. Clean and Install Dependencies

```bash
cd /path/to/GOPLAY_java

# Clean previous builds
mvn clean

# Install dependencies and build
mvn install

# Skip tests if needed
mvn install -DskipTests
```

### 2. Build WAR File

```bash
mvn clean package
```

The WAR file will be created at: `target/goplay.war`

---

## Deployment Options

### Option 1: Maven Tomcat Plugin (Development)

Best for development and testing:

```bash
mvn tomcat7:run
```

Access at: `http://localhost:8080/goplay`

Press `Ctrl+C` to stop.

### Option 2: Standalone Tomcat (Production-like)

1. **Copy WAR to Tomcat:**
   ```bash
   cp target/goplay.war $CATALINA_HOME/webapps/
   ```

2. **Start Tomcat:**

   **Windows:**
   ```cmd
   %CATALINA_HOME%\bin\startup.bat
   ```

   **macOS/Linux:**
   ```bash
   $CATALINA_HOME/bin/startup.sh
   ```

3. **Access Application:**
   - Wait 10-30 seconds for deployment
   - Visit: `http://localhost:8080/goplay`

4. **Stop Tomcat:**
   ```bash
   $CATALINA_HOME/bin/shutdown.sh
   ```

### Option 3: IDE Integration

**IntelliJ IDEA:**
1. Open project
2. Run → Edit Configurations
3. Add → Tomcat Server → Local
4. Configure Tomcat home directory
5. Add artifact: goplay:war exploded
6. Run

**Eclipse:**
1. Window → Preferences → Server → Runtime Environments
2. Add Tomcat
3. Right-click project → Run As → Run on Server

---

## Verification

### 1. Check Application Health

Visit these URLs:

- Home: `http://localhost:8080/goplay/`
- Login: `http://localhost:8080/goplay/auth/login`
- Register: `http://localhost:8080/goplay/auth/register`

### 2. Test Database Connection

Check Tomcat logs for database connection:

```bash
# View logs
tail -f $CATALINA_HOME/logs/catalina.out

# Should see:
# INFO: Database connection successful
```

### 3. Create Test User

```bash
mysql -u goplay_user -p goplay

INSERT INTO users (username, email, password, full_name, role, created_at, updated_at)
VALUES (
    'testuser',
    'test@goplay.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMye7FRNXu8VITaWnH6d9KzLpF3qJzOMh5q',  -- password: 'password123'
    'Test User',
    'user',
    NOW(),
    NOW()
);
```

Login with:
- Email: `test@goplay.com`
- Password: `password123`

### 4. Create Admin User

```sql
INSERT INTO users (username, email, password, full_name, role, created_at, updated_at)
VALUES (
    'admin',
    'admin@goplay.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMye7FRNXu8VITaWnH6d9KzLpF3qJzOMh5q',  -- password: 'admin123'
    'System Administrator',
    'admin',
    NOW(),
    NOW()
);
```

---

## Common Issues

### Issue 1: Database Connection Failed

**Error:** `Communications link failure`

**Solutions:**
1. Check MySQL is running:
   ```bash
   # macOS/Linux
   sudo systemctl status mysql

   # Or
   sudo service mysql status
   ```

2. Verify credentials in `application.properties`

3. Test connection:
   ```bash
   mysql -u goplay_user -p goplay
   ```

### Issue 2: Port Already in Use

**Error:** `Port 8080 already in use`

**Solutions:**
1. Change port in `pom.xml` (Tomcat plugin)
2. Or kill process using port:
   ```bash
   # Find process
   lsof -i :8080

   # Kill process
   kill -9 <PID>
   ```

### Issue 3: Maven Build Fails

**Error:** `Failed to execute goal`

**Solutions:**
1. Update Maven:
   ```bash
   mvn -version
   # Should be 3.6+
   ```

2. Clear Maven cache:
   ```bash
   rm -rf ~/.m2/repository
   mvn clean install
   ```

3. Check Java version:
   ```bash
   java -version
   # Should be 11+
   ```

### Issue 4: 404 Not Found

**Error:** Page shows 404

**Solutions:**
1. Check WAR deployed:
   ```bash
   ls $CATALINA_HOME/webapps/
   # Should see goplay.war and goplay/ directory
   ```

2. Check context path in URL:
   ```
   Correct: http://localhost:8080/goplay/
   Wrong:   http://localhost:8080/
   ```

3. Check Tomcat logs:
   ```bash
   tail -f $CATALINA_HOME/logs/catalina.out
   ```

### Issue 5: ClassNotFoundException

**Error:** `java.lang.ClassNotFoundException: com.mysql.cj.jdbc.Driver`

**Solutions:**
1. Verify MySQL connector in `pom.xml`
2. Rebuild project:
   ```bash
   mvn clean install
   ```

### Issue 6: JSP Not Rendering

**Error:** JSP shows as plain text or download

**Solutions:**
1. Check JSP files are in `WEB-INF/views/`
2. Verify servlet mappings in `web.xml`
3. Restart Tomcat

---

## Development Workflow

### Daily Development

```bash
# 1. Start MySQL
sudo service mysql start

# 2. Navigate to project
cd /path/to/GOPLAY_java

# 3. Run with Maven Tomcat plugin
mvn tomcat7:run

# 4. Make changes to code

# 5. Restart (Ctrl+C then run again)
mvn tomcat7:run
```

### Production Deployment

```bash
# 1. Build WAR
mvn clean package

# 2. Stop Tomcat
$CATALINA_HOME/bin/shutdown.sh

# 3. Backup old deployment
mv $CATALINA_HOME/webapps/goplay.war $CATALINA_HOME/webapps/goplay.war.backup

# 4. Deploy new WAR
cp target/goplay.war $CATALINA_HOME/webapps/

# 5. Start Tomcat
$CATALINA_HOME/bin/startup.sh

# 6. Monitor logs
tail -f $CATALINA_HOME/logs/catalina.out
```

---

## Next Steps

After successful setup:

1. **Review Code**: Examine the MVC structure
2. **Test Features**: Try all user flows
3. **Customize**: Modify based on requirements
4. **Add Features**: Extend functionality
5. **Secure**: Implement additional security measures
6. **Optimize**: Performance tuning

---

## Getting Help

- Check README.md for feature documentation
- Review Java source code comments
- Check Tomcat logs for errors
- Verify database schema

**Happy Coding!**

# CampusMart - Complete Setup Guide

## Table of Contents
1. [Project Overview](#project-overview)
2. [Prerequisites](#prerequisites)
3. [Database Setup](#database-setup)
4. [Backend Setup](#backend-setup)
5. [Frontend Setup](#frontend-setup)
6. [VS Code Extensions](#vs-code-extensions)
7. [Running the Application](#running-the-application)
8. [Project Structure](#project-structure)
9. [API Endpoints](#api-endpoints)
10. [Troubleshooting](#troubleshooting)

---

## Project Overview

CampusMart is a campus marketplace application that allows users to buy and sell items within a campus community. It features:
- User authentication and role-based access control (USER, SELLER, ADMIN)
- Listing management with categories
- Transaction tracking
- Review and rating system
- Messaging between buyers and sellers
- Notification system
- Admin dashboard

**Tech Stack:**
- **Backend:** Spring Boot 3.2.4, Spring Security, JPA/Hibernate
- **Frontend:** HTML, CSS, JavaScript
- **Database:** MySQL
- **Build Tool:** Maven

---

## Prerequisites

### Required Software
Ensure you have the following installed on your machine:

1. **Java Development Kit (JDK) 17+**
   - Download: https://www.oracle.com/java/technologies/downloads/
   - Verify: `java -version`

2. **Maven 3.9+**
   - Download: https://maven.apache.org/download.cgi
   - Verify: `mvn -version`

3. **MySQL Server 8.0+**
   - Download: https://dev.mysql.com/downloads/mysql/
   - Create a root user or admin user with password

4. **Node.js 16+ (Optional - for frontend tools)**
   - Download: https://nodejs.org/
   - Verify: `node -v` and `npm -v`

5. **Git** (for version control)
   - Download: https://git-scm.com/

### Recommended IDE
- **VS Code** with the following extensions (see [VS Code Extensions](#vs-code-extensions))
- Or **IntelliJ IDEA Community Edition**

---

## Database Setup

### Step 1: Create MySQL Database

```sql
-- Login to MySQL
mysql -u root -p

-- Create database
CREATE DATABASE campus_mart;

-- Use the database
USE campus_mart;
```

### Step 2: Configure Database Connection

Edit `backend/campus-mart/src/main/resources/application.properties`:

```properties
# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/campus_mart
spring.datasource.username=YOUR_DATABASE_USERNAME
spring.datasource.password=YOUR_DATABASE_PASSWORD
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA/Hibernate Configuration
spring.jpa.database-platform=org.hibernate.dialect.MySQL8Dialect
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.format_sql=true
```

**Replace these with YOUR database credentials:**
- `YOUR_DATABASE_USERNAME` - Your MySQL username (default: `root`)
- `YOUR_DATABASE_PASSWORD` - Your MySQL password

### Step 3: Database Tables

The application uses JPA with Hibernate to auto-create tables. Required entities:
add this to the database to get this field
-- ==========================================
-- CAMPUS MART DATABASE SCHEMA
-- ==========================================
-- This script creates all tables for the Campus Mart application
-- Run this entire script in MySQL Workbench
-- ==========================================

-- Step 1: Drop existing database if it exists (use with caution!)
-- WARNING: This will DELETE all existing data!
-- Comment this line out if you want to keep existing data
DROP DATABASE IF EXISTS campus_mart;

-- Step 2: Create fresh database
CREATE DATABASE campus_mart;

-- Step 3: Use the database
USE campus_mart;

-- ==========================================
-- TABLE: users
-- Stores all user accounts (students, faculty, admin)
-- ==========================================
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(20),
    password_hash VARCHAR(255) NOT NULL,
    profile_pic VARCHAR(255) DEFAULT 'default-avatar.png',
    role VARCHAR(20) DEFAULT 'USER',
    rating DECIMAL(3,2) DEFAULT 0.00,
    total_sales INT DEFAULT 0,
    email_verified BOOLEAN DEFAULT FALSE,
    phone_verified BOOLEAN DEFAULT FALSE,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP NULL,
    INDEX idx_email (email),
    INDEX idx_role (role)
);

-- ==========================================
-- TABLE: listings
-- Stores all items for sale/rent
-- ==========================================
CREATE TABLE listings (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    category VARCHAR(50) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    negotiable BOOLEAN DEFAULT TRUE,
    condition_status VARCHAR(20) DEFAULT 'Good',
    images_json TEXT,
    location VARCHAR(200),
    latitude DECIMAL(10,8),
    longitude DECIMAL(11,8),
    status VARCHAR(20) DEFAULT 'active',
    views INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_category (category),
    INDEX idx_status (status),
    INDEX idx_price (price),
    INDEX idx_created_at (created_at),
    FULLTEXT INDEX idx_search (title, description)
);

-- ==========================================
-- TABLE: messages
-- Stores chat messages between users
-- ==========================================
CREATE TABLE messages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    sender_id BIGINT NOT NULL,
    receiver_id BIGINT NOT NULL,
    listing_id BIGINT,
    message TEXT NOT NULL,
    is_read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (sender_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (receiver_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (listing_id) REFERENCES listings(id) ON DELETE SET NULL,
    INDEX idx_sender_receiver (sender_id, receiver_id),
    INDEX idx_listing_id (listing_id),
    INDEX idx_created_at (created_at)
);

-- ==========================================
-- TABLE: transactions
-- Stores completed sales/rentals
-- ==========================================
CREATE TABLE transactions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    listing_id BIGINT NOT NULL,
    buyer_id BIGINT NOT NULL,
    seller_id BIGINT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    transaction_type VARCHAR(20) DEFAULT 'sale',
    status VARCHAR(20) DEFAULT 'pending',
    meeting_location VARCHAR(255),
    meeting_time TIMESTAMP NULL,
    completed_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (listing_id) REFERENCES listings(id) ON DELETE CASCADE,
    FOREIGN KEY (buyer_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (seller_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_buyer_id (buyer_id),
    INDEX idx_seller_id (seller_id),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at)
);

-- ==========================================
-- TABLE: reviews
-- Stores ratings and reviews after transactions
-- ==========================================
CREATE TABLE reviews (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    transaction_id BIGINT NOT NULL,
    reviewer_id BIGINT NOT NULL,
    reviewee_id BIGINT NOT NULL,
    rating INT NOT NULL CHECK (rating >= 1 AND rating <= 5),
    comment TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (transaction_id) REFERENCES transactions(id) ON DELETE CASCADE,
    FOREIGN KEY (reviewer_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (reviewee_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_reviewee_id (reviewee_id),
    INDEX idx_rating (rating),
    UNIQUE KEY unique_review (transaction_id, reviewer_id)
);

-- ==========================================
-- TABLE: wishlist
-- Stores items users have saved
-- ==========================================
CREATE TABLE wishlist (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    listing_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (listing_id) REFERENCES listings(id) ON DELETE CASCADE,
    UNIQUE KEY unique_wishlist (user_id, listing_id),
    INDEX idx_user_id (user_id)
);

-- ==========================================
-- TABLE: notifications
-- Stores user notifications
-- ==========================================
CREATE TABLE notifications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    type VARCHAR(50) NOT NULL,
    title VARCHAR(100) NOT NULL,
    content TEXT NOT NULL,
    related_id BIGINT,
    is_read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_is_read (is_read),
    INDEX idx_created_at (created_at)
);

-- ==========================================
-- TABLE: categories
-- Predefined categories for listings
-- ==========================================
CREATE TABLE categories (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL UNIQUE,
    icon VARCHAR(50),
    display_order INT DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE
);

-- ==========================================
-- INSERT SAMPLE DATA
-- ==========================================

-- Insert categories
INSERT INTO categories (name, icon, display_order) VALUES
('Textbooks', 'fa-book', 1),
('Electronics', 'fa-laptop', 2),
('Furniture', 'fa-couch', 3),
('Clothing', 'fa-tshirt', 4),
('Services', 'fa-hand-sparkles', 5),
('Freebies', 'fa-gift', 6),
('Sports', 'fa-futbol', 7),
('Other', 'fa-ellipsis-h', 8);

-- Insert sample users (password: password123 - will be hashed in Java)
INSERT INTO users (name, email, phone, password_hash, role, rating, total_sales, email_verified) VALUES
('John Student', 'john@university.edu', '123-456-7890', 'temporary_hash', 'USER', 4.5, 5, TRUE),
('Jane Seller', 'jane@university.edu', '123-456-7891', 'temporary_hash', 'USER', 4.8, 12, TRUE),
('Admin User', 'admin@campusmart.com', '123-456-7892', 'temporary_hash', 'ADMIN', 5.0, 0, TRUE),
('Mike Buyer', 'mike@university.edu', '123-456-7893', 'temporary_hash', 'USER', 4.2, 3, TRUE),
('Sarah Student', 'sarah@university.edu', '123-456-7894', 'temporary_hash', 'USER', 4.9, 8, TRUE);

-- Insert sample listings
INSERT INTO listings (user_id, title, description, category, price, negotiable, condition_status, images_json, location, status, views) VALUES
(1, 'Calculus Textbook - 8th Edition', 'Like new condition, no highlighting', 'Textbooks', 45.00, TRUE, 'Like New', '["textbook1.jpg"]', 'Library', 'active', 25),
(1, 'Dorm Desk Lamp', 'LED desk lamp, adjustable brightness', 'Furniture', 15.00, TRUE, 'Good', '["lamp.jpg"]', 'Dorm A', 'active', 12),
(2, 'MacBook Pro 2022', 'Great condition, battery cycle 50', 'Electronics', 850.00, TRUE, 'Excellent', '["macbook1.jpg", "macbook2.jpg"]', 'Student Center', 'active', 103),
(2, 'Graphic Design Services', 'Logo design, posters, flyers', 'Services', 25.00, FALSE, 'N/A', '[]', 'Online', 'active', 18),
(3, 'Free Moving Boxes', 'Large moving boxes, pickup only', 'Freebies', 0.00, FALSE, 'Good', '["boxes.jpg"]', 'Dorm B', 'active', 45),
(4, 'Nike Running Shoes', 'Size 10, barely used', 'Clothing', 40.00, TRUE, 'Good', '["shoes.jpg"]', 'Gym', 'active', 8),
(5, 'Basketball', 'Official size, barely used', 'Sports', 12.00, TRUE, 'Good', '["ball.jpg"]', 'Court', 'active', 5),
(1, 'Study Table', 'Foldable study table', 'Furniture', 25.00, TRUE, 'Good', '["table.jpg"]', 'Dorm A', 'active', 22),
(2, 'Python Programming Book', 'For beginners', 'Textbooks', 30.00, TRUE, 'Like New', '["python.jpg"]', 'Library', 'active', 31),
(3, 'Tutoring - Math', 'Calculus and Algebra', 'Services', 20.00, TRUE, 'N/A', '[]', 'Online', 'active', 15);

-- Insert sample messages
INSERT INTO messages (sender_id, receiver_id, listing_id, message, is_read) VALUES
(4, 1, 1, 'Is the calculus textbook still available?', FALSE),
(1, 4, 1, 'Yes, still available! When would you like to meet?', TRUE),
(4, 1, 1, 'Tomorrow at the library at 2pm?', FALSE),
(5, 2, 3, 'Is the MacBook price negotiable?', FALSE),
(2, 5, 3, 'I can do $800 if you pick up today', TRUE);

-- Insert sample wishlist
INSERT INTO wishlist (user_id, listing_id) VALUES
(4, 2),
(4, 3),
(5, 1),
(1, 4);

-- Insert sample notifications
INSERT INTO notifications (user_id, type, title, content, related_id, is_read) VALUES
(1, 'MESSAGE', 'New Message', 'You have a new message about your Calculus Textbook', 1, FALSE),
(2, 'MESSAGE', 'New Message', 'Someone is interested in your MacBook', 3, FALSE),
(1, 'WISHLIST', 'Added to Wishlist', 'Someone added your desk lamp to their wishlist', 2, TRUE),
(4, 'TRANSACTION', 'Purchase Complete', 'Your purchase of the study table is complete', 8, FALSE);

-- ==========================================
-- VERIFY DATABASE CREATION
-- ==========================================

-- Show all tables created
SHOW TABLES;

-- Show counts
SELECT 'users' AS table_name, COUNT(*) AS row_count FROM users
UNION ALL
SELECT 'listings', COUNT(*) FROM listings
UNION ALL
SELECT 'messages', COUNT(*) FROM messages
UNION ALL
SELECT 'transactions', COUNT(*) FROM transactions
UNION ALL
SELECT 'reviews', COUNT(*) FROM reviews
UNION ALL
SELECT 'wishlist', COUNT(*) FROM wishlist
UNION ALL
SELECT 'notifications', COUNT(*) FROM notifications
UNION ALL
SELECT 'categories', COUNT(*) FROM categories;

-- ==========================================
-- END OF DATABASE SETUP
-- ==========================================

#### User Table
```
- id (Long) - Primary Key
- name (String)
- email (String) - Unique
- phone (String)
- password_hash (String)
- profile_pic (String)
- role (String) - USER, SELLER, ADMIN
- rating (Double)
- total_sales (Long)
- email_verified (Boolean)
- phone_verified (Boolean)
- is_active (Boolean)
- created_at (LocalDateTime)
- last_login (LocalDateTime)
```

#### Listing Table
```
- id (Long) - Primary Key
- user_id (Long) - Foreign Key to User
- category (String)
- title (String)
- description (String)
- price (Double)
- condition_status (String) - NEW, LIKE_NEW, GOOD, FAIR
- location (String)
- status (String) - ACTIVE, SOLD, INACTIVE
- views (Long)
- created_at (LocalDateTime)
- updated_at (LocalDateTime)
```

#### Transaction Table
```
- id (Long) - Primary Key
- buyer_id (Long) - Foreign Key to User
- seller_id (Long) - Foreign Key to User
- listing_id (Long) - Foreign Key to Listing
- amount (Double)
- status (String) - PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED
- payment_method (String)
- created_at (LocalDateTime)
- updated_at (LocalDateTime)
```

#### Message Table
```
- id (Long) - Primary Key
- sender_id (Long) - Foreign Key to User
- receiver_id (Long) - Foreign Key to User
- content (String)
- is_read (Boolean)
- created_at (LocalDateTime)
```

#### Notification Table
```
- id (Long) - Primary Key
- user_id (Long) - Foreign Key to User
- title (String)
- message (String)
- type (String)
- is_read (Boolean)
- created_at (LocalDateTime)
```

#### Review Table
```
- id (Long) - Primary Key
- reviewer_id (Long) - Foreign Key to User
- listing_id (Long) - Foreign Key to Listing
- reviewed_user_id (Long) - Foreign Key to User
- rating (Integer) - 1-5
- comment (String)
- created_at (LocalDateTime)
```

#### Category Table
```
- id (Long) - Primary Key
- name (String) - Unique
- description (String)
- display_order (Integer)
- is_active (Boolean)
```

---

## Backend Setup

### Step 1: Navigate to Backend Directory

```bash
cd backend/campus-mart
```

### Step 2: Build the Project

```bash
# Clean and build
mvn clean install

# Or just build without tests
mvn clean package -DskipTests
```

### Step 3: Install Dependencies

Maven will automatically download all dependencies from pom.xml. Key dependencies include:
- `spring-boot-starter-web` - REST API
- `spring-boot-starter-data-jpa` - Database ORM
- `spring-boot-starter-security` - Authentication & Authorization
- `spring-boot-starter-validation` - Input validation
- `mysql-connector-j` - MySQL JDBC driver

### Step 4: Troubleshooting Build Issues

**If you encounter Maven errors:**
```bash
# Update Maven cache
mvn dependency:purge-local-repository

# Clean install again
mvn clean install
```

**If Spring Security imports fail:**
- Ensure `spring-boot-starter-security` is in pom.xml
- Run: `mvn dependency:resolve`

---

## Frontend Setup

### Option 1: Simple HTML/CSS/JavaScript (Recommended for this project)

The frontend is in `frontend/` directory with:
- `index.html` - Main entry point
- `assets/` - JavaScript and CSS files
- No build step required - just open `index.html` in browser

### Option 2: Using Live Server (for development)

**Install VS Code Extension:**
- Extension: "Live Server" by Ritwick Dey

**Usage:**
- Right-click `index.html` → "Open with Live Server"
- Auto-reloads on file changes

---

## VS Code Extensions

### Required Extensions

1. **Extension Pack for Java**
   - ID: `vscjava.vscode-java-extension-pack`
   - Includes: Language Support, Debugger, Test Runner

2. **Spring Boot Extension Pack**
   - ID: `vmware.vscode-boot-dev-pack`
   - Includes: Spring Boot Tools, Spring Cloud CLI

3. **Maven for Java**
   - ID: `vscjava.vscode-maven`
   - Maven project management

4. **Lombok Annotations Support for VS Code**
   - ID: `gabrielbb.vscode-lombok`
   - If using Lombok annotations

### Recommended Extensions

5. **REST Client**
   - ID: `humao.rest-client`
   - Test API endpoints directly from VS Code

6. **Thunder Client** or **Postman**
   - For API testing

7. **MySQL Shell for VS Code**
   - ID: `lenjoyn.vscode-mysqlshell`
   - Database management

8. **Live Server**
   - ID: `ritwickdey.liveserver`
   - Frontend development

9. **Prettier - Code formatter**
   - ID: `esbenp.prettier-vscode`

10. **GitLens**
    - ID: `eamodio.gitlens`
    - Git integration

---

## Running the Application

### Backend

**Terminal 1 - Start Spring Boot Server:**

```bash
cd backend/campus-mart
./mvnw spring-boot:run
```

Or on Windows:
```bash
cd backend\campus-mart
mvnw spring-boot:run
```

**Expected Output:**
```
Started CampusMartApplication in X.XXX seconds (JVM running for Y.YYY)
```

**Default Server URL:** `http://localhost:8080`

### Frontend

**Terminal 2 - Serve Frontend:**

```bash
# Option 1: Using Live Server (VS Code)
# Right-click on frontend/index.html → "Open with Live Server"

# Option 2: Using Python
cd frontend
python -m http.server 5500

# Option 3: Using Node.js
cd frontend
npx http-server
```

**Access Frontend:** `http://localhost:5500` (or assigned port)

### Full Setup Command Flow

```bash
# Terminal 1: Backend
cd campus/backend/campus-mart
./mvnw spring-boot:run

# Terminal 2: Frontend
cd campus/frontend
# Use Live Server or: python -m http.server 5500
```

---

## Project Structure

```
campus/
├── backend/
│   └── campus-mart/                    # Spring Boot Application
│       ├── src/
│       │   ├── main/
│       │   │   ├── java/
│       │   │   │   └── com/campusmart/campus_mart/
│       │   │   │       ├── controller/         # REST Controllers
│       │   │   │       ├── service/            # Business Logic
│       │   │   │       ├── repository/         # Data Access
│       │   │   │       ├── model/              # JPA Entities
│       │   │   │       ├── dto/                # Data Transfer Objects
│       │   │   │       ├── exception/          # Exception Handlers
│       │   │   │       └── utils/              # Utility Classes
│       │   │   └── resources/
│       │   │       └── application.properties  # Configuration
│       │   └── test/                   # Unit Tests
│       ├── pom.xml                     # Maven Configuration
│       ├── mvnw                        # Maven Wrapper (Linux/Mac)
│       └── mvnw.cmd                    # Maven Wrapper (Windows)
├── frontend/
│   ├── index.html                      # Main Entry Point
│   └── assets/                         # CSS, JS, Images
├── database/                           # Database Backups (optional)
├── SETUP.md                            # This File
└── README.md                           # Project Documentation
```

---

## API Endpoints

### Authentication Endpoints
```
POST   /auth/register          - Register new user
POST   /auth/login             - User login
POST   /auth/logout            - User logout
```

### User Endpoints
```
GET    /users/{id}             - Get user profile
PUT    /users/{id}             - Update user profile
GET    /users                  - List all users (admin)
POST   /users/{id}/set-role    - Set user role (admin only)
```

### Listing Endpoints
```
GET    /listings               - Get all listings
POST   /listings               - Create listing (seller)
GET    /listings/{id}          - Get listing details
PUT    /listings/{id}          - Update listing
DELETE /listings/{id}          - Delete listing
GET    /listings/user/{userId} - Get user listings
```

### Transaction Endpoints
```
POST   /transactions/{buyerId}           - Create transaction
GET    /transactions/buyer/{buyerId}     - Get buyer transactions
GET    /transactions/seller/{sellerId}   - Get seller transactions
POST   /transactions/{id}/confirm        - Confirm transaction
POST   /transactions/{id}/ship           - Ship order
POST   /transactions/{id}/deliver        - Deliver order
POST   /transactions/{id}/cancel         - Cancel transaction
```

### Notification Endpoints
```
POST   /notifications/{userId}           - Create notification
GET    /notifications/user/{userId}      - Get user notifications
GET    /notifications/user/{userId}/unread - Get unread notifications
POST   /notifications/{id}/mark-read     - Mark as read
POST   /notifications/{id}/mark-unread   - Mark as unread
DELETE /notifications/{id}               - Delete notification
```

### Review Endpoints
```
POST   /reviews                          - Submit review
GET    /reviews/listing/{listingId}      - Get listing reviews
GET    /reviews/seller/{sellerId}        - Get seller reviews
DELETE /reviews/{id}                     - Delete review
```

### Message Endpoints
```
POST   /messages                         - Send message
GET    /messages/user/{userId}           - Get user messages
GET    /messages/{id}                    - Get message details
PUT    /messages/{id}                    - Mark message as read
```

---

## Troubleshooting

### Common Issues

#### 1. Maven Build Fails
```bash
# Clear Maven cache
mvn clean

# Rebuild
mvn install -U

# If still failing, check Java version
java -version  # Should be 17+
```

#### 2. Spring Boot Won't Start
**Error:** `Unable to find a single main class`
```bash
# Solution: Ensure CampusMartApplication.java exists and has @SpringBootApplication
# Location: src/main/java/com/campusmart/campus_mart/CampusMartApplication.java
```

#### 3. Database Connection Issues
```
Error: "Access denied for user 'root'@'localhost'"
```
**Solution:**
- Verify MySQL is running: `mysql -u root -p`
- Check credentials in `application.properties`
- Ensure database exists: `CREATE DATABASE campus_mart;`

#### 4. Port 8080 Already in Use
```bash
# Change port in application.properties
server.port=8081

# Or kill existing process (Linux/Mac)
lsof -ti:8080 | xargs kill -9

# Or Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F
```

#### 5. Spring Security Annotations Not Found
```bash
# Solution: Run Maven update
mvn dependency:resolve

# Then rebuild
mvn clean install
```

#### 6. Frontend Not Loading Data
- Verify backend is running on `http://localhost:8080`
- Check CORS configuration in Spring Boot
- Open browser console (F12) for errors
- Verify API endpoints in frontend code

#### 7. Module Not Found Errors
```bash
# For specific missing modules
mvn dependency:tree

# Clean and reinstall
mvn clean install -DskipTests
```

### Getting More Help

1. **Check Application Logs**
   - Backend logs: Console output in terminal
   - Browser logs: F12 → Console tab
   - MySQL logs: Check MySQL installation directory

2. **Test API Endpoints**
   - Using curl:
     ```bash
     curl -X GET http://localhost:8080/users
     ```
   - Using REST Client in VS Code
   - Using Postman

3. **Verify Database**
   ```sql
   mysql> USE campus_mart;
   mysql> SHOW TABLES;
   mysql> SELECT * FROM user;
   ```

---

## Additional Notes

### Security Considerations
- Change all default passwords
- Implement JWT tokens for production
- Use HTTPS in production
- Never commit credentials to version control
- Use environment variables for sensitive data

### Performance Optimization
- Add database indexes for frequently queried fields
- Implement caching (Redis)
- Use pagination for large result sets
- Optimize N+1 query problems with lazy loading

### Deployment
- Build JAR: `mvn clean package`
- Deploy to server: Move JAR to server and run
- Use Docker for containerization
- Set up CI/CD pipeline

### Future Enhancements
- Implement payment gateway integration
- Add image upload functionality
- Implement real-time chat with WebSocket
- Add email notifications
- Implement admin analytics dashboard

---

## Support & Contact

For issues or questions:
1. Check this SETUP.md file first
2. Review application logs
3. Check Spring Boot and MySQL documentation
4. Consult the project README.md

---

**Last Updated:** March 2026
**Version:** 1.0

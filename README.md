# Online Food Delivery Application

A Java Full Stack web application developed using Java and Spring Boot that enables customers to browse restaurants, explore food items, and place orders online. The application provides dedicated functionalities for Customers, Restaurant Owners, and Administrators with secure, role-based access control.

## Technologies Used

- **Programming Language:** Java 17
- **Backend:** Spring Boot, Spring MVC, Spring Security
- **ORM:** Spring Data JPA, Hibernate
- **Frontend:** HTML5, CSS3, JavaScript
- **Database:** MySQL 8
- **Build Tool:** Apache Maven
- **Testing:** JUnit 5, Mockito
- **Tools:** Spring Tool Suite (STS), MySQL Workbench, Postman, Git, GitHub

## Key Features

### Customer
- User Registration, Login, and Logout
- Profile Management
- Browse and Search Restaurants
- Explore Food Items and Details
- Add Food Items to Shopping Cart
- Manage Cart Quantities
- Apply Coupons and Discounts
- Manage Delivery Addresses
- Place and Track Orders
- View Order History
- Submit Reviews for Delivered Orders
- Cash on Delivery and Demo Online Payment

### Restaurant Owner
- Restaurant Registration with Admin Approval
- Manage Restaurant Information
- Add, Update, and Delete Food Items
- Manage Food Prices and Availability
- Accept or Reject Customer Orders
- Update Order Status
- View Sales Reports and Best-Selling Food Items

### Admin
- Admin Authentication
- Approve or Reject Restaurant Registrations
- Manage Food Categories
- Manage Coupons and Discounts
- Block or Unblock Customers and Restaurant Owners
- Monitor Orders, Revenue, and Application Statistics

## Project Architecture

The application follows a layered architecture to ensure separation of concerns, maintainability, and organized business logic.

- **Controller Layer:** Handles HTTP requests and responses.
- **Service Layer:** Implements business logic.
- **Repository Layer:** Manages database operations.
- **Entity Layer:** Represents database entities.
- **DTO Layer:** Handles request and response data.
- **Security Layer:** Manages authentication and authorization.
- **Configuration Layer:** Manages application configurations.
- **Exception Layer:** Handles application errors and exceptions.

## Project Structure

```text
OnlineFoodDelivery_application
│
├── src
│   ├── main
│   │   ├── java
│   │   │   └── com.onlinefooddelivery
│   │   │       ├── config
│   │   │       ├── controller
│   │   │       ├── dto
│   │   │       ├── entity
│   │   │       ├── exception
│   │   │       ├── repository
│   │   │       ├── security
│   │   │       └── service
│   │   │
│   │   └── resources
│   │       ├── static
│   │       └── application.properties
│   │
│   └── test
│
├── pom.xml
└── README.md
```

## Installation and Setup

### Prerequisites
- Java JDK 17
- MySQL 8
- Apache Maven
- Git

### Steps to Run the Application

**1. Clone the Repository**

```bash
git clone https://github.com/Radhesham211156/Online-FoodDelivery-application.git
```

**2. Configure Database Connection**

Update your MySQL database URL, username, and password in the `application.properties` file.

**3. Run the Application**

```bash
mvn spring-boot:run
```

**4. Access the Application**

Open your browser and visit:

```text
http://localhost:8081
```

## Future Enhancements

- Real Payment Gateway Integration
- Email Notifications
- AWS Cloud Deployment

## Developer

**Radhesham Burkul**

Aspiring Java Full Stack Developer

Java | Spring Boot | Hibernate | MySQL

GitHub: [Radhesham211156](https://github.com/Radhesham211156)

# e-Book Store – Spring Boot Backend

This is a complete backend REST API for an **Online Book Store**, developed as part of a Java Internship project.  
It includes authentication, book management, cart, orders, admin features — all built using Spring Boot and PostgreSQL.

---

## Tech Stack
- Java 17  
- Spring Boot  
- Spring Data JPA / Hibernate  
- PostgreSQL  
- Spring Security + JWT  
- Maven  

## Features

###  1. Book Management (Admin)
- Add new books  
- Update book details  
- Delete books  
- View all books  
- Search (title, author)  
- Filter by category, price  
- Sort by price, name, popularity  

###  2. User Authentication & Roles
- User Registration  
- User Login (JWT token-based)  
- Roles:  
  - **ADMIN** – Full access  
  - **CUSTOMER** – Normal user  

### 3. Cart System
- Add book to cart  
- Update quantity  
- Remove from cart  
- View cart items  

###  4. Order Management
- Place an order  
- User: View own orders  
- Admin: View all orders  
- Update order status:  
  - **PENDING → SHIPPED → DELIVERED**

### 5. Search & Filters
- Search by title  
- Search by author  
- Category filter  
- Price range filter  
- Sorting options  

---

## Database Design

###  Tables
- User  
- Book  
- Category  
- Cart  
- Order  
- Order_Item  

### Relationships
- One-to-Many → User → Orders  
- One-to-Many → Category → Books  
- Many-to-Many → Orders ↔ Books (via Order_Item)  

---

## Project Structure
src/
├── main/
│ ├── java/com/shivam/ebookstore/
│ │ ├── controller/
│ │ ├── service/
│ │ ├── repository/
│ │ ├── dto/
│ │ ├── model/
│ │ └── security/
│ └── Exception/
│ └── application.properties
└── test/

---

## How to Run the Project

### 1️-Create PostgreSQL Database


### 2️ Configure `application.properties`


spring.datasource.url=jdbc:postgresql://localhost:5432/ebookstore
spring.datasource.username=postgres
spring.datasource.password=yourpassword

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true



### 3️Run the Application

mvn spring-boot:run


---

###  API will run at:
 http://localhost:8080

---

##  API Endpoints

### 🔹AUTH (Authentication)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/auth/register | Register a new user |
| POST | /api/auth/login | Login and get JWT token |

---

###  BOOKS
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/books | Get all books |
| GET | /api/books/{id} | Get single book |
| POST | /api/books | Add book (Admin) |
| PUT | /api/books/{id} | Update book |
| DELETE | /api/books/{id} | Delete book |

---

###  CART
| Method | Endpoint |
|--------|----------|
| POST | /api/cart/add |
| PUT | /api/cart/update |
| DELETE | /api/cart/remove/{bookId} |
| GET | /api/cart |

---

### ORDERS
| Method | Endpoint |
|--------|----------|
| POST | /api/orders |
| GET | /api/orders |
| GET | /api/admin/orders |
| PUT | /api/admin/orders/{id} |

---

##  Developer
**Shivam Mittal** 
Java Backend Developer – Internship Project  

---

# Thank You!



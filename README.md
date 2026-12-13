# Smart Fair Price Shop Management System

A web application to manage fair price (ration) shops. Admins manage shops, stock and distribution. Customers can search for their shop, check entitlement and stock, and view their ration history.

**Live demo:** https://your-app.onrender.com  *(free hosting, the first load may take about a minute)*

---

## Tech Stack

| Layer | Technology |
|---|---|
| Programming | Core Java 17 |
| Backend | Spring Boot 3.2 |
| Database | MySQL 8 |
| ORM | Spring Data JPA / Hibernate |
| API | REST API (JSON) |
| Frontend | HTML, CSS, Bootstrap 5, JavaScript (fetch) |
| API Testing | Postman |
| IDE | Apache NetBeans |
| Deployment | Docker, Render |

---

## Features

### Admin Module
- Secure admin login (BCrypt password hashing)
- Add, edit and delete ration items
- View, edit and delete customers
- Update shop stock
- Set shops OPEN or CLOSED
- Add shops with district, taluk and area
- Add ration cards
- Distribute ration and view distribution records
- Filter shops by district

### Customer Module
- Registration and login (linked to a ration card)
- Find shops by district, taluk and area
- View ration card details
- View monthly entitlement (Entitled / Received / Remaining)
- Check stock availability at their shop
- Check whether the shop is open or closed
- View previous distribution history

### Smart Rules
- **Duplicate distribution prevention:** remaining = monthly entitlement minus quantity already given this month. Extra requests are rejected.
- **Stock safety:** distribution is blocked if the shop is closed, the card belongs to another shop, or stock is too low. Stock is deducted in one database transaction.
- **Role protection:** admin APIs and customer APIs are separate (401 if not logged in, 403 for the wrong role).
- **Cascading dropdowns:** District, then Taluk, then Area.

---

## Screenshots

### Home and shop search
![Home](screenshots/01-home.png)

### Customer
| Register | Login |
|---|---|
| ![Register](screenshots/02-register.png) | ![Login](screenshots/03-customer-login.png) |

![Customer dashboard](screenshots/04-customer-dashboard.png)

### Admin
![Admin login](screenshots/05-admin-login.png)
![Items](screenshots/06-admin-items.png)
![Stock](screenshots/07-admin-stock.png)
![Shops and status](screenshots/08-admin-shops.png)
![Ration cards](screenshots/09-admin-cards.png)
![Distribution](screenshots/10-admin-distribution.png)

### Duplicate distribution check
![Duplicate check](screenshots/11-duplicate-check.png)

### API testing (Postman)
![Postman](screenshots/12-postman.png)

---

## Project Structure

```
SmartFPS
├── pom.xml
├── Dockerfile
├── database.sql
├── postman/                     Postman collection
├── screenshots/
└── src/main
    ├── java/com/smartfps
    │   ├── SmartFpsApplication.java
    │   ├── entity/              11 database tables
    │   ├── repository/          JPA repositories
    │   ├── service/             business rules (distribution)
    │   ├── controller/          REST APIs
    │   ├── dto/                 request/response classes
    │   ├── exception/           JSON error handling
    │   └── config/              login check, sample data
    └── resources
        ├── application.properties
        └── static/              HTML, CSS, JS pages
```

---

## Database Tables

`admin`, `district`, `taluk`, `area`, `shop`, `ration_card`, `customer`, `ration_item`, `stock`, `entitlement`, `distribution`

---

## How to Run Locally

**Requirements:** JDK 17 or newer, MySQL 8, NetBeans (or any Maven IDE).

1. Clone or download this repository.
2. Open it as a Maven project in NetBeans.
3. Open `src/main/resources/application.properties` and set your MySQL username and password.
4. Run **Clean and Build**.
5. Run `SmartFpsApplication.java`.
6. Open `http://localhost:8081` (or the port set in `application.properties`).

The database and tables are created automatically, and sample data is added on the first run.

### Sample Logins

| Role | Login | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| Customer | `ravi@example.com` | `ravi123` |

Sample ration cards: `TN-PHH-0001` (linked to Ravi), `TN-AAY-0002` and `TN-NPHH-0003` (free for registration testing).

> These are demo credentials only. Change the admin password before any real use.

---

## API Overview

| Group | Endpoints |
|---|---|
| Auth | `POST /api/auth/admin/login`, `/customer/register`, `/customer/login`, `/logout` |
| Public | `GET /api/locations/districts`, `/taluks?districtId=`, `/areas?talukId=`, `GET /api/customer/shops/search` |
| Admin | `/api/admin/items`, `/customers`, `/shops`, `/stock`, `/ration-cards`, `/distributions` |
| Customer | `/api/customer/me`, `/ration-card`, `/entitlement`, `/stock`, `/shop-status`, `/distributions` |

Import `postman/SmartFPS.postman_collection.json` into Postman and run the folders in order: Admin, Public, Customer.

---

## Deployment (Render)

1. Create a MySQL database on a provider such as Aiven or Railway.
2. Create a **Web Service** on Render from this repository (Runtime: Docker).
3. Add the environment variables `DB_URL`, `DB_USERNAME` and `DB_PASSWORD`.

---

## Future Improvements
- Tamil language support
- Reports and charts
- Edit-shop screen and admin user management
- SMS alerts for stock and distribution
- JWT authentication

---

## Author

**Your Name**
GitHub: [your-username](https://github.com/your-username)
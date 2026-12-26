# LibraryHub – Library Management System

LibraryHub is a web-based Library Management System developed using Java, Spring Boot, MySQL, HTML, CSS, and JavaScript. It helps administrators manage books, students, book issue and return records, subscriptions, and fine payments through a centralized dashboard.

## Features

- **Admin Authentication:** Secure admin login and logout.
- **Dashboard:** Overview of books, students, issued books, returned books, and financial statistics.
- **Book Management:** Add, view, edit, and delete book records.
- **Student Management:** Manage student information.
- **Issue & Return Management:** Track issued books, returns, due dates, and overdue fines.
- **Fine Management:** Calculate overdue fines and maintain payment history.
- **Subscription Management:** Multiple subscription plans with payment tracking.
- **Razorpay Integration:** Test-mode payment integration for subscriptions and fine payments.
- **Payment History:** Separate history pages for subscription and fine payments.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Backend programming |
| Spring Boot 3.5.0 | Backend framework |
| MySQL 8 | Database |
| HTML5 | Frontend structure |
| CSS3 | Styling |
| JavaScript | Frontend functionality |
| Maven | Dependency management |
| Razorpay | Payment integration |
| IntelliJ IDEA | Development environment |

## Subscription Plans

| Plan | Price |
|---|---:|
| 1 Month | ₹100 |
| 3 Months | ₹250 |
| 6 Months | ₹450 |
| 12 Months | ₹800 |

## Fine Policy

- Loan period: 14 days
- Overdue fine: ₹5 per day

## Installation and Setup

1. Clone the repository:

   `git clone https://github.com/ppandeypunj-cell/LibraryHub.git`

2. Open the project in IntelliJ IDEA.

3. Create a MySQL database named `library_db`.

4. Configure the following environment variables:

   - `DB_PASSWORD`
   - `ADMIN_USERNAME`
   - `ADMIN_PASSWORD`
   - `RAZORPAY_KEY_ID`
   - `RAZORPAY_KEY_SECRET`

5. Update database and application configuration if required.

6. Run the Spring Boot application.

7. Open the application at:

   `http://localhost:8080`

## Payment Integration

Razorpay integration is configured in Test Mode. Use valid test credentials through environment variables. Do not commit API secrets or passwords to the repository.

## Future Improvements

- Production deployment
- Enhanced security and role management
- Improved user interface
- Additional reporting and analytics

## Author

**Punj Parashar**

B.Tech – Computer Science and Engineering

KIIT, Bhubaneswar

## 📸 Project Screenshots

### Home Page
![LibraryHub Home Page](libraryhub-fulldashboard.png)

### Admin Dashboard
![LibraryHub Admin Dashboard](libraryhub-dashboard.png)

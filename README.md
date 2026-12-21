# Librarium (Java Edition)

A full-stack **Library Management System** rebuilt from the ground up using **Java 17**, **Spring Boot 3**, **Spring Data JPA**, **Spring Security**, **Thymeleaf**, **HTMX**, and **H2**.

## Tech Stack

- **Backend**: Java 17, Spring Boot 3.4.3 (Web, Data JPA, Security, Validation)
- **Server-Side UI**: Thymeleaf + Layout Dialect + HTMX + Tailwind CSS + Chart.js + Lucide Icons
- **Database**: H2 file-backed persistence (`./data/librarium`) — swap `application.properties` for PostgreSQL or MySQL anytime
- **Exports & QR**: OpenPDF (`.pdf` reports), Apache POI (`.xlsx` reports), ZXing (QR PNG generation)
- **Build Tool**: Maven Wrapper (`./mvnw` / `.\mvnw.cmd`)

## Features

- **Authentication & RBAC**: Form login + BCrypt passwords with `ADMIN` and `STUDENT` roles (plus quick-fill demo credentials on `/login`).
- **Dashboard & Analytics**: Live KPIs, Monthly Borrowings bar chart, Category breakdown doughnut chart, Overdue alerts, Most Borrowed books, and Recent Activity.
- **Books Catalog**: Add, edit, delete (protected against deleting books with borrowing history), cover image upload, live HTMX search & category filtering, QR code modal, and public `/book/{id}` QR landing cards.
- **Members Directory**: Manage `STANDARD`, `PREMIUM`, `STUDENT`, and `FACULTY` members with HTMX search & filtering.
- **Circulation (Borrowings)**: Issue books with configurable loan days and per-member borrowing limits, return books with automatic stock updates, and status tracking (`ISSUED`, `OVERDUE`, `RETURNED`).
- **Fines Ledger**: Automatic late fee computation (`lateDays * finePerDay`), summary stats, and fine settlement tracking.
- **Reports & Exports**: Filterable Books, Members, and Borrowings reports with 1-click **PDF** and **Excel (.xlsx)** download.
- **REST API**: JSON endpoints under `/api/**` (`/api/books`, `/api/members`, `/api/borrowings`, `/api/fines`, `/api/dashboard`, `/api/settings`, `/api/search`).

## Running Locally

```powershell
# Run tests
.\mvnw.cmd test

# Start the application
.\mvnw.cmd spring-boot:run
```

Open **http://localhost:8080** in your browser.

### Default Demo Accounts

| Role | Username | Password |
| :--- | :--- | :--- |
| Admin | `admin` | `admin123` |
| Student | `student` | `student123` |

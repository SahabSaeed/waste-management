# Waste Management System

Software Construction PBL project (BESE-30ABC, Fall 2026).
A Spring Boot web application with three roles: **Citizen**, **Collector** and **Admin**.

## Tech stack

Java 17, Spring Boot, Spring Security, Spring Data JPA, Thymeleaf, Bootstrap, MySQL 8, Maven.

## Getting started (every team member does this once)

1. **Install:** JDK 17, IntelliJ IDEA, Git, MySQL Server and MySQL Workbench.
2. **Clone the repository** (after accepting the GitHub invitation):
   ```
   git clone https://github.com/SahabSaeed/waste-management.git
   ```
   Then open the cloned folder in IntelliJ (File -> Open, choose the folder that contains `pom.xml`) and click **Trust Project**. Wait until Maven finishes downloading libraries.
3. **Set the project JDK** if IntelliJ shows "Project JDK is not defined": click **Setup SDK** and choose JDK 17.
4. **Create your own local database.** In MySQL Workbench run:
   ```sql
   CREATE DATABASE waste_management_db;
   ```
   Every member has a separate database on their own laptop. Tables are created automatically when the application starts.
5. **Create your local config file.** In `src/main/resources`, copy `application-local.properties.example` and name the copy exactly `application-local.properties`. Put your own MySQL password in it.
   This file is listed in `.gitignore`. **Never commit it and never share your password.**
6. **Run** `WasteManagementApplication` (green run button). Open http://localhost:8080

## Demo accounts

| Role | Login |
|---|---|
| Admin | `admin@waste.com` / `Admin@123` (created automatically at startup) |
| Citizen / Collector | Register at `/register`. Pick the same area for a citizen and a collector to test pickups. |

## Project structure

```
com.wastemgmt
 |-- controller   web requests
 |-- service      business logic
 |-- repository   database access
 |-- model        entities and enums
 |-- dto          form objects with validation
 |-- exception    custom exceptions
 |-- config       security and startup data
```

Keep this layering: Controller -> Service -> Repository. Controllers do not talk to repositories directly.

## Team workflow

- **Never work directly on `main`.** Create your own branch for each task:
  ```
  git checkout main
  git pull
  git checkout -b feature-short-name
  ```
- Commit small and often, then push your branch:
  ```
  git add .
  git commit -m "Short clear message"
  git push -u origin feature-short-name
  ```
- Open a **Pull Request** on GitHub. Another member reviews it before it is merged into `main`.
- Before starting new work, run `git checkout main` and `git pull` so you have the latest code.

## Who works on what

| Member | Area |
|---|---|
| Sahab | Project setup, login and roles, Feature 1 (pickup scheduling), Feature 3 (collector assignment) |
| Zahra | Database design, Feature 4 (energy dashboard), Feature 5 (rewards, dumping reports, analytics) |
| Bakhtawar | Frontend pages and styling (keep existing form field names so the backend keeps working) |
| Shanza | Feature 2 (classification guide), UML diagrams, test cases, reports |

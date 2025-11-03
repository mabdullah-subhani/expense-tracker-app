# 💰 Expense Tracker Application

## 📌 Overview

Expense Tracker is a **microservices-based application** that helps users track and manage their expenses with secure authentication.  
The backend is built with **Spring Boot microservices**, while the frontend is built with **Vue.js (Quasar Framework)**.

This repository contains:

* **Backend source code** (`/backend`) + **pre-built JAR files** (`/release-backend`)
* **Frontend source code** (`/frontend`) + **pre-built SPA build** (`/release-frontend`)

👉 You can either run from **source** (for developers) or directly use the **release folders** (for supervisors/testers).

---

## 🏗️ Microservices Architecture

### 🔹 1. Eureka Server (Port: `8761`)

* Acts as the **service registry** where all microservices register.
* Provides centralized discovery and monitoring.

### 🔹 2. Auth Service (Port: `8080`)

* Handles **user authentication and authorization** using JWT.
* Provides user registration, login, and **profile management** (update username, email, and password).

### 🔹 3. Expense Service (Port: `8081`)

* Manages CRUD operations for **Expenses** and **Expense Categories**:
  * ✅ Create, Read, Update, and Delete Expenses
  * 🧾 Manage Expense Categories
  * 📊 Fetch aggregated expense data for charts and statistics

### 🔹 4. Gateway Service (Port: `8082`)

* Acts as a **single entry point** for all frontend and backend API requests.
* Routes requests to Auth and Expense Services securely.

---

## 🎨 Frontend (Vue + Quasar SPA)

The frontend is a **Single Page Application (SPA)** built with Vue.js and Quasar Framework.  
It is already compiled and available in the `/release-frontend` folder.

### Pages Included:

* 🔑 **Login Page** → User login via JWT  
* 🆕 **Register Page** → New user registration  
* 📊 **Dashboard** → Displays charts, quick stats, and filters for expenses  
* 💵 **Expenses List** → Manage all user expenses with add/edit/delete  
* 🏷️ **Expense Categories** → Create and manage expense categories  
* 👤 **Profile Management** → Update username, email, and password  

---

## 🖼️ Application Screenshots

Below are the main pages of the Expense Tracker Application.

### 🔑 Login Page
Secure login page for existing users.  
![Login](./screenshots/login.png)

### 🆕 Register Page
Create a new account easily.  
![Register](./screenshots/register.png)

### 📊 Dashboard
Displays two interactive charts:  
* **Bar Chart** → Shows *Monthly Expenses* (last six months trend)  
* **Donut Chart** → Shows *Top Expense Categories* (top 5 categories overall)  

Below charts:
* **Quick Stats** → Total Expenses, Total Categories (digital stats)  
* **Filters** → Select time ranges (Last Day, Week, Month, 3 Months, Year)  
* Shows total amount & highest expense category summary  

![Dashboard](./screenshots/dashboard.png)

### 💵 Expenses List
Shows all expenses in a table with columns:
* **Title**, **Amount**, **Category**, **Date**, and **Actions (Edit/Delete)**  
Includes an **Add Expense** button to create new expenses.  
![Expense List](./screenshots/expenses-list.png)

### ➕ Add Expense
Add new expense by entering:
* **Title**, **Amount**, **Date**, and **Category** (dropdown of existing categories).  
![Add Expense](./screenshots/add-expense.png)

### 🏷️ Expense Categories
Displays a list of categories with options to **Edit** and **Delete**.  
Also includes an **Add Category** button to create new ones by name.  
![Categories](./screenshots/categories.png)

### ➕ Add Expense Category
Allows the user to create a new expense category by simply entering the **category name** and saving it.  
![Add Category](./screenshots/add-category.png)

### 👤 Profile Management
Manage your account securely — update username, email, and password.  
![Profile](./screenshots/profile.png)

---

## ⚙️ Setup Manual

### 1️⃣ Prerequisites

* Install **Java 17+**  
* Install **Node.js (with npm)**

---

### 2️⃣ Run Backend (Spring Boot Microservices)

You have **two options**:

#### 👉 Option A – Run from Release JARs (recommended)

Use the JARs provided in `/release-backend`:

```bash
# Step 1 – Start Eureka Server
cd release-backend
java -jar eureka-server.jar

# Step 2 – Start Auth Service
java -jar auth-service.jar

# Step 3 – Start Expense Service
java -jar expense-service.jar

# Step 4 – Start Gateway Service
java -jar gateway-service.jar
```

📌 Eureka Dashboard → http://localhost:8761  
📌 Gateway (entry point) → http://localhost:8082  

---

#### 👉 Option B – Run from Source Code

Before running from source, you must set a `JWT_SECRET` environment variable on your system.  
This key is required by **Auth Service** and **Gateway Service** for JWT token generation and validation.

Example secret (base64-encoded format):

```
AbCdEfGhIjKlMnOpQrStUvWxYz1234567890+/=
```

Set it using:

**Windows (PowerShell):**
```bash
setx JWT_SECRET "your_base64_encoded_secret_here"
```

**macOS/Linux:**
```bash
export JWT_SECRET="your_base64_encoded_secret_here"
```

💡 In IntelliJ IDEA:  
`Run → Edit Configurations → Environment Variables` → Add `JWT_SECRET`

Now build and run each service manually:

```bash
cd backend/eureka-server
mvn clean package -DskipTests
java -jar target/eureka-server-0.0.1-SNAPSHOT.jar

cd backend/auth-service
mvn clean package -DskipTests
java -jar target/auth-service-0.0.1-SNAPSHOT.jar

cd backend/expense-service
mvn clean package -DskipTests
java -jar target/expense-service-0.0.1-SNAPSHOT.jar

cd backend/gateway-service
mvn clean package -DskipTests
java -jar target/gateway-service-0.0.1-SNAPSHOT.jar
```

---

### 3️⃣ Run Frontend

You can run it from either the release build or source code.

#### 👉 Option A – Run from Release Build

```bash
cd release-frontend
npx serve .
```

📌 Access → http://localhost:3000  

---

#### 👉 Option B – Run from Source Code

If you want to develop or modify the frontend:

```bash
cd frontend
npm install
quasar dev
```

---

## ✅ Project Flow

1️⃣ Start **Eureka Server (8761)**  
2️⃣ Start **Auth Service (8080)**  
3️⃣ Start **Expense Service (8081)**  
4️⃣ Start **Gateway Service (8082)**  
5️⃣ Run frontend with `npx serve .` inside `/release-frontend` → open `http://localhost:3000`

---

## 🚀 Features Recap

* 🔐 **Secure Authentication (JWT)**  
* 💵 **Expense Management (Add, Edit, Delete)**  
* 🏷️ **Expense Category Management**  
* 📊 **Dashboard Analytics (Bar & Donut Charts)**  
* ⚡ **Microservices-based Architecture**  
* 🌐 **API Gateway with centralized routing**  
* 🎨 **SPA frontend ready-to-serve (no build required)**

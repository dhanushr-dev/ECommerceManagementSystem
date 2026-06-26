# 🛒 E-Commerce Management System

> A console-based E-Commerce Management System built with **Core Java**, **JDBC**, and **MySQL** — no frameworks, pure Java only.

![Java](https://img.shields.io/badge/Java-17+-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![JDBC](https://img.shields.io/badge/JDBC-Core-007396?style=for-the-badge&logo=java&logoColor=white)
![Git](https://img.shields.io/badge/Git-GitHub-F05032?style=for-the-badge&logo=git&logoColor=white)

---

## ✨ Features

| Feature | Description |
|---------|-------------|
| 🔐 **User Authentication** | Register and Login with role-based access (Customer / Admin) |
| 📦 **Product Management** | Admin can Add, Update, Delete, and View products |
| 🛒 **Shopping Cart** | Customers can add products to cart, view cart, and remove items |
| 📋 **Order Management** | Place orders with JDBC transactions, view order history |
| 👑 **Admin Panel** | Full admin dashboard with user, product, and order management |
| 💾 **MySQL Database** | Persistent data storage with relational schema and foreign keys |

---

## 🗂️ Folder Structure

```
ECommerceManagementSystem/
├── src/
│   └── com/
│       └── ecommerce/
│           ├── Main.java                  # Entry point
│           ├── db/
│           │   └── DBConnection.java      # Singleton JDBC connection
│           ├── model/
│           │   ├── User.java              # User POJO
│           │   ├── Product.java           # Product POJO
│           │   ├── CartItem.java          # Cart item POJO
│           │   └── Order.java             # Order POJO
│           ├── dao/
│           │   ├── UserDAO.java           # User data access
│           │   ├── ProductDAO.java        # Product data access
│           │   ├── CartDAO.java           # Cart data access
│           │   └── OrderDAO.java          # Order data access (transactions)
│           ├── service/
│           │   ├── UserService.java       # User business logic
│           │   ├── ProductService.java    # Product business logic
│           │   ├── CartService.java       # Cart business logic
│           │   └── OrderService.java      # Order business logic
│           └── ui/
│               ├── MainMenu.java          # Main menu (Register/Login/Exit)
│               ├── UserMenu.java          # Customer dashboard
│               ├── AdminMenu.java         # Admin dashboard
│               └── CartMenu.java          # Cart operations menu
├── sql/
│   └── schema.sql                         # Database schema + sample data
├── .gitignore
└── README.md
```

---

## 🚀 Setup Instructions

### Prerequisites
- **JDK 17+** installed
- **MySQL 8.0+** installed and running
- **IntelliJ IDEA** (Community or Ultimate)
- **MySQL Connector/J** (JDBC driver JAR)

### Steps

1. **Clone the repository**
   ```bash
   git clone https://github.com/<your-username>/ECommerceManagementSystem.git
   cd ECommerceManagementSystem
   ```

2. **Set up the database**
   - Open MySQL Workbench or terminal
   - Run the SQL script:
     ```bash
     mysql -u root -p < sql/schema.sql
     ```

3. **Open in IntelliJ IDEA**
   - File → Open → Select the project folder
   - Mark `src/` as the Sources Root (Right-click → Mark Directory As → Sources Root)

4. **Add MySQL JDBC Driver**
   - Download `mysql-connector-j-8.x.x.jar` from [MySQL Downloads](https://dev.mysql.com/downloads/connector/j/)
   - File → Project Structure → Libraries → Add JAR → Select the downloaded JAR

5. **Update database credentials** (if different from defaults)
   - Open `src/com/ecommerce/db/DBConnection.java`
   - Modify `URL`, `USER`, and `PASSWORD` constants

6. **Run the application**
   - Open `src/com/ecommerce/Main.java`
   - Click the green **Run** button or press `Shift + F10`

### Sample Login Credentials

| Role     | Email               | Password    |
|----------|---------------------|-------------|
| Admin    | admin@ecommerce.com | admin123    |
| Customer | alice@gmail.com     | alice123    |
| Customer | bob@gmail.com       | bob123      |

---

## 🛠️ Tech Stack

| Technology | Purpose |
|------------|---------|
| **Core Java (JDK 17)** | Application logic, OOP, Collections |
| **JDBC** | Database connectivity (no ORM) |
| **MySQL 8.0** | Relational database |
| **SQL** | Schema design, queries, transactions |
| **IntelliJ IDEA** | IDE for development |
| **Git & GitHub** | Version control |

---

## 🔗 Key Technical Highlights

- **DAO Pattern** — Clean separation of database operations from business logic
- **Service Layer** — Input validation before any database operation
- **JDBC Transactions** — `placeOrder()` uses `setAutoCommit(false)`, `commit()`, and `rollback()` for atomicity
- **Singleton Connection** — `DBConnection` ensures a single shared connection instance
- **Try-with-Resources** — All JDBC resources (`Connection`, `PreparedStatement`, `ResultSet`) are auto-closed
- **PreparedStatement** — All queries use parameterized statements to prevent SQL injection

---

## 🤖 AI Tools Used

This project was built with the assistance of **Claude AI** (Anthropic). AI was used for:
- Code generation and scaffolding
- Debugging and error resolution
- Improving code structure and development productivity
- README and documentation generation

---

## 📄 License

This project is for educational purposes. Feel free to use and modify it as needed.

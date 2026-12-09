# ☕ Specialized Coffee Roastery and Cafe Management System

**Version 3.0**

A Java-based desktop application designed to simplify the daily operations of a specialized coffee roastery and cafe. Developed as part of the CSE215 Lab project, this application demonstrates core Object-Oriented Programming (OOP) concepts through a graphical user interface built with Java Swing.

## 📖 Project Description

The Specialized Coffee Roastery and Cafe Management System helps cafe staff manage customer orders, calculate bills, apply loyalty discounts, and maintain invoice records.

Version 3.0 introduces an improved interface with separate tabs for order processing and invoice history, live bill calculations, customer loyalty tracking, and persistent invoice storage using CSV files.

## ✨ Key Features

- **Order Management:** Create customer orders by selecting products and quantities.
- **Live Bill Calculation:** Automatically calculate unit prices, subtotals, discounts, and final totals.
- **Customer Loyalty System:** Track returning customers and apply loyalty discounts.
- **Invoice Generation:** Preview and save customer invoices.
- **Invoice History:** View previously saved invoices in a dedicated tab.
- **Invoice Search:** Search invoice records to find specific transactions.
- **Invoice Management:** View or delete individual invoices and clear invoice history.
- **Data Persistence:** Automatically save invoice records locally in `invoices.csv`.
- **Unique Invoice IDs:** Generate unique identifiers for individual transactions.

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java | Core programming language |
| Java Swing | Desktop graphical user interface |
| Java AWT | GUI components and event handling |
| File I/O | Local data storage |
| CSV | Invoice record management |
| BigDecimal | Financial calculations |
| Object-Oriented Programming | Application structure and design |

## 🚀 How to Run the Project

### Prerequisites

- Java Development Kit (JDK) 11 or higher.
- A Java-compatible IDE, such as IntelliJ IDEA, Eclipse, or VS Code (optional).

### Steps

**1. Clone the repository**

```bash
git clone https://github.com/asadullah-001/Specialized-Coffee-Roastery-and-Cafe-Management-System.git
```

**2. Navigate to the project directory**

```bash
cd Specialized-Coffee-Roastery-and-Cafe-Management-System
```

**3. Compile the source code**

```bash
javac CoffeeCafe.java
```

**4. Run the application**

```bash
java CoffeeCafe
```

The application will launch in a desktop window. Invoice records will be stored in `invoices.csv` in the application's working directory.

## 📂 Project Structure

```text
Specialized-Coffee-Roastery-and-Cafe-Management-System/
│
├── CoffeeCafe.java
├── invoices.csv
├── README.md
└── LICENSE
```

*Note: `invoices.csv` is generated automatically when invoice data is saved.*

## 🎓 Academic Information

- **Course:** CSE215
- **Project Type:** Lab Project
- **Programming Language:** Java
- **Application Type:** Desktop GUI Application

## 📌 Version History

| Version | Description |
|---|---|
| v2.0 | Earlier version of the coffee cafe management application. |
| v3.0 | Improved interface, live billing, customer loyalty tracking, invoice preview, searchable invoice history, and CSV-based persistence. |

## 👨‍💻 Maintainer

**Sabah Azman**

- **GitHub:** [@sabazmnah-web](https://github.com/sabazmnah-web)
- **Role:** Repository maintainer and developer of the v3.0 updates.

## 🔗 Original Repository

This project was forked from ([Asadullah's Specialized Coffee Roastery and Cafe Management System](https://github.com/asadullah-001/Computer-Shop-Inventory-Customer-Invoice-Management-System)).

The original project was developed by **Asadullah**. Subsequent modifications and improvements are maintained separately in this fork.

---

⭐ If you find this project useful, consider giving the repository a star!

💳 UPI Banking Transaction System

A console-based UPI Banking Transaction System developed using Advanced Java, JDBC, and MySQL to simulate real-world digital payment transactions.

The project focuses on implementing secure money transfers, database transactions, ACID properties, rollback/recovery mechanisms, and exception handling using JDBC and MySQL.

---

🚀 Features

- 💸 Real-time money transfer between UPI users
- 🔍 Sender and receiver UPI ID validation
- 🚫 Same sender and receiver UPI validation
- 💰 Insufficient balance detection
- 🔄 Payment retry mechanism
- 🔐 Secure database operations using "PreparedStatement"
- ⚡ JDBC transaction management
- 💾 Commit and rollback support
- 📌 Savepoint and recovery support
- 🛡️ Exception handling
- 🔄 Automatic transaction recovery
- 📊 Real-time balance updates
- 🔒 ACID transaction properties

---

🛠️ Tech Stack

Technology| Purpose
Java| Application development
Advanced Java| JDBC and exception handling
JDBC| Database connectivity
MySQL| Data persistence
SQL| Database operations
TCL| Transaction management
Eclipse / IntelliJ IDEA| Development
Git & GitHub| Version control

---

🏗️ Project Architecture

User
 │
 ▼
Console Application
 │
 ▼
UPI Validation
 │
 ├── Invalid UPI → Retry
 │
 ├── Same UPI → Reject Transaction
 │
 └── Valid UPI
        │
        ▼
   Balance Validation
        │
        ├── Insufficient Balance → Reject
        │
        └── Sufficient Balance
                │
                ▼
        Start Database Transaction
                │
                ▼
        Debit Sender Account
                │
                ▼
        Credit Receiver Account
                │
                ▼
        Transaction Successful
                │
                ▼
             COMMIT

If an error occurs during the transaction:

Transaction Failure
       │
       ▼
   SAVEPOINT
       │
       ▼
   ROLLBACK
       │
       ▼
Payment Recovery / Retry

---

💡 Transaction Management

One of the main objectives of this project is to understand how database transactions maintain consistency during money transfers.

The application disables automatic commits before performing a transfer:

connection.setAutoCommit(false);

After successfully updating both accounts:

connection.commit();

If an exception or failure occurs:

connection.rollback();

Savepoints are also used when partial transaction recovery is required:

Savepoint savepoint = connection.setSavepoint();

This ensures that the sender's debit and receiver's credit are treated as part of a controlled transaction.

---

🔐 ACID Properties

The project demonstrates the four fundamental ACID properties of database transactions.

Atomicity

A money transfer should either complete completely or not happen at all.

Sender Debit
     +
Receiver Credit
     =
Successful Transaction

If one operation fails, the transaction can be rolled back.

Consistency

The database should always remain in a valid state.

For example:

Before Transfer:
Sender   = ₹5000
Receiver = ₹2000

Transfer = ₹1000

After Transfer:
Sender   = ₹4000
Receiver = ₹3000

Isolation

Transactions are controlled using JDBC transaction management so that intermediate changes are not treated as completed transactions.

Durability

Once the transaction is successfully committed, the updated balances are permanently stored in the database.

---

🧪 Real-World Cases Implemented

1️⃣ Invalid UPI ID

If the sender or receiver UPI ID does not exist:

Invalid upi_id. Check once and re-enter.

The user can enter the UPI ID again.

---

2️⃣ Same Sender and Receiver

The system prevents a user from transferring money to their own UPI ID.

Sender and Receiver UPI ID cannot be same.

---

3️⃣ Insufficient Balance

Before transferring money, the sender's balance is checked.

Example:

Available Balance: ₹500
Transfer Amount: ₹1000

Insufficient balance.

The transaction is rejected without modifying the database.

---

4️⃣ Payment Failure

If an unexpected exception occurs during the transaction:

Payment failed.
Do you want to retry? Yes/No

The transaction can be safely rolled back and retried.

---

5️⃣ Successful Transaction

When all validations pass:

Sender Account  → Debit
Receiver Account → Credit
        ↓
     COMMIT
        ↓
Transaction Successful

The updated balances are stored in MySQL.

---

🗄️ Database

The application uses MySQL for storing user/account information.

Example account structure:

CREATE TABLE users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100),
    upi_id VARCHAR(100) UNIQUE,
    balance DECIMAL(10,2)
);

Example data:

+----+---------+----------------------+----------+
| ID | Name    | UPI_ID               | Balance  |
+----+---------+----------------------+----------+
| 1  | Rahul   | rahul@upi            | 5000.00  |
| 2  | Priya   | priya@upi            | 3000.00  |
+----+---------+----------------------+----------+

---

🔒 SQL Injection Prevention

The project uses JDBC "PreparedStatement" instead of directly concatenating user input into SQL queries.

Example:

PreparedStatement ps = connection.prepareStatement(
    "SELECT balance FROM users WHERE upi_id = ?"
);

ps.setString(1, upiId);

This helps prevent SQL injection and provides safer database operations.

---

🔄 Transaction Flow

1. Enter Sender UPI
          ↓
2. Validate Sender
          ↓
3. Enter Receiver UPI
          ↓
4. Validate Receiver
          ↓
5. Check Same UPI
          ↓
6. Enter Amount
          ↓
7. Check Sender Balance
          ↓
8. Disable Auto Commit
          ↓
9. Debit Sender
          ↓
10. Credit Receiver
          ↓
11. Commit Transaction
          ↓
12. Display Updated Balances

If any operation fails:

Exception
   ↓
Rollback
   ↓
Restore Previous State
   ↓
Retry / Exit

---

📂 Project Structure

UPI-Banking-System/
│
├── src/
│   └── main/
│       └── java/
│           ├── connection/
│           │   └── DBConnection.java
│           │
│           ├── dao/
│           │   └── UserDAO.java
│           │
│           ├── model/
│           │   └── User.java
│           │
│           ├── service/
│           │   └── TransactionService.java
│           │
│           └── main/
│               └── BankingApplication.java
│
├── sql/
│   └── database.sql
│
├── README.md
└── .gitignore

«Update the package/file names above if your actual project structure is different.»

---

⚙️ Prerequisites

Make sure the following are installed:

- Java JDK 8 or above
- MySQL Server
- MySQL Workbench (optional)
- JDBC MySQL Driver
- Eclipse / IntelliJ IDEA
- Git

---

🔧 Setup & Installation

1. Clone the Repository

git clone https://github.com/YOUR-USERNAME/YOUR-REPOSITORY.git

2. Create the Database

Open MySQL and execute:

CREATE DATABASE upi_banking;

Then select the database:

USE upi_banking;

Execute the SQL script provided in the "sql" folder.

---

3. Configure Database Connection

Update your JDBC configuration:

String url = "jdbc:mysql://localhost:3306/upi_banking";
String username = "root";
String password = "YOUR_PASSWORD";

Replace "YOUR_PASSWORD" with your local MySQL password.

Do not commit real database passwords to GitHub.

---

4. Add MySQL JDBC Driver

If using Maven, add the MySQL Connector/J dependency to "pom.xml".

If you are using a normal Java project, add the MySQL Connector/J ".jar" file to the project's build path.

---

5. Run the Application

Run:

BankingApplication.java

The application will start in the console and ask for the sender UPI ID, receiver UPI ID, and transaction amount.

---

🖥️ Sample Execution

========== UPI BANKING SYSTEM ==========

Enter Sender UPI ID:
rahul@upi

Enter Receiver UPI ID:
priya@upi

Enter Amount:
1000

Processing payment...

Payment Successful!

₹1000 transferred successfully.

Updated Sender Balance   : ₹4000
Updated Receiver Balance : ₹4000

Failed Transaction Example

Enter Sender UPI ID:
rahul@upi

Enter Receiver UPI ID:
priya@upi

Enter Amount:
10000

Available Balance: ₹4000

Insufficient balance. Check once.

---

🎯 Learning Outcomes

Through this project, I gained practical understanding of:

- JDBC database connectivity
- "Connection", "PreparedStatement", and "ResultSet"
- MySQL database operations
- SQL transaction management
- "commit()"
- "rollback()"
- "Savepoint"
- "setAutoCommit(false)"
- ACID properties
- Exception handling
- Data consistency
- Transaction recovery
- Secure SQL queries
- Backend transaction processing

---

🔮 Future Enhancements

The project can be extended with:

- 🔐 User authentication and PIN verification
- 🔑 Password/PIN encryption
- 📱 REST API using Spring Boot
- 🌐 Web-based UPI interface
- 📜 Transaction history
- 🔔 Payment notifications
- 👤 User registration
- 💳 QR-code based payments
- 🧾 Transaction receipts
- 📊 Admin dashboard
- 🐳 Docker deployment
- ☁️ Cloud database integration

---

👩‍💻 Author

Devarala Rajyalakshmi

Java Developer | Backend Development | JDBC | MySQL | Spring Boot

📌 LinkedIn: "https://www.linkedin.com/in/rajyalakshmi-devarala"

---

⭐ If You Like This Project

If you found this project useful for learning Java, JDBC, MySQL, and transaction management, consider giving the repository a ⭐.

---

📜 License

This project is created for educational and learning purposes.

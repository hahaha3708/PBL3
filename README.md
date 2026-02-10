# Expense Management App (QuanLyChiTieu)

## 📖 Introduction
A personal expense management application designed to help users effectively track income, expenses, and savings. Built on the JavaFX platform with a modern interface (Material Design), the application provides an intuitive and user-friendly experience.

## ✨ Key Features
- **Transaction Management**: Record and track detailed income/expense history.
- **Category Management**: Manage diverse categories (Food, Shopping, Transportation, etc.).
- **Savings Management**: Create and monitor progress of saving goals.
- **Account System**:
  - Secure Registration and Login.
  - Account recovery via security questions.
  - Role-based user authorization.
- **Modern Interface**: Utilizes MaterialFX and ControlsFX for the best user experience.

## 📸 Screenshots

### 🔑 Authentication & Access
**Login Screen**
<p>
  <img src="https://github.com/user-attachments/assets/ca5aa775-18a3-401c-af8a-b2004803bd2e" width="350" alt="Login Screen" />
</p>

---

### 📊 Dashboard & Monitoring
**Financial Dashboard**
<p>
  <img src="https://github.com/user-attachments/assets/e9e6559b-a16b-4e50-9699-75ec8e83e90d" width="800" alt="Dashboard" />
</p>

---

### 💸 Management Features
**Transaction List**
<p>
  <img src="https://github.com/user-attachments/assets/f602a2da-35e4-42ce-97c5-c712c5c6b9e9" width="800" alt="Transaction List" />
</p>

**Savings Goals**
<p>
  <img src="https://github.com/user-attachments/assets/7790ad76-7650-48d7-99a6-43128a980a31" width="800" alt="Savings Goals" />
</p> in your project root and add your screenshot images there.

## 🛠 Tech Stack
- **Language**: Java 21
- **GUI Framework**: JavaFX 21
- **UI Libraries**: MaterialFX 11.17, ControlsFX 11.2, Ikonli (Icons)
- **Database**: MySQL (Connector/J 9.3.0)
- **Build Tool**: Maven
- **Others**: Lombok, FormsFX

## ⚙️ Installation & Setup

### System Requirements
- Java Development Kit (JDK) 21 or higher.
- Maven 3.x.
- MySQL Server.

### Installation Steps
1. **Clone the repository**:
   ```bash
   git clone <repository-url>
   ```

2. **Database Configuration**:
   - Create a corresponding MySQL database.
   - Check and update connection details (URL, User, Password) in the `org.example.quanlichitieu.config` package or properties file in `src/main/resources`.

3. **Install Dependencies**:
   Run the following command at the project root (where `pom.xml` is located):
   ```bash
   mvn clean install
   ```

4. **Run the Application**:
   - **Method 1 (IDE)**: Open the project in IntelliJ IDEA/Eclipse, navigate to `src/main/java/org/example/quanlichitieu/App.java` and select **Run**.
   - **Method 2 (Maven)**:
     ```bash
     mvn javafx:run
     ```

## 👥 Author
- Project implemented for the PBL3 course.

## 📄 License
MIT License.

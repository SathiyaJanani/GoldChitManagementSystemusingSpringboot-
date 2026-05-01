# ⚜ Gold Chit Management System

A full-stack, professional Gold Chit Fund Management System built with:
- **Frontend**: HTML5 + CSS3 + Vanilla JS (Luxury Gold Dark Theme)
- **Backend**: Spring Boot 3 (REST API)
- **Database**: SQLite (file-based, zero setup)

---

## 📁 Project Structure

```
GOLD_CHIT_SYSTEM/
├── backend/                          ← Spring Boot Application
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/goldchit/
│       │   ├── GoldChitApplication.java     ← Main entry point
│       │   ├── controller/
│       │   │   └── GoldChitController.java  ← REST APIs
│       │   ├── model/
│       │   │   ├── Customer.java
│       │   │   ├── Scheme.java
│       │   │   ├── Payment.java
│       │   │   ├── GoldSettings.java
│       │   │   └── CreditScore.java
│       │   ├── repository/
│       │   │   ├── CustomerRepository.java
│       │   │   ├── SchemeRepository.java
│       │   │   ├── PaymentRepository.java
│       │   │   ├── GoldSettingsRepository.java
│       │   │   └── CreditScoreRepository.java
│       │   └── service/
│       │       ├── CustomerService.java
│       │       ├── SchemeService.java
│       │       ├── PaymentService.java
│       │       └── GoldSettingsService.java
│       └── resources/
│           └── application.properties       ← SQLite config
├── frontend/                         ← Static Web Files
│   ├── index.html                    ← Login Page
│   ├── css/
│   │   └── style.css                 ← Complete styling
│   ├── js/
│   │   └── api.js                    ← API utility & helpers
│   └── pages/
│       ├── admin-dashboard.html      ← Admin Panel
│       ├── officer-dashboard.html    ← Account Officer Panel
│       ├── customer-dashboard.html   ← Customer Portal
│       └── register.html             ← Customer Registration
├── database/                         ← SQLite DB (auto-created)
│   └── goldchit.db                   ← Created on first run
└── README.md
```

---

## 🚀 How to Run in VS Code

### Prerequisites
- Java 17+
- Maven 3.8+
- VS Code with extensions:
  - **Extension Pack for Java** (Microsoft)
  - **Live Server** (Ritwick Dey)
  - **Spring Boot Extension Pack** (VMware)

---

### Step 1 — Open the Project

```bash
# Open VS Code in the project root
code GOLD_CHIT_SYSTEM
```

---

### Step 2 — Start the Backend (Spring Boot)

**Option A — VS Code GUI:**
1. Open `backend/src/main/java/com/goldchit/GoldChitApplication.java`
2. Click the ▶️ **Run** button above `main()` method
3. Wait for: `Started GoldChitApplication on port 8080`

**Option B — Terminal:**
```bash
cd backend
mvn spring-boot:run
```

**Option C — Maven Build then Run:**
```bash
cd backend
mvn clean package -DskipTests
java -jar target/gold-chit-system-1.0.0.jar
```

✅ Backend runs at: `http://localhost:8080`

---

### Step 3 — Start the Frontend (Live Server)

1. Right-click `frontend/index.html` in VS Code Explorer
2. Select **"Open with Live Server"**
3. Browser opens at `http://127.0.0.1:5500/frontend/index.html`

---

## 🔐 Login Credentials

| Role | Username | Password |
|------|----------|----------|
| Admin | `admin` | `admin123` |
| Account Officer | `officer` | `officer123` |
| Customer | *(register first)* | *(your password)* |

---

## 🌐 API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/health` | Health check |
| GET | `/api/dashboard/summary` | Dashboard stats |
| POST | `/api/customers/register` | Register customer |
| POST | `/api/customers/login` | Customer login |
| GET | `/api/customers` | All customers |
| GET | `/api/schemes` | All schemes |
| GET | `/api/schemes/active` | Active schemes only |
| POST | `/api/schemes` | Create scheme |
| PUT | `/api/schemes/{id}/status` | Activate/Deactivate |
| GET | `/api/payments` | All payments |
| POST | `/api/payments` | Make payment |
| GET | `/api/payments/customer/{id}` | Customer payments |
| GET | `/api/gold-settings` | Current gold rates |
| POST | `/api/gold-settings` | Update gold rates |
| GET | `/api/credit-scores` | All credit scores |

---

## 🗃️ Database

SQLite database is **automatically created** at `database/goldchit.db` when you first run the backend. No setup required!

Tables created automatically:
- `customers`
- `schemes`
- `payments`
- `gold_settings`
- `credit_scores`

---

## 🎨 Features

### Admin
- ✅ Create, update, activate/deactivate gold schemes
- ✅ Set gold rate, making charges, melting loss percentage
- ✅ Create special offers and discounts
- ✅ View all customers
- ✅ Dashboard analytics

### Account Officer
- ✅ Verify payments (paid vs pending)
- ✅ View all payment records
- ✅ Credit score management
- ✅ Late payment penalty calculator
- ✅ Refund processing
- ✅ Financial report generation
- ✅ Gold rate history

### Customer
- ✅ Register & login
- ✅ Browse & join schemes
- ✅ Make monthly payments (Fixed/Flexible)
- ✅ View payment history with credit points
- ✅ Track chit completion status
- ✅ Gold purchase calculator
- ✅ Smart scheme recommendations
- ✅ View special offers
- ✅ AI-powered chatbot assistant
- ✅ Credit score & points tracking

---

## 🛠️ VS Code Recommended Extensions

Install these for the best experience:

```
Extension Pack for Java        — ms-java-pack
Spring Boot Extension Pack     — vmware.vscode-boot-dev-pack
Live Server                    — ritwickdey.LiveServer
REST Client                    — humao.rest-client
SQLite Viewer                  — qwtel.sqlite-viewer
```

---

## 📝 Notes

- The frontend communicates with the backend at `http://localhost:8080`
- CORS is enabled for all origins in development mode
- SQLite database file is stored in the `database/` folder
- All data persists across server restarts
- Open `database/goldchit.db` with SQLite Viewer extension to inspect data

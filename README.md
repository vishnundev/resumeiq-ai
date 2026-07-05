<p align="center">
  <img src="https://img.shields.io/badge/Spring%20Boot-3.4-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" />
  <img src="https://img.shields.io/badge/React-19-61DAFB?style=for-the-badge&logo=react&logoColor=black" />
  <img src="https://img.shields.io/badge/Gemini%20AI-Powered-4285F4?style=for-the-badge&logo=google&logoColor=white" />
  <img src="https://img.shields.io/badge/PostgreSQL-16-4169E1?style=for-the-badge&logo=postgresql&logoColor=white" />
  <img src="https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" />
</p>

# 🧠 ResumeIQ AI — Intelligent Resume Analyzer

> **AI-powered full-stack application** that analyzes, scores, and enhances resumes using Google Gemini AI — helping job seekers optimize for Applicant Tracking Systems (ATS) and ace their interviews.

---

## ✨ Features

| Feature | Description |
|---|---|
| 📄 **Resume Upload** | Upload PDF & DOCX resumes with drag-and-drop support |
| 🤖 **AI-Powered Analysis** | Deep resume analysis using Google Gemini AI |
| 📊 **ATS Scoring** | Get an ATS compatibility score with detailed breakdown |
| 💡 **Smart Enhancements** | AI-generated suggestions to improve your resume |
| 🎯 **Interview Prep** | AI-generated interview questions based on your resume |
| 📈 **Dashboard & Analytics** | Visual dashboard with charts and resume statistics |
| 📝 **PDF Report Generation** | Download detailed analysis reports as PDF |
| 🔐 **JWT Authentication** | Secure login/register with access & refresh tokens |
| 🔑 **Password Recovery** | Forgot password & reset password flow |
| 👤 **User Profiles** | Manage your account and view analysis history |
| 🛡️ **Admin Panel** | Admin dashboard to manage users and system stats |
| 📱 **Responsive Design** | Fully responsive UI that works on all devices |

---

## 🏗️ Tech Stack

### Backend
- **Java 21** + **Spring Boot 3.4**
- **Spring Security** — JWT-based authentication
- **Spring Data JPA** — PostgreSQL database
- **Spring WebFlux** — WebClient for Gemini API calls
- **Apache PDFBox** — PDF text extraction
- **Apache POI** — DOCX text extraction
- **OpenPDF** — PDF report generation
- **SpringDoc OpenAPI** — Swagger API documentation
- **Lombok** — Boilerplate reduction

### Frontend
- **React 19** + **Vite 8**
- **Tailwind CSS 4** — Utility-first styling
- **React Router 7** — Client-side routing
- **Axios** — HTTP client
- **Chart.js** — Data visualization
- **Lucide React** — Icon library
- **React Hook Form** — Form handling
- **React Hot Toast** — Toast notifications

### Infrastructure
- **PostgreSQL** — Relational database
- **Google Gemini AI** — AI model for resume analysis
- **Maven** — Backend build tool
- **npm** — Frontend package manager

---

## 📁 Project Structure

```
ResumeIQ AI/
├── backend/                    # Spring Boot Backend
│   ├── src/main/java/com/resumeiq/
│   │   ├── ai/                 # Gemini AI integration
│   │   ├── config/             # Security, CORS, Swagger config
│   │   ├── controller/         # REST API controllers
│   │   ├── dto/                # Data Transfer Objects
│   │   ├── entity/             # JPA entities
│   │   ├── exception/          # Custom exception handling
│   │   ├── mapper/             # Entity-DTO mappers
│   │   ├── pdf/                # PDF report generation
│   │   ├── repository/         # Spring Data repositories
│   │   ├── security/           # JWT filters & auth providers
│   │   └── service/            # Business logic services
│   ├── src/main/resources/
│   │   └── application.yml     # App configuration (uses env vars)
│   └── pom.xml
│
├── frontend/                   # React Frontend
│   ├── src/
│   │   ├── api/                # Axios API client
│   │   ├── components/         # Reusable UI components
│   │   ├── context/            # React context providers
│   │   ├── pages/              # Page components
│   │   ├── utils/              # Utility functions
│   │   ├── App.jsx             # App routes
│   │   └── main.jsx            # Entry point
│   ├── index.html
│   ├── vite.config.js
│   └── package.json
│
├── .env.example                # ⬅ Environment variable template
├── .gitignore
└── README.md
```

---

## 🚀 Getting Started

### Prerequisites

Make sure you have the following installed:

| Tool | Version | Download |
|---|---|---|
| **Java JDK** | 21+ | [Download](https://adoptium.net/) |
| **Maven** | 3.9+ | [Download](https://maven.apache.org/download.cgi) |
| **Node.js** | 18+ | [Download](https://nodejs.org/) |
| **PostgreSQL** | 14+ | [Download](https://www.postgresql.org/download/) |
| **Google Gemini API Key** | — | [Get API Key](https://aistudio.google.com/apikey) |

---

### 1️⃣ Clone the Repository

```bash
git clone https://github.com/vishnundev/resumeiq-ai.git
cd resumeiq-ai
```

### 2️⃣ Set Up the Database

```sql
-- Open psql or pgAdmin and run:
CREATE DATABASE resumeiq_db;
```

### 3️⃣ Configure Environment Variables

```bash
# Copy the example env file
cp .env.example .env

# Edit .env and fill in your values
```

**Required variables in `.env`:**

```env
DB_PASSWORD=your_postgres_password
JWT_SECRET=your_jwt_secret_key_min_256_bits
GEMINI_API_KEY=your_gemini_api_key
```

> 💡 **Tip:** Generate a strong JWT secret with: `openssl rand -base64 64`

### 4️⃣ Run the Backend

```bash
cd backend

# Load env variables (Linux/Mac)
export $(cat ../.env | xargs)

# Load env variables (Windows PowerShell)
Get-Content ..\.env | ForEach-Object {
  if ($_ -match '^\s*([^#][^=]+)=(.*)$') {
    [System.Environment]::SetEnvironmentVariable($matches[1].Trim(), $matches[2].Trim(), 'Process')
  }
}

# Build and run
./mvnw spring-boot:run
```

The backend will start on **http://localhost:8080**

### 5️⃣ Run the Frontend

```bash
cd frontend

# Install dependencies
npm install

# Start development server
npm run dev
```

The frontend will start on **http://localhost:5173**

### 6️⃣ Open the App

Navigate to **http://localhost:5173** in your browser and create an account to get started!

---

## 📡 API Documentation

Once the backend is running, access the interactive API docs:

| Resource | URL |
|---|---|
| **Swagger UI** | [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) |
| **OpenAPI Spec** | [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs) |

### Key API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/auth/register` | Register a new user |
| `POST` | `/api/auth/login` | Login & get JWT tokens |
| `POST` | `/api/auth/refresh` | Refresh access token |
| `POST` | `/api/resumes/upload` | Upload a resume (PDF/DOCX) |
| `POST` | `/api/resumes/{id}/analyze` | Analyze resume with AI |
| `POST` | `/api/resumes/{id}/enhance` | Get AI enhancement suggestions |
| `POST` | `/api/resumes/{id}/interview-prep` | Generate interview questions |
| `GET`  | `/api/resumes/{id}/report` | Download PDF analysis report |
| `GET`  | `/api/dashboard/stats` | Get user dashboard stats |

---

## 🔒 Security

This project follows security best practices:

- ✅ **No hardcoded secrets** — all sensitive values use environment variables
- ✅ **JWT authentication** with access & refresh token rotation
- ✅ **Password hashing** with BCrypt
- ✅ **CORS protection** with configurable allowed origins
- ✅ **`.gitignore`** excludes all `.env` files, build artifacts, and IDE files
- ✅ **`.env.example`** provided as a safe template (no real values)

> ⚠️ **Never commit your `.env` file.** It is already excluded via `.gitignore`.

---

## 🧪 Running Tests

```bash
# Backend tests
cd backend
./mvnw test

# Frontend lint
cd frontend
npm run lint
```

---

## 📸 Screenshots

> _Coming soon — screenshots of the landing page, dashboard, resume analysis, and admin panel._

---

## 🤝 Contributing

Contributions are welcome! Here's how:

1. **Fork** the repository
2. **Create** a feature branch (`git checkout -b feature/amazing-feature`)
3. **Commit** your changes (`git commit -m 'Add amazing feature'`)
4. **Push** to the branch (`git push origin feature/amazing-feature`)
5. **Open** a Pull Request

---

## 📄 License

This project is open source and available under the [MIT License](LICENSE).

---

## 👨‍💻 Author

**Vishnu N Dev**

- GitHub: [@vishnundev](https://github.com/vishnundev)

---

<p align="center">
  Made with ❤️ and ☕ — Powered by Google Gemini AI
</p>

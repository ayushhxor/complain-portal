Hostel Complaint Portal — DES Pune University
============================================

Two implementations live in this repo:

1. **New web stack** (React + Spring Boot) – ready for deployment and browser access.  
2. **Legacy desktop client** (Java Swing) – still available under `src/hostel` with `run.bat` for quick offline demos.

Both versions use an in-memory complaint store (data resets when the server/app restarts).

---

## Web Version (React + Spring Boot)

### Stack
- Backend: Java 17, Spring Boot (`backend/`)
- Frontend: React + Vite (`frontend/`)
- Storage: In-memory (shared singleton inside backend)

### Credentials
- Student portal: any Student ID/Name/Room with password `student`
- Admin dashboard: username `admin`, password `admin`

### Run Locally

#### 1. Backend
```bash
cd backend
mvn spring-boot:run
```
The API listens on `http://localhost:8080`.

#### 2. Frontend
```bash
cd frontend
npm install
npm run dev
```
Vite serves the React UI on `http://localhost:5173`. It talks to the backend via `VITE_API_BASE_URL` (defaults to `http://localhost:8080`). Set a different value by creating `.env`:
```bash
VITE_API_BASE_URL=https://your-backend-host
```

### Build for Deployment

Backend
```bash
cd backend
mvn clean package
# Resulting fat jar: target/hostel-backend-0.0.1-SNAPSHOT.jar
```
Deploy the JAR on any Java host (Render, Railway, AWS, etc.). The app exposes REST endpoints under `/api/**`.

Frontend
```bash
cd frontend
npm install
npm run build
```
Build output lands in `frontend/dist/`. Deploy the static files to Vercel/Netlify/S3/etc. Ensure the deployed frontend knows the backend URL via `VITE_API_BASE_URL` at build time or runtime environment injection.

### API Overview
- `POST /api/auth/student` – validates student login (password must be `student`), echoes back student info.
- `POST /api/auth/admin` – validates admin login (`admin` / `admin`).
- `GET /api/complaints?studentId=...` – student-specific complaints. Without `studentId`, returns all complaints (admin view).
- `POST /api/complaints` – create complaint (student session).
- `PATCH /api/complaints/{id}/status` – update status (admin actions).

All responses are JSON; timestamps use ISO-8601.

---

## Legacy Swing Client (Optional)

- Build/run via `run.bat` (Windows, requires JDK on PATH).
- UI and behaviour mirror the web version but run locally with Swing components.
- Data remains in-memory and resets when you close the app.

---

## Deployment Tips
- **Backend**: host the Spring Boot JAR; remember it stores complaints in RAM only. Add persistence later if required.
- **Frontend**: run `npm run build` and host the static bundle. Configure a production `VITE_API_BASE_URL` that points at your backend.
- **CORS**: backend allows all origins by default for simplicity. Lock this down before production.

Feel free to extend either version with a database, authentication tokens, or richer UI themes as needed.

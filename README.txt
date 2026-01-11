# KOI Moodle Chatbot – Fullstack Demo

This zip contains:

- `backend/` – Java Spring Boot API (chat endpoint, FAQ, MySQL logging)
- `frontend/` – React UI (your KOI chatbot interface) that calls the backend

## Prerequisites

### Backend
- Java 17 or later
- Maven
- MySQL running locally with a database named `koi_chatbot`

Create the database:

```sql
CREATE DATABASE koi_chatbot CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Then edit `backend/src/main/resources/application.properties` and set:

```properties
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD
```

Optionally, set an OpenAI API key (not required for the demo):

```properties
openai.api.key=sk-...
```

### Frontend
- Node.js (LTS)
- npm

## How to run

### 1. Start the backend (Spring Boot)

Open a terminal:

```bash
cd backend
mvn spring-boot:run
```

This will start the API on `http://localhost:8080`.

### 2. Start the frontend (React)

Open another terminal:

```bash
cd frontend
npm install      # only needed the first time
npm start
```

This will start the React dev server on `http://localhost:3000`.

The chatbot page will call the backend endpoint:

- `POST http://localhost:8080/api/chat`

and you can also manage FAQs via:

- `GET/POST http://localhost:8080/api/faqs`

## What is implemented (matches your project write‑up)

- **Backend:** Java + Spring Boot
  - REST API for chatbot messages (`/api/chat`)
  - FAQ management (`/api/faqs`)
  - Session + message logging in MySQL (`ChatSession`, `ChatMessage` tables)
- **Frontend:** React chatbot interface embedded-ready (for Moodle iframe)
  - Sends real messages to backend
  - Shows demo AI replies
- **NLP/AI:** Placeholder logic with a clear hook where OpenAI GPT API can be added later
- **Moodle Integration:** Frontend can be embedded in Moodle using an `<iframe>` that points to the React app.

You can now use this as your **Phase II prototype**: implementation, testing, and deployment demo.

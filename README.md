# Sync My World Cup 2026

Sync FIFA World Cup 2026 fixtures to Google Calendar based on your team selection.

## Stack

- **Frontend:** React 18, Vite, TypeScript, Tailwind CSS, Framer Motion
- **Backend:** Spring Boot 3.4, Java 17, Spring Security OAuth2
- **Database:** H2 (dev), PostgreSQL/Neon (prod)
- **Hosting:** Render (free tier monolith)

## Features

- Google OAuth login with Calendar access
- Select teams or sync all group-stage matches
- Dedicated **FIFA World Cup 2026** Google Calendar
- Hybrid fixture data (bundled JSON + daily remote refresh)
- Dark glassmorphism UI with animations on a single page

## Local development

### Prerequisites

- Java 17
- Node.js 20+ (optional if using Maven frontend plugin)
- Google Cloud OAuth credentials

### Google Cloud setup

1. Create a project in [Google Cloud Console](https://console.cloud.google.com/)
2. Enable **Google Calendar API**
3. Configure OAuth consent screen (External)
4. Create OAuth 2.0 Web client
5. Add redirect URI: `http://localhost:8080/login/oauth2/code/google`

### Environment variables

```bash
GOOGLE_CLIENT_ID=your-client-id
GOOGLE_CLIENT_SECRET=your-client-secret
ENCRYPTION_KEY=your-32-char-secret-key-here!!
```

### Run

```bash
# Build frontend + backend
mvn clean package -DskipTests

# Run
java -jar target/sync-my-worldcup-1.0.0.jar
```

Or for frontend hot reload during UI work:

```bash
cd frontend && npm install && npm run dev
# In another terminal, run Spring Boot on port 8080
mvn spring-boot:run
```

Open http://localhost:8080 (production build) or http://localhost:5173 (Vite dev with proxy).

## Deploy to Render

1. Push repo to GitHub
2. Create a **Web Service** from `render.yaml` or connect the repo manually
3. Set environment variables:
   - `GOOGLE_CLIENT_ID`
   - `GOOGLE_CLIENT_SECRET`
   - `DATABASE_URL` (Neon PostgreSQL connection string)
   - `ENCRYPTION_KEY` (32+ character secret)
   - `SPRING_PROFILES_ACTIVE=prod`
4. Add OAuth redirect URI: `https://<your-app>.onrender.com/login/oauth2/code/google`
5. Optional: add [UptimeRobot](https://uptimerobot.com) ping on `/api/health` every 14 minutes to reduce cold starts

## API

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/health` | Health check |
| GET | `/api/me` | Current user |
| GET | `/api/teams` | Team list |
| GET | `/api/fixtures?teams=...` | Filtered fixtures |
| POST | `/api/calendar/sync` | Sync to Google Calendar |

## License

MIT

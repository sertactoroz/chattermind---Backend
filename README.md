# ChatterMind Backend

Spring Boot API used by the ChatterMind frontend for authentication, companions,
chat, AI responses, exports, and text-to-speech.

## Local development

```bash
docker compose up --build
```

The API runs at `http://localhost:8080`.

## Production deployment

The repository includes a `render.yaml` Blueprint. Configure these secrets in
the backend service:

- `SPRING_DATASOURCE_URL`: JDBC URL, for example
  `jdbc:postgresql://host/database?sslmode=require`
- `DB_USERNAME`
- `DB_PASSWORD`
- `GROQ_API_KEY`
- `JWT_SECRET`
- `GOOGLE_CLIENT_ID`

Set `CORS_ALLOWED_ORIGINS` to the comma-separated frontend origins.

After deployment, set the frontend's `NEXT_PUBLIC_API_URL` to the public backend
origin, without a trailing slash, and redeploy the frontend.

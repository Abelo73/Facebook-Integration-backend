# Facebook Chat Backend

Spring Boot backend for relaying messages between the React Messenger-style UI and Facebook Graph API.

## Endpoints

- **POST `/api/messages`** — Accepts the Graph-compatible payload:
  ```json
  {
    "recipient": { "id": "<PSID>" },
    "message": { "text": "Hello" }
  }
  ```
  Forwards the request to `https://graph.facebook.com/v17.0/me/messages` with your page access token.

- **GET `/api/messages/latest-psid`** — Returns the latest PSID captured from incoming webhook messages or `"No PSID available"`.

- **GET `/webhook`** — Handles Facebook webhook verification (`hub.mode`, `hub.verify_token`, `hub.challenge`).

- **POST `/webhook`** — Receives incoming messages; stores the sender PSID for use by the frontend.

## Configuration

Set the following values either through environment variables or a `.env` file in the backend root:

- **`PAGE_ACCESS_TOKEN`** — Facebook page access token.
- **`MESSENGER_VERIFY_TOKEN`** — Token you configure in the Facebook app dashboard for webhook verification.
- **`PAGE_ID`** — Numeric ID of your Facebook page.
- **`GRAPH_BASE_URL`** *(optional)* — Defaults to `https://graph.facebook.com/v17.0` if omitted.

The backend loads `.env` automatically (via `spring-dotenv`), but environment variables take precedence. Missing values default to empty strings, so Facebook calls will fail fast with clear errors if secrets are not provided.

## Running locally

```bash
cd backend
./mvnw spring-boot:run
```

The backend listens on port `8080` by default. Ensure the React app points its API calls to the same port.

## Webhook setup

1. Expose the application (e.g., using `ngrok http 8080`).
2. In the Meta Developer portal, set the webhook URL to `https://<public-url>/webhook` and use `MESSENGER_VERIFY_TOKEN` as the verify token.
3. Subscribe to the `messages` and `messaging_postbacks` events.

Incoming messages will hit `POST /webhook`, updating the PSID cache consumed by the frontend.

# Admin AI Configuration and Recommendation Generation State

## Goal

Allow administrators to manage the DeepSeek connection at runtime while keeping the
configuration unavailable to ordinary users. Show a clear in-progress state from
recommendation submission until the generated result is returned.

## Scope

- Add an administrator-only AI configuration page under `/admin/ai-config`.
- Store a single active DeepSeek configuration in MySQL.
- Encrypt the stored API key with AES-GCM before it reaches the database.
- Display the complete API key only to an administrator on the configuration page.
- Apply saved configuration to the next recommendation request without an app restart.
- Add a non-persistent connection test that calls the configured provider with synthetic data.
- Add a recommendation-page loading overlay that prevents duplicate submissions.

## Access Control

The existing `AdminInterceptor` protects every `/admin/**` route, including AI
configuration list, save, and test routes. The admin navigation gains an AI
configuration entry. No ordinary-user navigation entry, controller route, mapper query,
or template model exposes the API key, base URL, model, timeout, or encrypted value.

## Data Model

Create `ai_provider_configs` with one active record:

- `id`: primary key.
- `provider_name`: provider label, initialized as `DEEPSEEK`.
- `api_key_encrypted`: AES-GCM ciphertext encoded as Base64.
- `base_url`: provider base URL.
- `model_name`: chat model.
- `timeout_seconds`: request timeout from 1 through 120 seconds.
- `updated_by`: administrator ID.
- `updated_at`: update timestamp.

The application reads the latest record on every recommendation generation. If there is
no database record, it continues to use the existing environment-based configuration.

## Encryption

The key used to encrypt configuration is supplied only by the
`AI_CONFIG_ENCRYPTION_KEY` environment variable. It is a Base64-encoded 256-bit AES
key. The application uses AES/GCM/NoPadding with a fresh 12-byte IV for every save,
stores the IV alongside the ciphertext, and never logs plaintext API keys.

Saving or displaying a database API key requires the encryption environment variable.
If it is absent or invalid, the administrator page reports a configuration error and
does not persist or reveal an API key. Environment-based DeepSeek fallback remains
available for deployments that have not enabled database configuration.

## Runtime Flow

1. The administrator saves a DeepSeek key, base URL, model, and timeout.
2. The service encrypts the API key and upserts the active record.
3. On recommendation generation, `DeepSeekDietRecommendationClient` asks an
   `AiProviderConfigService` for the current effective configuration.
4. The client decrypts only in memory, creates a request-local HTTP client with the
   configured URL and timeout, and calls DeepSeek.
5. Invalid responses, missing configuration, provider errors, or timeouts return an
   empty AI result and preserve the existing local-rule fallback.

## Administrator Page

The page shows editable fields for provider, complete API key, base URL, model, and
timeout. It has separate Save and Test Connection commands. The test request uses a
short synthetic prompt and does not create a recommendation record. Save and test
operations are recorded by the existing operation-log service without key values.

## Recommendation Loading State

The recommendation form attaches a submit handler. After client-side validity passes,
it disables the submit button and displays a full-page, accessible overlay with the
text `正在生成个性化饮食方案`. The overlay remains until the server returns the next
page. It prevents duplicate clicks but does not change server-side validation,
recommendation persistence, or fallback behavior.

## Tests

- AES-GCM encryption round-trip and failure with an invalid master key.
- AI configuration upsert and effective-config fallback to environment settings.
- Administrator-only controller access and no user-side route exposure.
- Client uses database configuration when present and uses local rules when unavailable.
- AI connection test does not create recommendation records.
- Recommendation page contains a disabled-submit loading state.

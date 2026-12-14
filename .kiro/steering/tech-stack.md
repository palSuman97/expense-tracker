# Project Rules & Tech Stack
- **Language & Framework:** Java 25, Spring Boot 4.2+, Maven.
- **Architecture:** Strict layered architecture (`controller` -> `service` -> `repository` -> `model`/`dto`). Never expose JPA entities directly in controllers; use Java `record` types for DTOs.
- **Dependency Injection:** Always use constructor injection (`private final` fields). Do not use `@Autowired` on fields.
- **Frontend:** Place a clean single-page UI (HTML + Tailwind CDN + Vanilla JS) in `src/main/resources/static/index.html` so the entire app builds into one executable JAR.
- **Testing:** Write JUnit 5 + MockMvc tests for every controller endpoint.
- **Spring AI:** Use `ChatClient` (built via `ChatClient.Builder`) and Structured Outputs (`.entity(YourRecord.class)`). Connect to Google Gemini via the OpenAI-compatible starter (`spring-ai-starter-model-openai`) pointed at `https://googleapis.com` using `gemini-2.5-flash` and `${GEMINI_API_KEY}`.

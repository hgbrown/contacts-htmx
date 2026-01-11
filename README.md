# Contacts HTMX

A Spring Boot 4 application demonstrating CRUD functionality for managing contacts using:
- **Kotlin** with coroutines
- **kotlinx.html** for server-side HTML rendering
- **HTMX** for dynamic page updates without full page reloads
- **Bootstrap 5** for styling
- **SQLite** for persistence

## Features

- Full CRUD operations for contacts (name, mobile number, email)
- Pagination support
- Real-time search as you type
- Validation with error display
- No full page reloads - HTMX handles partial updates

## Requirements

- Java 25+
- Gradle 9.2.1+

## Running the Application

### Development Mode

```bash
./gradlew bootRun --args='--spring.profiles.active=local'
```

The application will be available at http://localhost:8080

### Production Mode

```bash
./gradlew bootRun
```

## Running Tests

```bash
./gradlew test
```

## Project Structure

```
src/main/kotlin/dev/hbrown/contacts/
├── Application.kt                    # Main application class
├── contact/
│   ├── domain/                       # Entity and value objects
│   │   ├── Contact.kt
│   │   ├── ContactId.kt
│   │   └── ContactIdConverter.kt
│   ├── repository/                   # Data access layer
│   │   ├── ContactRepository.kt
│   │   ├── ContactJpaRepository.kt
│   │   └── ContactRepositoryImpl.kt
│   ├── usecase/                      # Business logic
│   │   ├── CreateContactUseCase.kt
│   │   ├── DeleteContactUseCase.kt
│   │   ├── GetContactUseCase.kt
│   │   ├── ListContactsUseCase.kt
│   │   ├── SearchContactsUseCase.kt
│   │   └── UpdateContactUseCase.kt
│   └── web/                          # Web layer
│       ├── ContactController.kt
│       ├── ContactFormRequest.kt
│       └── ContactViews.kt
├── home/
│   └── HomeController.kt
└── infrastructure/
    ├── actuator/
    │   └── VersionEndpoint.kt
    ├── coroutines/
    │   └── CoroutineConfig.kt
    ├── html/
    │   ├── HtmlRenderer.kt
    │   └── Layout.kt
    ├── logging/
    │   ├── ActionNameContextElement.kt
    │   ├── CoroutineLogger.kt
    │   └── CorrelationIdContextElement.kt
    ├── persistence/
    │   └── DataInitializer.kt
    └── web/
        └── JacksonConfig.kt
```

## API Endpoints

| Method | Path | Description |
|--------|------|-------------|
| GET | `/` | Redirects to `/contacts` |
| GET | `/contacts` | List all contacts (with pagination) |
| GET | `/contacts/search?q={query}` | Search contacts |
| GET | `/contacts/new` | Show create contact form |
| POST | `/contacts` | Create new contact |
| GET | `/contacts/{id}/edit` | Show edit contact form |
| PUT | `/contacts/{id}` | Update contact |
| DELETE | `/contacts/{id}` | Delete contact |
| GET | `/version` | Application version info |
| GET | `/health` | Health check |

## Configuration

### Database

The application uses SQLite with the following default locations:
- **Production**: `./data/contacts.db`
- **Local**: `./data/contacts-local.db`
- **Test**: `./data/contacts-test.db`

### Initial Data

When the database is empty, the application automatically loads 100 sample contacts.

## Technologies

- Spring Boot 4.0.1
- Kotlin 2.3.0
- Kotlin Coroutines 1.10.1
- kotlinx.html 0.12.0
- HTMX 2.0.4
- Bootstrap 5.3.3
- SQLite 3.49.1
- JPearl 2.0.0 (Entity ID generation)

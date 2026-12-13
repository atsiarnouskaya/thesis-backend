# Freedge – Backend

REST API for **Freedge**, a household food management app. It lets households share a fridge, track products and their expiry dates, add products by scanning receipts or barcodes, generate recipes with AI, and build shopping lists from purchase statistics.

Part of a bachelor's thesis project, which also includes a React Native (Expo) mobile/web client (`fridge-mobile`) and a Python OCR service (`python-service`).

## Features

- **Authentication:** registration and login with JWT (Spring Security), BCrypt password hashing and role-based access.
- **User profile:** avatar upload, changing username, email and password, language, colour theme and colour mode, and account deletion.
- **Households (shared fridges):** create and edit a household, invite people with a QR code or invite code, handle join requests (accept or reject), and list members with their roles.
- **Ingredients:** create, read, update and delete products, with photos, quantity, purchase and expiry dates, and notes. Products can be marked as *consumed* or *discarded*, filtered, and added in batches.
- **Barcode scanning:** decodes barcodes from images (ZXing, OpenCV) and looks up products in the **Open Food Facts** API.
- **Receipt OCR:** reads text from receipt photos with a choice of provider (**PaddleOCR** through the Python service, or **Google Gemini**). Shop-specific parsers handle Biedronka, Lidl, Kaufland, Auchan and POLOmarket receipts, and the products found can be added to a household.
- **AI recipes:** generates recipe proposals from the products in the fridge with Google Gemini, and saves recipes.
- **Shopping lists:** create, read, update and delete lists. Lists can also be generated automatically with a **logistic regression** model trained on purchase history.
- **Statistics:** product counts over time, a breakdown by status (consumed or wasted), and the intervals between purchases.
- **File storage:** images are stored in **MinIO** (S3-compatible).

## Tech stack

| Area | Technology |
|------|------------|
| Language / framework | Java 21, Spring Boot 4 (Web MVC, Security, Data JPA, Data MongoDB, Validation) |
| Databases | PostgreSQL (relational data, Flyway migrations), MongoDB (receipts and recipes) |
| Storage | MinIO |
| Auth | JWT (jjwt) |
| OCR / vision | PaddleOCR (Python service), Google Gemini (`google-genai`), Tess4J, OpenCV, ZXing |
| API docs | springdoc-openapi (Swagger UI) |
| Build | Maven, Lombok |

## Project structure

```
src/main/java/com/thesis/fridge/
├── auth/            # JWT, security config, register/login
├── userProfile/     # /me endpoints
├── household/       # households, invitations, join requests
├── ingredient/      # products, statistics
├── barcode/         # barcode image decoding
├── openfoodfacts/   # Open Food Facts client
├── receipt/         # OCR services + shop receipt parsers
├── recepies/        # AI recipe generation
├── shoppingList/    # shopping lists
├── algorithms/      # logistic regression model
├── AI/              # Gemini client
└── core/            # MinIO, QR codes, exception handling, utilities
src/main/resources/
├── application.yaml        # env-variable based config
├── application-local.yaml  # local development profile
└── db/migration/           # Flyway SQL migrations
```

## Requirements

- JDK 21
- PostgreSQL (default database `thesis-fridge` on port `5432`)
- MongoDB (port `27017`)
- MinIO (`http://127.0.0.1:9000`)
- *(optional)* Python OCR service on `http://localhost:8000`, when `OCR_PROVIDER=paddle`
- *(optional)* Google Gemini API key, for recipes and Gemini OCR
- Tesseract `tessdata` directory, configured as `spring.tesseract.datapath`

## Configuration

`application.yaml` reads these environment variables:

| Variable | Description |
|----------|-------------|
| `DB_URI` | JDBC URL, e.g. `jdbc:postgresql://localhost:5432/thesis-fridge` |
| `DB_USERNAME` / `DB_PASSWORD` | PostgreSQL credentials |
| `MONGO_URI` / `MONGO_DB` | MongoDB connection string and database name |
| `S3_USERNAME` / `S3_PASSWORD` / `S3_BUCKET` | MinIO credentials and bucket |
| `GEMINI_API_KEY` | Google Gemini API key |
| `OCR_PROVIDER` | `paddle` or `gemini` |

For local development you can use the `local` profile (`application-local.yaml`) instead.

## Running

```bash
# Windows
mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=local

# Linux / macOS
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

The API starts on **http://localhost:8080**. Flyway applies the database migrations automatically on startup.

To start the Python OCR service (from `../../python-service`):

```bash
pip install -r requirements.txt
uvicorn app:app --port 8000
```

## API overview

Interactive documentation: **http://localhost:8080/swagger-ui.html**

| Group | Main endpoints |
|-------|----------------|
| Auth | `POST /auth/register`, `POST /auth/login` |
| Profile | `GET/DELETE /me`, `PATCH /me/{username,email,password,language,color-mode,color-theme}`, `POST /uploadProfilePicture` |
| Households | `GET/POST /household`, `GET/PATCH /household/{id}`, `GET /household/{id}/members`, `POST /household/join`, `GET /household/join-requests/mine`, `GET /household/{id}/join-requests`, `POST /household/join-requests/{id}/accept\|reject`, `POST /household/regenerate-invitation/{id}` |
| Ingredients | `GET/POST /household/{hid}/ingredients`, `GET/PUT/DELETE …/{id}`, `POST …/batch`, `PATCH …/consume/{id}`, `PATCH …/discard/{id}`, `GET …/filtered`, `GET …/barcode/{code}`, `POST …/barcode/scan` |
| Receipts | `POST /process-receipt`, `POST /receipt-data/household/{hid}` |
| Recipes | `GET /household/{hid}/generate-recipes`, `POST …/recipe`, `GET …/recipes`, `GET …/all-recipes`, `GET …/recipe/{id}` |
| Shopping lists | `GET/POST /household/{hid}/shoppingLists`, `GET/PATCH/DELETE …/{id}`, `GET …/all-shopping-lists`, `POST …/generateUsingLogisticRegression`, `POST …/acceptGeneratedList` |
| Statistics | `GET /household/{hid}/statistics`, `…/status`, `…/inter-purchase` |
| Files | `POST/GET /file` |

All endpoints except `/auth/**` require the header `Authorization: Bearer <JWT>`.

## Tests

```bash
./mvnw test
```

# Cross-Application REST API Integration - Marketplace

## Team

- Student ID: 73500
- Partner Student ID: 72786

## Application Description

This project is an online marketplace web application built with Spring Boot. Each team member runs an independent application with its own database. The application manages its own local products and also retrieves external supplier products from the partner application's REST API through its backend. Both local and external products are displayed in the web interface with clear source labels.

## Deployed Applications

- My deployed application: https://cross-app-rest-integration.onrender.com (update if your Render URL differs)
- Partner deployed application: https://cross-application-rest-api-integration.onrender.com/
- Partner GitHub repository: (add partner's GitHub repository link)

## Cross-Integration

- Partner API consumed by this app (backend): https://cross-application-rest-api-integration.onrender.com/api/products
- Our API consumed by partner: https://cross-app-rest-integration.onrender.com/api/products (update if your Render URL differs)
- Both apps expose /api/products CRUD and consume the partner's /api/products from backend.

## Architecture

```mermaid
flowchart LR
    U1[User Browser] --> A[My Marketplace App\nSpring Boot]
    U2[Partner User Browser] --> B[Partner Marketplace App]

    A --> DB1[(My Database)]
    B --> DB2[(Partner Database)]

    A -->|Backend REST call\nGET /api/products| B
    B -->|Backend REST call\nGET /api/products| A

    A -->|Local + external products| U1
    B -->|Local + external products| U2
```

Communication happens through REST APIs only. No direct database access between applications.

## REST API Documentation

Base URL (local): `http://localhost:8080`

### Local endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/products` | Get all local products |
| GET | `/api/products/{id}` | Get local product by ID |
| POST | `/api/products` | Create local product |
| PUT | `/api/products/{id}` | Update local product |
| DELETE | `/api/products/{id}` | Delete local product |
| GET | `/api/products?name=Mouse` | Filter local products by name |
| GET | `/api/products/statistics` | Get local product statistics |
| GET | `/api/info` | Get application info |
| GET | `/api/external/products` | Get partner products via backend |

## Example Requests and JSON Responses

### GET /api/products

```bash
curl http://localhost:8080/api/products
```

```json
[
  {
    "id": 1,
    "name": "Wireless Mouse",
    "description": "Ergonomic wireless mouse with USB receiver",
    "price": 24.99,
    "category": "Electronics"
  }
]
```

### GET /api/products/{id}

```bash
curl http://localhost:8080/api/products/1
```

```json
{
  "id": 1,
  "name": "Wireless Mouse",
  "description": "Ergonomic wireless mouse with USB receiver",
  "price": 24.99,
  "category": "Electronics"
}
```

### POST /api/products

```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"USB Cable\",\"description\":\"USB-C cable 1m\",\"price\":9.99,\"category\":\"Electronics\"}"
```

Response: `201 Created` with created product JSON.

### PUT /api/products/{id}

```bash
curl -X PUT http://localhost:8080/api/products/1 \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"Wireless Mouse\",\"description\":\"Updated description\",\"price\":29.99,\"category\":\"Electronics\"}"
```

Response: `200 OK` with updated product JSON.

### DELETE /api/products/{id}

```bash
curl -X DELETE http://localhost:8080/api/products/1
```

Response: `204 No Content`

### GET /api/external/products

```bash
curl http://localhost:8080/api/external/products
```

Partner available:

```json
{
  "source": "partner",
  "available": true,
  "items": [
    {
      "id": 10,
      "name": "Partner Product",
      "description": "From partner app",
      "price": 15.0,
      "category": "External"
    }
  ],
  "message": "External products loaded successfully."
}
```

Partner unavailable:

```json
{
  "source": "partner",
  "available": false,
  "items": [],
  "message": "External supplier API is temporarily unavailable: ResourceAccessException"
}
```

## Running Locally

### Prerequisites

- Java 21
- Maven or included Maven Wrapper

### Run

```powershell
cd fittrack-lite
.\mvnw.cmd spring-boot:run
```

Open `http://localhost:8080`.

### Configure partner API

```powershell
$env:PARTNER_API_BASE_URL="https://partner-app.example.com"
$env:PARTNER_API_PRODUCTS_PATH="/api/products"
.\mvnw.cmd spring-boot:run
```

## Deployment

Root `Dockerfile` is included for Render/Railway/Koyeb deployment.

Environment variables:

- `PORT` - platform port
- `PARTNER_API_BASE_URL` - partner deployed URL
- `PARTNER_API_PRODUCTS_PATH` - partner products path (default `/api/products`)

## Screenshots

Add screenshots in `doc/` showing:

- local "Our products" section with data from your own database,
- "External supplier products" section with data retrieved from partner API,
- optional: external section when partner API is unavailable.

## Notes

- Each app uses its own database.
- No direct database access between applications.
- Partner data is fetched from backend.
- Local functionality continues when partner API is unavailable.

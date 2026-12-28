
# SearchHub — Product Catalog Search

A simple full-stack product search application built as part of CodeWalnut's Greenfield coding challenge.

The application allows users to search products by name, filter them by category, and browse results using pagination. It only displays active products.

## 1. Tech Stack

| Component | Technology |
|---|---|
| Backend | Java 21, Spring Boot 4 |
| Frontend | React, Vite, Bootstrap |
| Database | MongoDB 7 |
| Build Tools | Maven, npm |
| Testing | JUnit 5, Spring Boot Test |
| Local Database Setup | Docker Compose |

## 2. Features

- **Product search:** Search by product name using case-insensitive prefix matching.
- **Category filtering:** Filter products by TOOLS, OFFICE, or ELECTRONICS.
- **Active products only:** Inactive products are automatically excluded.
- **Server-side pagination:** Products are sorted and paginated in MongoDB rather than loading all records into the frontend.
- **Input validation:** Invalid category, page number, page size, or overly long search queries return HTTP 400.
- **Responsive interface:** A simple React interface with search, filters, product details, and pagination controls.
- **Debounced search:** Waits 300 milliseconds after typing before making a search request.
- **Request cancellation:** Prevents older search responses from replacing newer results.

## 3. Project Structure

```text
codewalnut-greenfield/
├── backend/
│   ├── src/main/java/com/shreyas/catalog/
│   │   ├── controller/
│   │   ├── service/
│   │   ├── repository/
│   │   ├── model/
│   │   ├── dto/
│   │   └── config/
│   ├── src/test/
│   └── pom.xml
├── frontend/
│   ├── src/
│   └── package.json
├── compose.yaml
└── README.md
```

The backend uses three main layers:

- **Controller:** Receives HTTP requests.
- **Service:** Validates input and handles search rules.
- **Repository:** Queries MongoDB using Spring Data MongoDB's `MongoTemplate`.

## 4. Setup and Running

### Prerequisites

Install the following:

- Java 21
- Node.js and npm
- Docker Desktop with Docker Compose
- Git

The commands below are for Windows PowerShell.

### Step 1 — Start MongoDB

From the project root:

```powershell
docker compose up -d
```

MongoDB runs locally on port `27017`.

### Step 2 — Start the backend

Open another terminal:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

The Spring Boot application runs at:

`http://localhost:8080`

On startup, the application inserts seven sample products if they do not already exist.

The MongoDB connection is configured in `backend/src/main/resources/application.properties`.

### Step 3 — Start the frontend

Open another terminal from the project root:

```powershell
cd frontend
npm install
npm run dev
```

Open the application at:

`http://localhost:5173`

Vite forwards `/api` requests to the Spring Boot backend running on port `8080`.

## 5. API

### Search Products

**Endpoint:**

```http
GET /api/products/search
```

**Supported parameters:**

| Parameter | Default | Description |
|---|---|---|
| `q` | Empty | Case-insensitive product name prefix |
| `category` | Empty | TOOLS, OFFICE, or ELECTRONICS |
| `page` | 0 | Zero-based page number |
| `size` | 20 | Number of results per page |

**Example:**

```http
GET /api/products/search?q=alpha&category=TOOLS&page=0&size=2
```

**Response:**

```json
{
  "items": [
    {
      "id": "FIX-001",
      "name": "Alpha Drill",
      "category": "TOOLS",
      "priceCents": 10000
    },
    {
      "id": "FIX-002",
      "name": "Alpha Drill",
      "category": "TOOLS",
      "priceCents": 12000
    }
  ],
  "page": 0,
  "size": 2,
  "total": 3,
  "totalPages": 2
}
```

The API returns only the fields needed by the frontend.

## 6. Sample Data

The application uses seven predefined products from the challenge specification.

These include duplicate product names, multiple categories, a hidden product, and a product with special characters in its name.

Six products are active, and one is inactive.

This small dataset is intended for functional testing rather than performance benchmarking.

## 7. Testing

### Backend Tests

With MongoDB running, execute:

```powershell
cd backend
.\mvnw.cmd clean test
```

The integration tests use a separate MongoDB database named `codewalnut_test`.

The tests cover:

1. Case-insensitive name-prefix searching and category filtering.
2. Exclusion of inactive products.
3. Literal treatment of special characters such as `+` and `.*`.
4. Pagination, ordering, total counts, and empty pages.
5. Rejection of invalid search parameters.

All five search integration tests passed during local verification.

### Frontend Verification

The following were manually verified in the browser:

- Products load correctly from the backend.
- Search and category filters return the expected results.
- Previous/Next pagination works.
- Changing search criteria resets the current page.
- Empty searches display an appropriate message.
- Rapid typing does not leave outdated results displayed.

To verify the frontend build:

```powershell
cd frontend
npm run build
```

Automated browser tests have not been implemented.

## 8. Design Decisions

### Server-side Pagination

Filtering, sorting, and pagination happen in MongoDB.

This avoids transferring the entire product collection to the backend or frontend.

Products are sorted by normalized name (`nameKey`) and then by ID to ensure consistent ordering, even when names are identical.

### Normalized Product Names

Each product stores a lowercase `nameKey` alongside its original name.

This makes case-insensitive prefix searching straightforward while preserving the original name for display.

User-provided search text is escaped before being used in a regular expression, ensuring special characters are treated literally.

### MongoDB Indexes

Two compound indexes were created for the main search patterns:

- `active`, `nameKey`, `_id`
- `active`, `category`, `nameKey`, `_id`

These are intended to support searches with and without category filters.

Index existence was verified locally. Performance improvements have not been benchmarked.

### MongoDB Query Verification

I used a separate `catalog_perf` database containing 10,000
synthetic products to examine query execution.

The diagnostic script is available at `scripts/explain-search.js`.

For a search using:
- Prefix: `alpha`
- Category: `TOOLS`
- Active products only
- Page size: 2

The following results were recorded using
MongoDB `explain("executionStats")`:

| Metric | Page Fetch | Count |
|---|---:|---:|
| Index entries examined | 2 | 572 |
| Documents examined | 2 | 0 |
| Execution time | 3 ms | 3 ms |
| Winning access method | IXSCAN | IXSCAN |

Both operations used the compound index
`idx_active_category_name_id`.

The page-fetch query examined only the two documents needed
for the requested page. The count operation examined more
index entries but did not need to fetch full documents.

These are results from a single local diagnostic run,
not production performance benchmarks. Larger datasets,
different filters, deeper pagination, and repeated measurements
would be needed for more comprehensive performance testing.

### Separate Backend Layers

Controllers handle requests, services handle validation, and repositories handle database queries.

This keeps responsibilities separate and makes the code easier to understand and test.

### Frontend Request Handling

The frontend uses a 300 ms debounce to avoid sending a request on every keystroke.

`AbortController` and request cleanup help prevent outdated requests from affecting the displayed results.

## 9. Limitations and Future Improvements

The implementation focuses on the revised four-hour assignment scope.

The following features were not included:

- Authentication and admin functionality, which were explicitly excluded from the revised requirements.
- A large product dataset or full performance benchmarking.
- Automated frontend/browser tests.
- Production deployment and monitoring.

Given more time, the next improvements would be to add automated end-to-end tests, test against a larger dataset, and inspect MongoDB query execution plans to evaluate index performance.

## 10. AI Assistance

AI assistance (ChatGPT) was used during development for:

- Planning the application structure.
- Understanding Spring Boot and MongoDB implementation choices.
- Implementing and reviewing application code.
- Troubleshooting Java configuration and MongoDB connection issues.
- Preparing test cases and identifying edge cases.
- Reviewing the design decisions and documentation.

The resulting application was run and checked locally using manual API tests, browser verification, and automated backend tests.

### Example of AI-Assisted Verification

While developing the MongoDB performance diagnostic,
the initial AI-suggested script assumed the `stages`
property of an explain result was always an array.

Running the script produced a runtime error.

I corrected the code to check `Array.isArray()` before
calling `.find()`, reran the diagnostic, and inspected
the resulting query plans and execution statistics.

This reinforced the importance of running and validating
AI-assisted code instead of assuming it works as provided.

## 11. Summary

The application implements the core requirements of the revised CodeWalnut Greenfield challenge: active-product search, category filtering, literal name-prefix matching, stable server-side pagination, a working React interface, and automated backend testing.

The emphasis was on delivering a working, understandable solution within the assigned scope rather than adding unnecessary functionality.

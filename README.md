# PetStore API Store Tests (Kotlin)

This project provides automated tests for the **Store** section of
the [Swagger Petstore API](https://petstore.swagger.io/#/store), implemented in Kotlin using REST-assured and TestNG.

---

## ⚠️ Known Limitations & Scope Clarification

Please note that the Swagger Petstore API is not fully stable or production-grade for automation purposes. During testing, several inconsistencies and limitations were observed:

- `status` fields accept arbitrary free text, even with spaces, despite expectations of strict enum values.
- Error messages often return incorrect or misleading status codes.
- Some documented response codes are unreachable or not implemented.
- Authorization is not enforced properly — endpoints may succeed without valid credentials.
- The **Pet** endpoints are largely unusable due to broken behavior and inconsistent payload handling.
- Swagger documentation does not accurately reflect actual API behavior or constraints.

Due to these issues, the scope of this tech task was intentionally limited to the **Store** endpoints. Other sections, such as Pet-related operations, were excluded to avoid unreliable test results and unnecessary complexity.

Some test cases revealed behavior that deviated from expected outcomes and would require further clarification or direct communication with developers and stakeholders.

The goal of this task was not exhaustive coverage, but rather to demonstrate:
- A clean and modular test structure
- Use of DTOs and reusable components
- Environment-based configuration
- A thoughtful approach to automation design

---

## Project Structure
# PetStore API Store Tests (Kotlin)

This project provides automated tests for the **Store** section of the [Swagger Petstore API](https://petstore.swagger.io/#/store), implemented in Kotlin using REST-assured and TestNG.

---

## Project Structure

```
PetStoreStoreTests/
├── src/
│   ├── main/
│   │   └── kotlin/
│   │       └── com/petstore/api/
│   │           ├── dto/             # Data classes for request/response payloads
│   │           ├── controller/       # API interaction layer
│   │           ├── enums/            # Enum definitions for pet metadata
│   │           ├── helper/           # Utility classes (e.g., time, type conversion)
│   │           └── PropertiesReader.kt  # Loads environment properties
│   └── test/
│       └── kotlin/
│           └── com/petstore/api/store/
│               ├── deleteOrder/      # Tests for deleting orders
│               ├── getOrder/         # Tests for retrieving orders
│               ├── inventory/        # Smoke tests for inventory endpoint
│               └── placeOrder/       # Tests for placing orders (includes negative tests)
├── resources/
│   └── environments/                 # Properties files per environment
│       ├── dev.properties
│       ├── stg.properties
│       └── uat.properties
├── .env                              # API keys
├── pom.xml                           # Maven build file
└── README.md                         # Project documentation
```


---

## Test Coverage

Test cases include:

- Create order with valid and invalid payloads
- Retrieve order by ID
- Delete order and verify deletion
- Check inventory status, just smoke checks
- Edge cases: missing fields, invalid types, unauthorized access

---

##  DTOs (Data Transfer Objects)

Used for clean serialization/deserialization of JSON payloads:

- `OrderDto`: Represents order structure
- `PetDto`: Represents pet structure
- `ErrorDto`: Captures error responses

All DTOs are Kotlin `data class`es with helper methods for JSON conversion using Gson.

---

## OOP Patterns Used

- **Strategy Pattern**: Environment configuration is loaded dynamically based on selected strategy (e.g., dev, stg, uat).
- **Utility Classes**: `TimeUtils`, `TypeUtils` provide reusable logic.

---

## Environment Configuration

Supports multiple environments via as each environment has a dedicated config file under `resources/environments/`:

```properties
api.baseUrl=https://petstore.swagger.io/v2
api.key=${API_KEY}
```

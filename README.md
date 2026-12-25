# Independent Makers Marketplace

Spring Boot REST API for independent seller profiles and their product listings.

## Requirements

- Java 17
- Maven Wrapper (included)
- PostgreSQL 13+ for normal/persistent runs

## Database setup

Create a PostgreSQL database:

```sql
CREATE DATABASE independent_makers_marketplace;
```

The default application settings connect to:

- URL: `jdbc:postgresql://localhost:5432/independent_makers_marketplace`
- Username: `postgres`
- Password: `postgres`

Override settings with environment variables:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/independent_makers_marketplace"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "your-password"
.\mvnw.cmd spring-boot:run
```

Hibernate uses `ddl-auto=update`, so entities and their tables are created or updated automatically. Records remain in PostgreSQL across application restarts. Verify persistence by creating a record, stopping the app, starting it again, and calling the corresponding `GET` endpoint.

For isolated automated tests, Maven uses the H2 configuration in `src/test/resources/application.properties`.

## Run

```powershell
.\mvnw.cmd spring-boot:run
```

The API runs at `http://localhost:8080`.

Run tests:

```powershell
.\mvnw.cmd test
```

## DTO decisions

Create and replace DTOs require the full editable state. Replace operations preserve IDs and timestamps rather than replacing entity identity.

Patch DTO fields are optional. A field with an explicit JSON `null` is treated as not supplied and preserves the existing value. A blank or invalid supplied value is rejected with `400`. For lists, explicit empty lists or lists containing only blank values are rejected. PUT requires the complete editable state, while PATCH changes only supplied fields.

All response bodies use DTO classes instead of entities. Listing responses include `sellerId` and `sellerShopName`; seller responses include `productCount` and never expose the entity-managed product collection.

## Endpoints

Base URLs:

- Profiles: `/api/profiles`
- Listings: `/api/listings`

### Seller profiles

Create:

```http
POST /api/profiles
Content-Type: application/json

{
  "shopName": "Clay Studio",
  "contactEmail": "clay@example.test",
  "shopDescription": "Makes ceramic kitchenware",
  "makerCategories": ["ceramics"]
}
```

List: `GET /api/profiles`  
Retrieve: `GET /api/profiles/{id}`  
Replace: `PUT /api/profiles/{id}`  
Patch: `PATCH /api/profiles/{id}`  
Tag search: `GET /api/profiles/search?tag=CERAMICS`

### Listings

Create:

```http
POST /api/listings
Content-Type: application/json

{
  "productName": "Glazed tea mug",
  "description": "Handmade blue stoneware mug",
  "categoryTags": ["drinkware"],
  "sellerId": 1
}
```

List: `GET /api/listings`  
Retrieve: `GET /api/listings/{id}`  
Replace: `PUT /api/listings/{id}`  
Patch: `PATCH /api/listings/{id}`  
Tag search: `GET /api/listings/search?tag=Drinkware`  
Owner search: `GET /api/listings/by-owner/{ownerId}`

Example PATCH that preserves fields omitted or explicitly null:

```http
PATCH /api/profiles/1
Content-Type: application/json

{
  "shopName": null,
  "shopDescription": "Wheel-thrown stoneware"
}
```

## Status and lookup behavior

- `200 OK`: successful retrieve, list, replace, patch, or search
- `201 Created`: successful create
- `400 Bad Request`: invalid or blank input, invalid email, empty lists, or missing search term
- `404 Not Found`: seller, listing, or requested owner does not exist
- `409 Conflict`: contact email already belongs to another seller (email comparison is case-insensitive)
- Search returns `[]` for a valid tag with no matches
- Tag matching ignores case and requires the complete tag; duplicate element matches return a record once
- Owner lookup verifies the seller first, then retrieves listings by the seller ID

## Verification checklist

- [ ] Create both a seller and a listing
- [ ] `GET /api/profiles` and `/api/listings` return DTO fields
- [ ] Retrieve both records by ID
- [ ] Replace both modules with `PUT`
- [ ] Patch one field and confirm omitted and explicit-null fields remain unchanged
- [ ] Search sellers and listings with mixed-case tags
- [ ] Search with a valid tag that has no matches
- [ ] Submit blank search and invalid create/patch inputs
- [ ] Retrieve a missing seller and listing
- [ ] Create a duplicate email with different capitalization
- [ ] List listings for an existing owner and owner ID `9999`
- [ ] Restart PostgreSQL-backed application and retrieve created records
- [ ] Run `mvnw.cmd test` and confirm 5 tests pass

A Postman collection is available in `postman/Independent-Makers-Marketplace.postman_collection.json`.

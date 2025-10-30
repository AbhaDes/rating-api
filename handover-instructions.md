#  Rating System API – Handover Guide

This document provides setup, configuration, and usage instructions for integrating and deploying the **Rating System API** built in Java and Spring Boot.

---

##  Project Overview

- Spring Boot, JPA, PostgreSQL
- JWT validation (Keycloak compatible)
- REST endpoints to add, update, delete, and fetch ratings
- Filters (NEWEST, OLDEST, HIGHEST, LOWEST)
- Pagination + Average rating calculation
- DTO-based communication, validation, and secure endpoints


---

This project uses environment variables for sensitive configuration.

Create a `.env` file in the project root based on the provided `.env.example`:

```env
DB_URL=jdbc:postgresql://localhost:5432/your-db
DB_USERNAME=your-db-username
DB_PASSWORD=your-db-password

JWT_PUBLIC_KEY_PATH=classpath:public.pem
```

---
## Security 
- All protected endpoints require a valid Bearer token 
- The token is validated using the RSA public key at JWT_PUBLIC_KEY_PATH
- You must provide a valid public.pem file


## API Endpoints 
|Method | Endpoint                | Description                        | AuthRequired|
|-------|-------------------------|------------------------------------|-------------|
|POST   |{assetId}/ratings        |Add a rating                        | required    |
|PUT    |{assetId}/ratings        |update rating                       | required    |
|DELETE |{assetId}/ratings        |Delete a rating                     | required    |
|GET    |{assetId}/ratings        |Get filtered ratings (with filters) | required    | 
|GET    |{assetId}/average-rating |Get average rating for an asset     | required    |


- Note: Filtering supports: NEWEST, OLDEST, HIGHEST, LOWEST 

## 👤 Author

Developed by **Abha Arvind Deshpande** as part of a Computer Science internship project.

-  B.S. Computer Science and minor in Mathemathics, San Francisco State University
-  abhadeshpande@email.com
-  GitHub: [github.com/abhadeshpande](https://github.com/AbhaDes)
-  LinkedIn: [linkedin.com/in/abhadeshpande](https://www.linkedin.com/in/abha-deshpande-2303b7224/) 

---

*This public version has been cleaned of any sensitive credentials. Please configure your own secrets in your environment or through Spring profiles as needed.*





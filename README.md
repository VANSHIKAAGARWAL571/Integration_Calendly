Integration Builder (Spring Boot – Calendly Example)
Overview

This project demonstrates a config-driven, generic integration framework built using Spring Boot.
It allows fetching user data from external SaaS applications without hardcoding APIs, using database-stored configurations.

As part of this assignment, Calendly is implemented as a proof of concept.

Key Features

Generic external API caller

Dynamic API configuration stored in database

No redeployment needed to add new integrations

Supports both single-object and list-based API responses

Swagger UI for testing

Temporary user storage

Defensive parsing & logging

Tech Stack

Java 17

Spring Boot 3.4.x

Spring Web

Spring Data JPA

H2 In-Memory Database

Springdoc OpenAPI (Swagger)

Project Structure
src/main/java/com/assignment/integration
├── IntegrationApplication.java
├── controller
│   └── IntegrationController.java
├── service
│   └── GenericApiService.java
├── entity
│   ├── ApiConfig.java
│   └── TempUser.java
├── repository
│   ├── ApiConfigRepository.java
│   └── TempUserRepository.java

How the Application Works (High Level)

API configuration (URL, method, auth token) is stored in the database

A generic service reads the configuration

The service dynamically calls the external API

Response is parsed safely (single or list)

User data is stored in a temporary table

Data can be verified via API or H2 console

How to Start the Application
Prerequisites

Java 17 installed

Maven Wrapper included (no Maven install required)

Start Command
.\mvnw spring-boot:run


Application starts on:

http://localhost:8081

Swagger UI

Swagger is used to test all APIs.

http://localhost:8081/swagger-ui/index.html

Step-by-Step Usage (Calendly Integration)
Step 1: Get Calendly API Token

Login to Calendly

Go to Integrations → API & Webhooks

Generate a Personal Access Token

Step 2: Save Integration Configuration

Endpoint

POST /integrations/config


Request Body

{
"name": "Calendly User",
"url": "https://api.calendly.com/users/me",
"httpMethod": "GET",
"authToken": "YOUR_CALENDLY_TOKEN"
}


What happens

Configuration is saved in API_CONFIG table

An id is returned

Step 3: Run the Integration

Endpoint

POST /integrations/run/{id}


Example:

POST /integrations/run/1


What happens

Config is fetched from DB

Calendly API is called dynamically

Response is parsed

User data is stored in TEMP_USERS

Step 4: Verify Stored Users (API)

Endpoint

GET /integrations/users


Returns:

[
{
"id": 1,
"externalId": "...",
"name": "...",
"email": "..."
}
]

Queries
SELECT * FROM API_CONFIG;
SELECT * FROM TEMP_USERS;

Calendly API Notes

/users/me → returns authenticated user (single object)

Response structure:

{
"resource": {
"uri": "...",
"name": "...",
"email": "..."
}
}


The service layer handles this structure defensively.

Why This Design

Keeps controller thin and generic

External system details are configuration-driven

Easily extendable to other SaaS apps (Dropbox, Slack, etc.)

Safe parsing for real-world API inconsistencies

Limitations (Intentional for Assignment)

H2 is in-memory (data resets on restart)

OAuth flow not implemented

Pagination not implemented (but supported structurally)

How to Extend

Add new SaaS by inserting API config

Support pagination using next_page

Add OAuth2 authentication

Encrypt tokens in DB

Move from H2 to PostgreSQL/MySQL

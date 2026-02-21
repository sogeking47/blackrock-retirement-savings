# BlackRock Hackathon -- Automated Retirement Savings Engine

## Overview

This project implements a production-grade REST API system for automated
retirement savings through expense-based micro-investments.

The system Parses expense transactions, Applies complex temporal
rules (Q, P, K periods), Computes investment grouping, Calculates NPS
and Index fund returns, Adjusts for inflation, Computes tax benefits
(NPS only), Exposes performance metrics, Is fully Dockerized

The application runs on **port 5477** as required.

------------------------------------------------------------------------

## Architecture

The application follows a clean layered architecture:

Controller Layer\
Service Layer\
Domain / DTO Layer

Core Engines: - Transaction Parsing Engine - Validation Engine -
Temporal Constraint Engine (Optimized Sweep-Line Algorithm) - Investment
Engine - Tax Engine - Performance Metrics Engine

------------------------------------------------------------------------

## Endpoints

Base URL:

http://localhost:5477/blackrock/challenge/v1

### 1. Parse Transactions

POST /transactions:parse

### 2. Validate Transactions

POST /transactions:validator

### 3. Apply Temporal Constraints

POST /transactions:filter

### 4. Calculate Returns -- NPS

POST /returns:nps

### 5. Calculate Returns -- Index Fund

POST /returns:index

### 6. Performance Metrics

GET /performance

------------------------------------------------------------------------

## Technology Stack

-   Java 21
-   Spring Boot 3.x
-   Spring Web
-   Spring Validation
-   Spring Actuator
-   SpringDoc OpenAPI
-   Maven
-   Docker

------------------------------------------------------------------------

## Build Instructions

### Clone Repository

git clone `<your-repo-url>`{=html} cd savings

### Build Application

mvn clean package

Jar will be generated inside: target/savings-0.0.1-SNAPSHOT.jar

### Run Without Docker

mvn spring-boot:run

Swagger UI: http://localhost:5477/swagger-ui/index.html

------------------------------------------------------------------------

## Docker Setup

### Build Docker Image

docker build -t blk-hacking-ind-tabish-quadri .

### Run Container

docker run -d -p 5477:5477 blk-hacking-ind-tabish-quadri

Swagger UI: http://localhost:5477/swagger-ui/index.html

------------------------------------------------------------------------

## Performance Characteristics

Time Complexity: O(n log n + q log q + p log p + k log n)

Supports up to: - 1,000,000 transactions - 1,000,000 period entries

------------------------------------------------------------------------

## Investment Logic

Future Value: A = P × (1 + r)\^t

Inflation Adjustment: Real = A / (1 + inflation)\^t

Years to retirement: t = 60 - age if age \>= 60 → 5 years

------------------------------------------------------------------------

## Author

Muhammad Tabish Quadri\
Mumbai, India

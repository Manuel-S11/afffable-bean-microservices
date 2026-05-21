Affable Bean – Microservices E-Commerce System
---
A distributed e-commerce backend system built using Spring Boot Microservices Architecture, demonstrating real-world concepts such as event-driven communication, service discovery, API gateway routing, distributed security, caching, and transactional consistency using Saga Pattern principles.

System Overview
---
Affable Bean is a microservices-based e-commerce platform composed of independently deployable services communicating via REST APIs and RabbitMQ messaging.

It is designed to simulate a real-world scalable system with separation of concerns, fault tolerance, and secure authentication.

Microservices Architecture
---
The system is composed of the following services:

Core Services
______________
Inventory Service
Manages product stock
Handles stock validation and updates

Order Service
Handles order creation and lifecycle
Coordinates with payment & inventory services

Payment Service
Processes payment transactions
Publishes payment success/failure events

Infrastructure Services
Eureka Server
Service discovery and registration
API Gateway
Central entry point for all requests
Request routing and filtering
Distributed Security Service
Central authentication system
JWT token generation & validation

Frontend
---
Affable Bean UI (Thymeleaf)
Server-side rendered frontend
Communicates via API Gateway

Backend Cor
---
Affable Bean Backend
Shared backend utilities / orchestration logic (if applicable in your system)

Tech Stack
---
Backend: Spring Boot, Spring MVC
Microservices: Spring Cloud, Eureka
Database: MySQL
ORM: Spring Data JPA
Messaging: RabbitMQ
Caching: Redis
Security: Spring Security, JWT Token Authentication
Frontend: Thymeleaf
Architecture: Microservices, Event-Driven Architecture

System Flow (High Level)
---
User logs in via Security Service
JWT token is generated and used for authentication
User places an order via UI → API Gateway
Order Service creates order and sends event
Inventory Service validates stock
Payment Service processes payment
Services communicate asynchronously using RabbitMQ
Final order status is updated based on event outcomes

Communication Style
---
Synchronous: REST APIs (Feign / Gateway routing)
Asynchronous: RabbitMQ event messaging
Service Discovery: Eureka Server

Security Features
---
JWT-based authentication
Centralized security service
Token validation via API Gateway

Key Features
____________
Microservices architecture
API Gateway routing
Service discovery with Eureka
Event-driven communication using RabbitMQ
Distributed transaction handling (Saga-style flow)
Redis caching for performance optimization
Secure authentication system (JWT)
Modular frontend using Thymeleaf
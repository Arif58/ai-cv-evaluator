# Application Screening – AI-Powered Evaluation System

## Overview
This project is an AI-based CV and project evaluation system built using Spring Boot (Java 21).
It leverages Gemini API for natural language understanding and evaluation, Qdrant as a vector database for semantic retrieval, Kafka for asynchronous job handling, and MongoDB as the main data store.

The system automatically:
- Extracts text from uploaded PDF files (CV & project reports)
- Generates embeddings and retrieves contextual data using Qdrant
- Sends structured prompts to Gemini for content evaluation
- Produces detailed and consistent JSON-based scoring and feedback
- Stores results asynchronously via job queue

## Design Choices
### 1. Gemini API
Chosen for its structured output capability and advanced reasoning power.
Each evaluation uses prompt chaining:
- CV evaluation → JSON with match rate & feedback
- Project evaluation → JSON with score & feedback
- Final synthesis → Summary paragraph

### 2. Qdrant
Used as a semantic retrieval layer for contextual information.
It stores vector embeddings of rubrics, job descriptions, and case studies, allowing Gemini to evaluate with richer context.

### 3. Kafka
Ensures that evaluations run asynchronously.
Each evaluation request creates a job in the Kafka topic (evaluation-jobs), allowing scalable and fault-tolerant processing.

### 4. MongoDB
Stores job metadata, uploaded files, and final evaluation results.
Schema-less design suits dynamic JSON structures returned by Gemini.

### 5. Docker Compose
Simplifies the development and deployment setup — all services (MongoDB, Kafka, Qdrant, Spring Boot) can be started with a single command.

## Tech Stack
| Component                 | Purpose                                                                              |
| ------------------------- | ------------------------------------------------------------------------------------ |
| **Spring Boot (Java 21)** | Backend framework for REST API and service orchestration                             |
| **Gemini API**            | Large Language Model for evaluating text content and generating structured responses |
| **Qdrant**                | Vector database for semantic similarity search and context retrieval                 |
| **Kafka**                 | Message queue for asynchronous job processing                                        |
| **MongoDB**               | Primary NoSQL database for job persistence                                           |
| **Docker Compose**        | Container orchestration for multi-service setup                                      |

## Usage
### Prerequisites
- Docker & Docker Compose installed 
- Gemini API Key (place in .env or pass directly in docker-compose.yml)

### How to Run
#### Build and start services
1. Run `docker-compose up -d --build`
2. Verify container `docker ps`

# Requirements Document

## Introduction

A RESTful backend API for managing a to-do list, built with Spring Boot (Java) and Maven, following a layered architecture (Controller, Service, Repository) using MySQL as the database via Spring Data JPA. The API supports creating, reading, updating, and deleting tasks.

## Glossary

- **Task**: A to-do item with an id, title, and status
- **Controller**: HTTP layer that handles incoming requests and outgoing responses
- **Service**: Business logic layer that processes operations on tasks
- **Repository**: Data access layer that communicates with the MySQL database via Spring Data JPA
- **API**: Application Programming Interface exposed over HTTP
- **JPA**: Java Persistence API used via Spring Data JPA for ORM
- **Maven**: Build and dependency management tool for the Java project

## Requirements

### Requirement 1: Task Data Model

**User Story:** As a developer, I want a well-defined task schema, so that data is consistently structured across the application.

#### Acceptance Criteria

1. THE Task SHALL have an integer field `id` that is auto-incremented and serves as the primary key
2. THE Task SHALL have a string field `title` that is required and non-empty
3. THE Task SHALL have a boolean field `status` representing completion state (default: false)

---

### Requirement 2: Create Task

**User Story:** As a user, I want to create a new task, so that I can track things I need to do.

#### Acceptance Criteria

1. WHEN a POST request is made to `/api/create`, THE Controller SHALL accept a JSON body containing `title` and optionally `status`
2. WHEN a valid task payload is received, THE Service SHALL delegate to the Repository to persist the task in MySQL
3. WHEN the task is successfully created, THE Controller SHALL return the created task with HTTP status 201
4. IF the `title` field is missing or empty, THEN THE Controller SHALL return an error response with HTTP status 400

---

### Requirement 3: Get All Tasks

**User Story:** As a user, I want to retrieve all tasks, so that I can see everything on my to-do list.

#### Acceptance Criteria

1. WHEN a GET request is made to `/api/getAllTasks`, THE Controller SHALL return a list of all tasks
2. WHEN no tasks exist, THE Controller SHALL return an empty array with HTTP status 200
3. THE Repository SHALL fetch all task records from the MySQL database

---

### Requirement 4: Get Task by ID

**User Story:** As a user, I want to retrieve a specific task by its ID, so that I can view its details.

#### Acceptance Criteria

1. WHEN a GET request is made to `/api/getTask/{id}`, THE Controller SHALL return the task matching the given id
2. IF no task with the given id exists, THEN THE Controller SHALL return an error response with HTTP status 404
3. THE Repository SHALL query the MySQL database for a task with the specified id

---

### Requirement 5: Update Task

**User Story:** As a user, I want to update an existing task, so that I can change its title or mark it complete.

#### Acceptance Criteria

1. WHEN a PUT request is made to `/api/update/{id}`, THE Controller SHALL accept a JSON body with updated `title` and/or `status` fields
2. WHEN a valid update payload is received, THE Service SHALL delegate to the Repository to update the task in MySQL
3. WHEN the task is successfully updated, THE Controller SHALL return the updated task with HTTP status 200
4. IF no task with the given id exists, THEN THE Controller SHALL return an error response with HTTP status 404

---

### Requirement 6: Delete Task

**User Story:** As a user, I want to delete a task, so that I can remove items I no longer need.

#### Acceptance Criteria

1. WHEN a DELETE request is made to `/api/delete/{id}`, THE Controller SHALL remove the task with the given id
2. WHEN the task is successfully deleted, THE Controller SHALL return a success message with HTTP status 200
3. IF no task with the given id exists, THEN THE Controller SHALL return an error response with HTTP status 404
4. THE Repository SHALL delete the task record from the MySQL database

---

### Requirement 7: Layered Architecture

**User Story:** As a developer, I want a clean separation of concerns, so that the codebase is maintainable and testable.

#### Acceptance Criteria

1. THE Controller SHALL only handle HTTP request/response logic and delegate business logic to the Service
2. THE Service SHALL contain all business logic and delegate data access to the Repository
3. THE Repository SHALL be the only layer that directly interacts with the MySQL database

---

### Requirement 8: Database Connection

**User Story:** As a developer, I want a reliable MySQL database connection, so that the application can persist and retrieve data.

#### Acceptance Criteria

1. THE Application SHALL connect to a MySQL database using configurable connection parameters (host, port, database name, username, password)
2. IF the database connection fails, THEN THE Application SHALL log the error and terminate startup
3. THE Application SHALL use Spring Data JPA as the ORM to interact with MySQL

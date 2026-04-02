# Design Document: Todo Backend

## Overview

A Spring Boot REST API for managing tasks, using a 3-layer architecture (Controller → Service → Repository) with MySQL via Spring Data JPA. Built with Java and Maven.

## Architecture

```
Client
  │
  ▼
TaskController  (REST layer - @RestController)
  │
  ▼
TaskService     (Business logic - @Service)
  │
  ▼
TaskRepository  (Data access - JpaRepository)
  │
  ▼
MySQL Database
```

## Components and Interfaces

### TaskController
- `POST   /api/create`        → createTask(@RequestBody TaskRequest)
- `GET    /api/getAllTasks`    → getAllTasks()
- `GET    /api/getTask/{id}`  → getTaskById(@PathVariable Integer id)
- `PUT    /api/update/{id}`   → updateTask(@PathVariable Integer id, @RequestBody TaskRequest)
- `DELETE /api/delete/{id}`   → deleteTask(@PathVariable Integer id)

### TaskService
- `createTask(TaskRequest)` → Task
- `getAllTasks()` → List<Task>
- `getTaskById(Integer id)` → Task
- `updateTask(Integer id, TaskRequest)` → Task
- `deleteTask(Integer id)` → void

### TaskRepository
- Extends `JpaRepository<Task, Integer>`
- No custom queries needed for basic CRUD

## Data Models

### Task Entity
```java
@Entity
@Table(name = "tasks")
public class Task {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private Boolean status = false;
}
```

### TaskRequest (DTO)
```java
public class TaskRequest {
    private String title;
    private Boolean status;
}
```

## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system — a formal statement about what the system should do.*

Property 1: Create then retrieve round-trip
*For any* valid task payload, creating a task and then fetching it by the returned id should return a task with the same title and status.
**Validates: Requirements 2.3, 4.1**

Property 2: Invalid title rejected
*For any* request where title is null or blank, the create endpoint should return HTTP 400.
**Validates: Requirements 2.4**

Property 3: Default status is false
*For any* task created without an explicit status field, the returned task should have status = false.
**Validates: Requirements 1.3**

Property 4: Get all reflects inserts
*For any* N tasks inserted, getAllTasks should return a list containing at least those N tasks.
**Validates: Requirements 3.1**

Property 5: Non-existent id returns 404
*For any* id that does not correspond to an existing task, GET/PUT/DELETE endpoints should return HTTP 404.
**Validates: Requirements 4.2, 5.4, 6.3**

Property 6: Update persists changes
*For any* existing task, updating its title or status and then fetching it should reflect the new values.
**Validates: Requirements 5.3**

Property 7: Delete removes task
*For any* existing task, deleting it and then fetching it by id should return HTTP 404.
**Validates: Requirements 6.1**

## Error Handling

- Missing/blank title → 400 Bad Request with message
- Task not found → 404 Not Found with message
- Use `@ControllerAdvice` with `@ExceptionHandler` for global error handling
- Custom `ResourceNotFoundException` for 404 cases

## Testing Strategy

### Unit Tests (JUnit 5 + Mockito)
- Test service layer with mocked repository
- Test validation logic
- Test exception scenarios

### Property-Based Tests (jqwik)
- Use [jqwik](https://jqwik.net/) for property-based testing in Java
- Minimum 100 tries per property
- Tag format: `@Label("Feature: todo-backend, Property N: <text>")`

### Integration Tests (Spring Boot Test + H2)
- Use H2 in-memory database for integration tests
- Test full request/response cycle via MockMvc

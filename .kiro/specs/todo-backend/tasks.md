# Implementation Plan: Todo Backend

## Tasks

- [x] 1. Initialize Spring Boot Maven project
  - Generate project with dependencies: Spring Web, Spring Data JPA, MySQL Driver, Validation
  - Set up `application.properties` with MySQL connection config
  - _Requirements: 8.1, 8.3_

- [ ] 2. Create Task entity and repository
  - [x] 2.1 Create `Task` entity class with `id`, `title`, `status` fields and JPA annotations
    - _Requirements: 1.1, 1.2, 1.3_
  - [x] 2.2 Create `TaskRepository` interface extending `JpaRepository<Task, Integer>`
    - _Requirements: 7.3, 8.3_

- [ ] 3. Create DTO and exception classes
  - [x] 3.1 Create `TaskRequest` DTO with `title` and `status` fields and `@NotBlank` on title
    - _Requirements: 1.2, 2.1_
  - [x] 3.2 Create `ResourceNotFoundException` (extends `RuntimeException`)
    - _Requirements: 4.2, 5.4, 6.3_
  - [x] 3.3 Create `GlobalExceptionHandler` with `@ControllerAdvice` handling 400 and 404 responses
    - _Requirements: 2.4, 4.2, 5.4, 6.3_

- [ ] 4. Implement TaskService
  - [x] 4.1 Implement `createTask`, `getAllTasks`, `getTaskById`, `updateTask`, `deleteTask` methods
    - _Requirements: 2.2, 3.3, 4.3, 5.2, 6.4, 7.2_
  - [x] 4.2 Write unit tests for TaskService using Mockito
    - Test all methods including not-found scenarios
    - _Requirements: 4.2, 5.4, 6.3_

- [ ] 5. Implement TaskController
  - [x] 5.1 Implement all 5 REST endpoints mapping to TaskService methods
    - _Requirements: 2.1, 2.3, 3.1, 4.1, 5.1, 5.3, 6.1, 6.2, 7.1_
  - [x] 5.2 Write property test: create then retrieve round-trip (Property 1)
    - **Property 1: Create then retrieve round-trip**
    - **Validates: Requirements 2.3, 4.1**
  - [x] 5.3 Write property test: invalid title returns 400 (Property 2)
    - **Property 2: Invalid title rejected**
    - **Validates: Requirements 2.4**
  - [x]* 5.4 Write property test: default status is false (Property 3)
    - **Property 3: Default status is false**
    - **Validates: Requirements 1.3**
  - [x]* 5.5 Write property test: get all reflects inserts (Property 4)
    - **Property 4: Get all reflects inserts**
    - **Validates: Requirements 3.1**
  - [x]* 5.6 Write property test: non-existent id returns 404 (Property 5)
    - **Property 5: Non-existent id returns 404**
    - **Validates: Requirements 4.2, 5.4, 6.3**
  - [x]* 5.7 Write property test: update persists changes (Property 6)
    - **Property 6: Update persists changes**
    - **Validates: Requirements 5.3**
  - [x]* 5.8 Write property test: delete removes task (Property 7)
    - **Property 7: Delete removes task**
    - **Validates: Requirements 6.1**

- [x] 6. Final checkpoint
  - Ensure all tests pass, ask the user if questions arise.

## Notes

- Tasks marked with `*` are optional and can be skipped for a faster MVP
- Use H2 in-memory DB for tests, MySQL for runtime
- jqwik is the property-based testing library

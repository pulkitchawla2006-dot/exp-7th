package com.todo.service;

import com.todo.dto.TaskRequest;
import com.todo.entity.Task;
import com.todo.exception.ResourceNotFoundException;
import com.todo.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    private Task task;
    private TaskRequest request;

    @BeforeEach
    void setUp() {
        task = new Task(1, "Test Task", false);
        request = new TaskRequest();
        request.setTitle("Test Task");
    }

    @Test
    void createTask_shouldReturnSavedTask() {
        when(taskRepository.save(any(Task.class))).thenReturn(task);
        Task result = taskService.createTask(request);
        assertThat(result.getTitle()).isEqualTo("Test Task");
        assertThat(result.getStatus()).isFalse();
    }

    @Test
    void createTask_defaultStatusIsFalse() {
        request.setStatus(null);
        when(taskRepository.save(any(Task.class))).thenReturn(task);
        Task result = taskService.createTask(request);
        assertThat(result.getStatus()).isFalse();
    }

    @Test
    void getAllTasks_shouldReturnList() {
        when(taskRepository.findAll()).thenReturn(List.of(task));
        List<Task> result = taskService.getAllTasks();
        assertThat(result).hasSize(1);
    }

    @Test
    void getTaskById_shouldReturnTask() {
        when(taskRepository.findById(1)).thenReturn(Optional.of(task));
        Task result = taskService.getTaskById(1);
        assertThat(result.getId()).isEqualTo(1);
    }

    @Test
    void getTaskById_notFound_shouldThrow() {
        when(taskRepository.findById(99)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> taskService.getTaskById(99))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void updateTask_shouldUpdateAndReturn() {
        TaskRequest updateReq = new TaskRequest();
        updateReq.setTitle("Updated");
        updateReq.setStatus(true);
        Task updated = new Task(1, "Updated", true);
        when(taskRepository.findById(1)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenReturn(updated);
        Task result = taskService.updateTask(1, updateReq);
        assertThat(result.getTitle()).isEqualTo("Updated");
        assertThat(result.getStatus()).isTrue();
    }

    @Test
    void updateTask_notFound_shouldThrow() {
        when(taskRepository.findById(99)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> taskService.updateTask(99, request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteTask_shouldCallDelete() {
        when(taskRepository.findById(1)).thenReturn(Optional.of(task));
        taskService.deleteTask(1);
        verify(taskRepository, times(1)).delete(task);
    }

    @Test
    void deleteTask_notFound_shouldThrow() {
        when(taskRepository.findById(99)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> taskService.deleteTask(99))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}

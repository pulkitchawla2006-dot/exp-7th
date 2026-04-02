package com.todo.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.todo.entity.Task;
import com.todo.repository.TaskRepository;
import net.jqwik.api.*;
import net.jqwik.api.constraints.*;
import net.jqwik.api.constraints.NotBlank;
import net.jqwik.api.constraints.StringLength;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TaskControllerPropertyTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    TaskRepository taskRepository;

    @Autowired
    ObjectMapper objectMapper;

    // Helper: create a task via API and return the created Task
    private Task createTaskViaApi(String title, Boolean status) throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("title", title);
        if (status != null) body.put("status", status);

        MvcResult result = mockMvc.perform(post("/api/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andReturn();

        return objectMapper.readValue(result.getResponse().getContentAsString(), Task.class);
    }

    // -----------------------------------------------------------------------
    // Property 1: Create then retrieve round-trip
    // Feature: todo-backend, Property 1: create then retrieve round-trip
    // -----------------------------------------------------------------------
    @Property(tries = 20)
    @Label("Feature: todo-backend, Property 1: create then retrieve round-trip")
    void createThenRetrieveRoundTrip(@ForAll @NotBlank @StringLength(min = 1, max = 100) String title,
                                     @ForAll boolean taskStatus) throws Exception {
        taskRepository.deleteAll();

        Task created = createTaskViaApi(title, taskStatus);

        MvcResult getResult = mockMvc.perform(get("/api/getTask/" + created.getId()))
                .andExpect(status().isOk())
                .andReturn();

        Task fetched = objectMapper.readValue(getResult.getResponse().getContentAsString(), Task.class);

        assertThat(fetched.getTitle()).isEqualTo(title);
        assertThat(fetched.getStatus()).isEqualTo(taskStatus);
    }

    // -----------------------------------------------------------------------
    // Property 3: Default status is false
    // Feature: todo-backend, Property 3: default status is false
    // -----------------------------------------------------------------------
    @Property(tries = 20)
    @Label("Feature: todo-backend, Property 3: default status is false")
    void defaultStatusIsFalse(@ForAll @NotBlank @StringLength(min = 1, max = 100) String title) throws Exception {
        taskRepository.deleteAll();

        Task created = createTaskViaApi(title, null);

        assertThat(created.getStatus()).isFalse();
    }

    // -----------------------------------------------------------------------
    // Property 4: Get all reflects inserts
    // Feature: todo-backend, Property 4: get all reflects inserts
    // -----------------------------------------------------------------------
    @Property(tries = 10)
    @Label("Feature: todo-backend, Property 4: get all reflects inserts")
    void getAllReflectsInserts(@ForAll @Size(min = 1, max = 5) List<@NotBlank @StringLength(min = 1, max = 50) String> titles) throws Exception {
        taskRepository.deleteAll();

        for (String title : titles) {
            createTaskViaApi(title, false);
        }

        MvcResult result = mockMvc.perform(get("/api/getAllTasks"))
                .andExpect(status().isOk())
                .andReturn();

        List<?> tasks = objectMapper.readValue(result.getResponse().getContentAsString(), List.class);
        assertThat(tasks).hasSizeGreaterThanOrEqualTo(titles.size());
    }

    // -----------------------------------------------------------------------
    // Property 5: Non-existent id returns 404
    // Feature: todo-backend, Property 5: non-existent id returns 404
    // -----------------------------------------------------------------------
    @Property(tries = 20)
    @Label("Feature: todo-backend, Property 5: non-existent id returns 404")
    void nonExistentIdReturns404(@ForAll @IntRange(min = 100000, max = 999999) int nonExistentId) throws Exception {
        taskRepository.deleteAll();

        mockMvc.perform(get("/api/getTask/" + nonExistentId))
                .andExpect(status().isNotFound());

        mockMvc.perform(put("/api/update/" + nonExistentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"x\"}"))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/delete/" + nonExistentId))
                .andExpect(status().isNotFound());
    }

    // -----------------------------------------------------------------------
    // Property 6: Update persists changes
    // Feature: todo-backend, Property 6: update persists changes
    // -----------------------------------------------------------------------
    @Property(tries = 20)
    @Label("Feature: todo-backend, Property 6: update persists changes")
    void updatePersistsChanges(@ForAll @NotBlank @StringLength(min = 1, max = 100) String original,
                               @ForAll @NotBlank @StringLength(min = 1, max = 100) String updated,
                               @ForAll boolean newStatus) throws Exception {
        taskRepository.deleteAll();

        Task created = createTaskViaApi(original, false);

        Map<String, Object> updateBody = Map.of("title", updated, "status", newStatus);
        mockMvc.perform(put("/api/update/" + created.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateBody)))
                .andExpect(status().isOk());

        MvcResult getResult = mockMvc.perform(get("/api/getTask/" + created.getId()))
                .andExpect(status().isOk())
                .andReturn();

        Task fetched = objectMapper.readValue(getResult.getResponse().getContentAsString(), Task.class);
        assertThat(fetched.getTitle()).isEqualTo(updated);
        assertThat(fetched.getStatus()).isEqualTo(newStatus);
    }

    // -----------------------------------------------------------------------
    // Property 7: Delete removes task
    // Feature: todo-backend, Property 7: delete removes task
    // -----------------------------------------------------------------------
    @Property(tries = 20)
    @Label("Feature: todo-backend, Property 7: delete removes task")
    void deleteRemovesTask(@ForAll @NotBlank @StringLength(min = 1, max = 100) String title) throws Exception {
        taskRepository.deleteAll();

        Task created = createTaskViaApi(title, false);

        mockMvc.perform(delete("/api/delete/" + created.getId()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/getTask/" + created.getId()))
                .andExpect(status().isNotFound());
    }
}

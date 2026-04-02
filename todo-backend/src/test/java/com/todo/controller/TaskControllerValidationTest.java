package com.todo.controller;

import net.jqwik.api.*;
import net.jqwik.api.constraints.Whitespace;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TaskControllerValidationTest {

    @Autowired
    MockMvc mockMvc;

    // -----------------------------------------------------------------------
    // Property 2: Invalid title rejected
    // Feature: todo-backend, Property 2: invalid title rejected
    // -----------------------------------------------------------------------
    @Property(tries = 50)
    @Label("Feature: todo-backend, Property 2: invalid title rejected")
    void blankTitleReturns400(@ForAll @Whitespace String blankTitle) throws Exception {
        String body = "{\"title\":\"" + blankTitle + "\"}";
        mockMvc.perform(post("/api/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Property(tries = 10)
    @Label("Feature: todo-backend, Property 2: null title rejected")
    void nullTitleReturns400() throws Exception {
        mockMvc.perform(post("/api/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }
}

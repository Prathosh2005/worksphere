package com.worksphere.user.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.worksphere.common.enums.Role;
import com.worksphere.user.dto.CreateUserRequest;
import com.worksphere.user.dto.UpdateUserRequest;
import com.worksphere.user.dto.UserResponse;
import com.worksphere.user.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false) // Bypass security filters for isolated controller testing
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    @MockBean
    private com.worksphere.security.filter.JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockBean
    private org.springframework.security.core.userdetails.UserDetailsService userDetailsService;

    @Test
    void testCreateUser_Success() throws Exception {
        CreateUserRequest request = CreateUserRequest.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john@example.com")
                .password("Password123!")
                .role(Role.EMPLOYEE)
                .build();

        UserResponse response = UserResponse.builder()
                .id(100L)
                .firstName("John")
                .lastName("Doe")
                .email("john@example.com")
                .role(Role.EMPLOYEE)
                .companyId(1L)
                .enabled(true)
                .accountNonLocked(true)
                .build();

        when(userService.createUser(eq(1L), any(CreateUserRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("User created successfully"))
                .andExpect(jsonPath("$.data.id").value(100))
                .andExpect(jsonPath("$.data.email").value("john@example.com"));
    }

    @Test
    void testCreateUser_ValidationFailure() throws Exception {
        // Missing email and invalid password length
        CreateUserRequest request = CreateUserRequest.builder()
                .firstName("John")
                .lastName("Doe")
                .password("short")
                .role(Role.EMPLOYEE)
                .build();

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").doesNotExist()) // Our GlobalExceptionHandler ErrorResponse format
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void testGetUserById_Success() throws Exception {
        UserResponse response = UserResponse.builder()
                .id(100L)
                .firstName("John")
                .lastName("Doe")
                .email("john@example.com")
                .role(Role.EMPLOYEE)
                .companyId(1L)
                .enabled(true)
                .accountNonLocked(true)
                .build();

        when(userService.getUserById(1L, 100L)).thenReturn(response);

        mockMvc.perform(get("/api/users/100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(100));
    }

    @Test
    void testGetAllUsers_Success() throws Exception {
        UserResponse response = UserResponse.builder()
                .id(100L)
                .firstName("John")
                .lastName("Doe")
                .email("john@example.com")
                .role(Role.EMPLOYEE)
                .build();

        when(userService.getAllUsers(1L)).thenReturn(List.of(response));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].id").value(100));
    }

    @Test
    void testUpdateUser_Success() throws Exception {
        UpdateUserRequest request = UpdateUserRequest.builder()
                .firstName("Jane")
                .lastName("Doe")
                .enabled(false)
                .accountNonLocked(true)
                .build();

        UserResponse response = UserResponse.builder()
                .id(100L)
                .firstName("Jane")
                .lastName("Doe")
                .email("john@example.com") // immutable email
                .role(Role.EMPLOYEE)
                .enabled(false)
                .accountNonLocked(true)
                .build();

        when(userService.updateUser(eq(1L), eq(100L), any(UpdateUserRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/users/100")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.firstName").value("Jane"))
                .andExpect(jsonPath("$.data.enabled").value(false));
    }
}

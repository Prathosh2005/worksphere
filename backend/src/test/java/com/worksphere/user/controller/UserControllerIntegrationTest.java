package com.worksphere.user.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.worksphere.user.dto.CreateUserRequest;
import com.worksphere.user.dto.UpdateUserRequest;
import com.worksphere.user.entity.User;
import com.worksphere.company.entity.Company;
import com.worksphere.company.repository.CompanyRepository;
import com.worksphere.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import com.worksphere.common.enums.Role;

@SpringBootTest
@AutoConfigureMockMvc
public class UserControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Company testCompany;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("SET REFERENTIAL_INTEGRITY FALSE");
        jdbcTemplate.execute("TRUNCATE TABLE users RESTART IDENTITY");
        jdbcTemplate.execute("TRUNCATE TABLE companies RESTART IDENTITY");
        jdbcTemplate.execute("SET REFERENTIAL_INTEGRITY TRUE");
        
        testCompany = Company.builder()
                .name("Test Company")
                .domain("worksphere.com")
                .active(true)
                .build();
        // Since UserController hardcodes companyId 1L, we need to force id to 1L or let UserController fetch the first company?
        // Wait, UserController hardcodes 1L! If we just save, the id might not be 1.
        testCompany = companyRepository.save(testCompany);
    }

    @Test
    @WithMockUser
    void testCreateUser() throws Exception {
        CreateUserRequest createDto = new CreateUserRequest();
        createDto.setEmail("test@worksphere.com");
        createDto.setPassword("Password123!");
        createDto.setFirstName("Test");
        createDto.setLastName("User");
        createDto.setRole(Role.EMPLOYEE);

        ResultActions response = mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDto)));

        response.andExpect(status().isCreated())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message", is("User created successfully")))
                .andExpect(jsonPath("$.data.email", is("test@worksphere.com")))
                .andExpect(jsonPath("$.data.firstName", is("Test")))
                .andExpect(jsonPath("$.data.lastName", is("User")))
                .andExpect(jsonPath("$.data.password").doesNotExist());
    }

    @Test
    @WithMockUser
    void testGetUserById() throws Exception {
        User user = User.builder()
                .email("test2@worksphere.com")
                .password("encodedPassword")
                .firstName("Test2")
                .lastName("User2")
                .role(Role.EMPLOYEE)
                .company(testCompany)
                .build();
        userRepository.save(user);

        ResultActions response = mockMvc.perform(get("/api/users/{id}", user.getId()));

        response.andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message", is("User fetched successfully")))
                .andExpect(jsonPath("$.data.email", is("test2@worksphere.com")))
                .andExpect(jsonPath("$.data.id", is(user.getId().intValue())));
    }

    @Test
    @WithMockUser
    void testGetAllUsers() throws Exception {
        User user1 = User.builder()
                .email("user1@worksphere.com")
                .password("encodedPassword")
                .firstName("First1")
                .lastName("Last1")
                .role(Role.EMPLOYEE)
                .company(testCompany)
                .build();
        User user2 = User.builder()
                .email("user2@worksphere.com")
                .password("encodedPassword")
                .firstName("First2")
                .lastName("Last2")
                .role(Role.EMPLOYEE)
                .company(testCompany)
                .build();
        userRepository.saveAll(List.of(user1, user2));

        ResultActions response = mockMvc.perform(get("/api/users"));

        response.andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message", is("Users fetched successfully")))
                .andExpect(jsonPath("$.data", hasSize(2)));
    }

    @Test
    @WithMockUser
    void testUpdateUser() throws Exception {
        User user = User.builder()
                .email("update@worksphere.com")
                .password("encodedPassword")
                .firstName("Original")
                .lastName("User")
                .role(Role.EMPLOYEE)
                .company(testCompany)
                .build();
        userRepository.save(user);

        UpdateUserRequest updateDto = new UpdateUserRequest();
        updateDto.setFirstName("Updated");
        updateDto.setLastName("User");
        updateDto.setEnabled(true);
        updateDto.setAccountNonLocked(true);

        ResultActions response = mockMvc.perform(put("/api/users/{id}", user.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDto)));

        response.andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message", is("User updated successfully")))
                .andExpect(jsonPath("$.data.firstName", is("Updated")))
                .andExpect(jsonPath("$.data.lastName", is("User")));
    }

    @Test
    @WithMockUser
    void testValidationFailure() throws Exception {
        CreateUserRequest createDto = new CreateUserRequest();
        // Missing required fields

        ResultActions response = mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDto)));

        response.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("Bad Request")));
    }
}

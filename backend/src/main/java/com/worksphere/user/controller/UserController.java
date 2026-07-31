package com.worksphere.user.controller;

import com.worksphere.common.dto.ApiResponse;
import com.worksphere.common.enums.Role;
import com.worksphere.security.user.CustomUserDetails;
import com.worksphere.user.dto.CreateUserRequest;
import com.worksphere.user.dto.UpdateUserRequest;
import com.worksphere.user.dto.UserResponse;
import com.worksphere.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "Create a new user within the company")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "User created successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation error", content = @Content)
    })
    @PostMapping
    public ResponseEntity<ApiResponse<UserResponse>> createUser(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody CreateUserRequest request) {
        
        // Temporarily default to 1L for companyId if userDetails is null (e.g. during simple tests without auth setup)
        Long companyId = userDetails != null ? userDetails.getCompanyId() : 1L;
        
        UserResponse response = userService.createUser(companyId, request);
        return new ResponseEntity<>(ApiResponse.<UserResponse>builder()
                .success(true)
                .message("User created successfully")
                .data(response)
                .build(), HttpStatus.CREATED);
    }

    @Operation(summary = "Get user by ID within the company")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "User fetched successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "User not found", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long id) {
        
        Long companyId = userDetails != null ? userDetails.getCompanyId() : 1L;
        
        UserResponse response = userService.getUserById(companyId, id);
        return ResponseEntity.ok(ApiResponse.<UserResponse>builder()
                .success(true)
                .message("User fetched successfully")
                .data(response)
                .build());
    }

    @Operation(summary = "Get all users for the company")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Users fetched successfully")
    })
    @GetMapping
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        Long companyId = userDetails != null ? userDetails.getCompanyId() : 1L;
        
        List<UserResponse> responses = userService.getAllUsers(companyId);
        return ResponseEntity.ok(ApiResponse.<List<UserResponse>>builder()
                .success(true)
                .message("Users fetched successfully")
                .data(responses)
                .build());
    }

    @Operation(summary = "Update user details")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "User updated successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation error", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "User not found", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request) {
        
        Long companyId = userDetails != null ? userDetails.getCompanyId() : 1L;
        
        UserResponse response = userService.updateUser(companyId, id, request);
        return ResponseEntity.ok(ApiResponse.<UserResponse>builder()
                .success(true)
                .message("User updated successfully")
                .data(response)
                .build());
    }

    @Operation(summary = "Get all managers in the company")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Managers fetched successfully")
    })
    @GetMapping("/managers")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getManagers(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        Long companyId = userDetails != null ? userDetails.getCompanyId() : 1L;
        
        List<UserResponse> responses = userService.getUsersByRole(companyId, Role.MANAGER);
        return ResponseEntity.ok(ApiResponse.<List<UserResponse>>builder()
                .success(true)
                .message("Managers fetched successfully")
                .data(responses)
                .build());
    }

    @Operation(summary = "Get all employees in the company")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Employees fetched successfully")
    })
    @GetMapping("/employees")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getEmployees(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        Long companyId = userDetails != null ? userDetails.getCompanyId() : 1L;
        
        List<UserResponse> responses = userService.getUsersByRole(companyId, Role.EMPLOYEE);
        return ResponseEntity.ok(ApiResponse.<List<UserResponse>>builder()
                .success(true)
                .message("Employees fetched successfully")
                .data(responses)
                .build());
    }
}

package com.worksphere.company.controller;

import com.worksphere.common.dto.ApiResponse;
import com.worksphere.company.dto.CompanyDto;
import com.worksphere.company.dto.CompanyRequest;
import com.worksphere.company.service.CompanyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/companies")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;

    @Operation(summary = "Create a new company")
    @PostMapping
    public ResponseEntity<ApiResponse<CompanyDto>> createCompany(@Valid @RequestBody CompanyRequest request) {
        CompanyDto createdCompany = companyService.createCompany(request);
        return new ResponseEntity<>(ApiResponse.<CompanyDto>builder()
                .success(true)
                .message("Company created successfully")
                .data(createdCompany)
                .build(), HttpStatus.CREATED);
    }

    @Operation(summary = "Get company by ID")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CompanyDto>> getCompanyById(@PathVariable Long id) {
        CompanyDto company = companyService.getCompanyById(id);
        return ResponseEntity.ok(ApiResponse.<CompanyDto>builder()
                .success(true)
                .message("Company fetched successfully")
                .data(company)
                .build());
    }

    @Operation(summary = "Get all companies")
    @GetMapping
    public ResponseEntity<ApiResponse<List<CompanyDto>>> getAllCompanies() {
        List<CompanyDto> companies = companyService.getAllCompanies();
        return ResponseEntity.ok(ApiResponse.<List<CompanyDto>>builder()
                .success(true)
                .message("Companies fetched successfully")
                .data(companies)
                .build());
    }

    @Operation(summary = "Update company by ID")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CompanyDto>> updateCompany(
            @PathVariable Long id,
            @Valid @RequestBody CompanyRequest request) {
        CompanyDto updatedCompany = companyService.updateCompany(id, request);
        return ResponseEntity.ok(ApiResponse.<CompanyDto>builder()
                .success(true)
                .message("Company updated successfully")
                .data(updatedCompany)
                .build());
    }

    @Operation(summary = "Delete company by ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCompany(@PathVariable Long id) {
        companyService.deleteCompany(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Company deleted successfully")
                .build());
    }
}

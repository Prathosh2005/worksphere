package com.worksphere.company.service;

import com.worksphere.common.exception.ResourceNotFoundException;
import com.worksphere.company.dto.CompanyDto;
import com.worksphere.company.dto.CompanyRequest;
import com.worksphere.company.entity.Company;
import com.worksphere.company.mapper.CompanyMapper;
import com.worksphere.company.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final CompanyMapper companyMapper;

    @Transactional
    public CompanyDto createCompany(CompanyRequest request) {
        log.info("Creating new company with domain: {}", request.getDomain());
        
        if (companyRepository.existsByDomain(request.getDomain())) {
            throw new IllegalArgumentException("Company domain already exists: " + request.getDomain());
        }

        Company company = companyMapper.toEntity(request);
        Company savedCompany = companyRepository.save(company);
        
        log.info("Successfully created company with ID: {}", savedCompany.getId());
        return companyMapper.toDto(savedCompany);
    }

    @Transactional(readOnly = true)
    public CompanyDto getCompanyById(Long id) {
        log.debug("Fetching company by ID: {}", id);
        Company company = findCompanyEntityById(id);
        return companyMapper.toDto(company);
    }

    @Transactional(readOnly = true)
    public List<CompanyDto> getAllCompanies() {
        log.debug("Fetching all companies");
        return companyRepository.findAll()
                .stream()
                .map(companyMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public CompanyDto updateCompany(Long id, CompanyRequest request) {
        log.info("Updating company with ID: {}", id);
        
        Company company = findCompanyEntityById(id);

        if (!company.getDomain().equals(request.getDomain()) && 
            companyRepository.existsByDomain(request.getDomain())) {
            throw new IllegalArgumentException("Company domain already exists: " + request.getDomain());
        }

        companyMapper.updateEntityFromRequest(request, company);
        Company updatedCompany = companyRepository.save(company);
        
        log.info("Successfully updated company with ID: {}", updatedCompany.getId());
        return companyMapper.toDto(updatedCompany);
    }

    @Transactional
    public void deleteCompany(Long id) {
        log.info("Deleting company with ID: {}", id);
        Company company = findCompanyEntityById(id);
        companyRepository.delete(company);
        log.info("Successfully deleted company with ID: {}", id);
    }

    private Company findCompanyEntityById(Long id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company", "id", id));
    }
}

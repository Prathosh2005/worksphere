package com.worksphere.user.service;

import com.worksphere.common.enums.Role;
import com.worksphere.common.exception.ResourceNotFoundException;
import com.worksphere.company.entity.Company;
import com.worksphere.company.repository.CompanyRepository;
import com.worksphere.user.dto.CreateUserRequest;
import com.worksphere.user.dto.UpdateUserRequest;
import com.worksphere.user.dto.UserResponse;
import com.worksphere.user.entity.User;
import com.worksphere.user.mapper.UserMapper;
import com.worksphere.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponse createUser(Long companyId, CreateUserRequest request) {
        log.info("Creating new user with email: {} for company ID: {}", request.getEmail(), companyId);

        if (userRepository.existsByCompanyIdAndEmail(companyId, request.getEmail())) {
            throw new IllegalArgumentException("Email already exists in this company: " + request.getEmail());
        }

        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company", "id", companyId));

        User user = userMapper.toEntity(request);
        user.setCompany(company);
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        if (request.getManagerId() != null) {
            user.setManager(findUserEntityByIdAndCompanyId(companyId, request.getManagerId()));
        }

        User savedUser = userRepository.save(user);
        log.info("Successfully created user with ID: {}", savedUser.getId());
        
        return userMapper.toDto(savedUser);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long companyId, Long userId) {
        log.debug("Fetching user ID: {} for company ID: {}", userId, companyId);
        User user = findUserEntityByIdAndCompanyId(companyId, userId);
        return userMapper.toDto(user);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers(Long companyId) {
        log.debug("Fetching all users for company ID: {}", companyId);
        return userRepository.findAllByCompanyId(companyId)
                .stream()
                .map(userMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public UserResponse updateUser(Long companyId, Long userId, UpdateUserRequest request) {
        log.info("Updating user ID: {} for company ID: {}", userId, companyId);
        
        User user = findUserEntityByIdAndCompanyId(companyId, userId);

        // Resolve new manager if it changed
        if (request.getManagerId() != null && 
           (user.getManager() == null || !user.getManager().getId().equals(request.getManagerId()))) {
            User newManager = findUserEntityByIdAndCompanyId(companyId, request.getManagerId());
            user.setManager(newManager);
        } else if (request.getManagerId() == null) {
            user.setManager(null);
        }

        userMapper.updateEntityFromRequest(request, user);
        User updatedUser = userRepository.save(user);
        
        log.info("Successfully updated user ID: {}", updatedUser.getId());
        return userMapper.toDto(updatedUser);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getUsersByRole(Long companyId, Role role) {
        log.debug("Fetching users with role: {} for company ID: {}", role, companyId);
        return userRepository.findAllByCompanyIdAndRole(companyId, role)
                .stream()
                .map(userMapper::toDto)
                .collect(Collectors.toList());
    }

    private User findUserEntityByIdAndCompanyId(Long companyId, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        
        if (!user.getCompany().getId().equals(companyId)) {
            log.warn("Cross-tenant access attempt! Company {} tried to access User {} belonging to Company {}", 
                    companyId, userId, user.getCompany().getId());
            throw new ResourceNotFoundException("User", "id", userId);
        }
        
        return user;
    }
}

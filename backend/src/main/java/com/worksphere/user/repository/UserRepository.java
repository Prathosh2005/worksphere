package com.worksphere.user.repository;

import com.worksphere.common.enums.Role;
import com.worksphere.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByCompanyIdAndEmail(Long companyId, String email);
    
    boolean existsByCompanyIdAndEmail(Long companyId, String email);
    
    List<User> findAllByCompanyId(Long companyId);
    
    List<User> findAllByCompanyIdAndRole(Long companyId, Role role);
}

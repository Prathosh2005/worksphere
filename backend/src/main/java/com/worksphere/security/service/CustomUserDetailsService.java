package com.worksphere.security.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Placeholder logic: Since User module is not yet created,
        // we throw an exception to fulfill the interface contract.
        // Once User module is complete, this will fetch from UserRepository.
        
        throw new UsernameNotFoundException("User loading not yet implemented. Waiting for User module.");
    }
}

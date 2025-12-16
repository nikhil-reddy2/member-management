package com.tietoevry.membermanagement.service;

import com.tietoevry.membermanagement.entity.user.AppUser;
import com.tietoevry.membermanagement.repository.AppUserRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final AppUserRepository appUserRepository;

    public CustomUserDetailsService(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AppUser appUser = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        // role name is like "ROLE_ADMIN" or "ROLE_USER"
        String roleName = appUser.getRole().getName();
        GrantedAuthority authority = new SimpleGrantedAuthority(roleName);

        return new User(
                appUser.getUsername(),
                appUser.getPasswordHash(),
                Collections.singletonList(authority)
        );
    }
}

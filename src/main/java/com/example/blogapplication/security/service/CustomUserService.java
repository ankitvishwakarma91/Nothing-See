package com.example.blogapplication.security.service;

import com.example.blogapplication.user.entity.User;
import com.example.blogapplication.auth.repsoitory.AuthRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;


@Service
public class CustomUserService implements UserDetailsService {


    private final AuthRepository authRepository;

    public CustomUserService(AuthRepository authRepository){
        this.authRepository = authRepository;
    }


    @Override
    public UserDetails loadUserByUsername(@NonNull String username) throws UsernameNotFoundException {
        User byEmail = authRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return org.springframework.security.core.userdetails.User.builder()
                .username(username)
                .password(byEmail.getPassword())
                .build();
    }
    // custom
}

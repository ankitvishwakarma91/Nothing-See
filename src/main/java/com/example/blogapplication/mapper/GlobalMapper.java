package com.example.blogapplication.mapper;

import com.example.blogapplication.auth.dto.LoginResponse;
import com.example.blogapplication.auth.dto.UserResponse;
import com.example.blogapplication.user.entity.User;
import org.springframework.stereotype.Component;

@Component
public class GlobalMapper {


    public UserResponse toUserResponse(User user){
        return UserResponse.builder()
                .name(user.getName())
                .email(user.getEmail())
                .bio(user.getBio())
                .created_At(user.getCreatedAt())
                .profileImage(user.getProfileImage())
                .build();
    }

    public LoginResponse toLoginResponse(User user , String token){
        return LoginResponse.builder()
                .token(token)
                .name(user.getName())
                .email(user.getEmail())
                .bio(user.getBio())
                .build();
    }


}

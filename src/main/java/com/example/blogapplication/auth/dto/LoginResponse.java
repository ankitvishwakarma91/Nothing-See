package com.example.blogapplication.auth.dto;

import lombok.Data;

@Data
public class LoginResponse {

    public String name;
    public String email;
    public String bio;
}

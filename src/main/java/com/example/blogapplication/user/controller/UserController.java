package com.example.blogapplication.user.controller;

import com.example.blogapplication.auth.dto.UserResponse;
import com.example.blogapplication.user.service.UserServices;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/v1/user")
public class UserController {

    private final UserServices userServices;

    public UserController(UserServices userServices) {
        this.userServices = userServices;
    }

    @GetMapping("/health-check")
    public String healthCheck(){
        return "OK";
    }

    @PostMapping(
            value ="/upload-image",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<UserResponse> uploadProfilePicture(
            @RequestParam("image") MultipartFile profilePicture
    )throws IOException {

        return ResponseEntity.ok(userServices.uploadProfileImage(profilePicture));
    }




}

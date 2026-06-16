package com.example.blogapplication.auth.service;

import com.example.blogapplication.auth.dto.LoginDto;
import com.example.blogapplication.auth.dto.LoginResponse;
import com.example.blogapplication.auth.dto.RegisterUser;
import com.example.blogapplication.auth.dto.UserResponse;
import com.example.blogapplication.auth.utilites.Role;
import com.example.blogapplication.user.entity.User;
import com.example.blogapplication.auth.repsoitory.AuthRepository;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {

    private final AuthRepository authRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authentication;

    public AuthService(AuthRepository authRepository , PasswordEncoder passwordEncoder, AuthenticationManager authentication) {
        this.authRepository = authRepository;
        this.passwordEncoder = passwordEncoder;
        this.authentication = authentication;
    }

    public UserResponse createUser(RegisterUser registerUser) throws IOException {
        Optional<User> byEmail = authRepository.findByEmail(registerUser.getEmail());

        if(byEmail.isEmpty()){
            User user = User.builder()
                    .name(registerUser.getName())
                    .email(registerUser.getEmail())
                    .password(passwordEncoder.encode(registerUser.getPassword()))
                    .bio(registerUser.getBio())
                    .role(Role.USER)
                    .blogs(new ArrayList<>())
                    .isVerified(true)
            .build();

            User save = authRepository.save(user);
            return toUserResponse(save);
        }

        return toUserResponse(byEmail.get());
    }

    public LoginResponse login(LoginDto loginDto){
        Authentication auth = authentication.authenticate(
                new UsernamePasswordAuthenticationToken(loginDto.getEmail(), loginDto.getPassword())

        );
        SecurityContextHolder.getContext().setAuthentication(auth);
        User user = authRepository.findByEmail(loginDto.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setName(user.getName());
        loginResponse.setEmail(user.getEmail());
        loginResponse.setBio(user.getBio());
        return loginResponse;
    }

    private UserResponse toUserResponse(User user){
        return UserResponse.builder()
                .name(user.getName())
                .email(user.getEmail())
                .bio(user.getBio())
                .created_At(user.getCreatedAt())
                .profileImage(user.getProfileImage())
                .build();
    }

    private String makeUrlOfImage(MultipartFile image) throws IOException {
        String imageUrl = null;

        if(image != null && !image.isEmpty()){

            String originalFilename = image.getOriginalFilename(); // only file name ex -> photo.jpg so file name will photo
            assert originalFilename != null;
            String extension =originalFilename.substring(originalFilename.lastIndexOf(".")); // for ex -> .jpg or .png or

            String uniqueImageName = "img_" + UUID.randomUUID() +extension; // now it will be img_28893scse.jpg

            File savedFile = new ClassPathResource("/static/img").getFile();

            Path path = Paths.get(savedFile.getAbsolutePath()  , uniqueImageName);
            System.out.println(path);

            Files.copy(image.getInputStream(),path, StandardCopyOption.REPLACE_EXISTING);

            imageUrl = "img/" +uniqueImageName;
        }

        return  imageUrl;
    }

}

package com.Authservice.service;

import com.Authservice.entity.User;
import com.Authservice.payload.APIResponse;
import com.Authservice.payload.UserDto;
import com.Authservice.repository.UserRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    public APIResponse<String> register(UserDto userDto) {
        // Check if username already exists
        if (userRepository.existsByUsername(userDto.getUsername())) {
            APIResponse<String> response = new APIResponse<>();
            response.setMessage("Failed Registration");
            response.setStatus(500);
            response.setData("User already exists with username");
            return response;
        }

        // Check if email already exists
        if (userRepository.existsByEmail(userDto.getEmail())) {
            APIResponse<String> response = new APIResponse<>();
            response.setMessage("Failed Registration");
            response.setStatus(402);
            response.setData("User already exists with email");
            return response;
        }

        // Encrypt password
        String encryptedPassword = passwordEncoder.encode(userDto.getPassword());

        // Copy DTO to entity
        User user = new User();
        BeanUtils.copyProperties(userDto, user);
        user.setRole("ROLE_USER");
        user.setPassword(encryptedPassword);

        // Save user
        User savedUser = userRepository.save(user);

        if (savedUser == null) {
            APIResponse<String> response = new APIResponse<>();
            response.setMessage("Registration Failed");
            response.setStatus(500);
            response.setData("Something went wrong while saving user");
            return response;
        }

        // ✅ Success Response
        APIResponse<String> response = new APIResponse<>();
        response.setMessage("Registration Successful");
        response.setStatus(200);
        response.setData("User registered successfully with ID: " + savedUser.getId());
        return response;
    }
}

package com.haleem.elearning.controller;

import com.haleem.elearning.entity.User;
import com.haleem.elearning.security.JwtUtil;
import com.haleem.elearning.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/users")
@CrossOrigin
public class UserController {

    @Autowired
    private UserService userService;

    // Register
    @PostMapping("/register")
    public User register(@Valid @RequestBody User user) {
        return userService.registerUser(user);
    }

    // Login
    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public String login(@RequestBody User user) {

        Optional<User> loggedUser =
                userService.login(user.getEmail(), user.getPassword());

        if (loggedUser.isPresent()) {

            String token = jwtUtil.generateToken(user.getEmail());
            return token;
        }

        throw new RuntimeException("Invalid Credentials");
    }
}
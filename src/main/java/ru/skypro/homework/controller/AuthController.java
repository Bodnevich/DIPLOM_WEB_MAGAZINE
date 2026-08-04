package ru.skypro.homework.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.skypro.homework.dto.JwtResponse;
import ru.skypro.homework.dto.LoginRequest;
import ru.skypro.homework.dto.RegisterRequest;
import ru.skypro.homework.dto.UserResponse;
import ru.skypro.homework.service.AuthService;

import javax.validation.Valid;

@Slf4j
@CrossOrigin(value = "http://localhost:3000")
@RequestMapping("/auth")
@RestController
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<JwtResponse> login(@Valid @RequestBody LoginRequest login) {
        log.info("Attempt to login user: {}", login.getUsername());

        String token = authService.login(login.getUsername(), login.getPassword());
        if (token != null) {
            log.info("User {} logged in successfully", login.getUsername());
           return ResponseEntity.ok(new JwtResponse(token));
        } else {
            log.warn("Failed login attempt for user: {}", login.getUsername());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
       }
    }

   @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest register) {
        log.info("Attempt to register user: {}", register.getUsername());

         UserResponse createdUser = authService.register(register);
        if (createdUser != null) {
            log.info("User {} registered successfully", register.getUsername());
            return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
        } else {
            log.warn("Registration failed for user: {}", register.getUsername());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
       }
   }
}

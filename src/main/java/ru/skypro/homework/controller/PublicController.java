package ru.skypro.homework.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import ru.skypro.homework.dto.JwtResponse;
import ru.skypro.homework.dto.LoginRequest;
import ru.skypro.homework.dto.RegisterRequest;
import ru.skypro.homework.dto.UserResponse;
import ru.skypro.homework.service.AuthService;

import javax.annotation.PostConstruct;
import javax.validation.Valid;

@Slf4j
@RestController
@RequiredArgsConstructor
public class PublicController {

    private final AuthService authService;

    @PostConstruct
    public void init() {
        log.info("PublicController initialized");
    }

    @PostMapping("/login")
    public ResponseEntity<JwtResponse> login(@Valid @RequestBody LoginRequest login) {
        System.out.println("PublicController.login called with username: " + login.getUsername());
        String token = authService.login(login.getUsername(), login.getPassword());
        System.out.println("Token: " + token);
        if (token != null) {
            return ResponseEntity.ok(new JwtResponse(token));
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest register) {
        System.out.println("PublicController.register called with username: " + register.getUsername());
        UserResponse createdUser = authService.register(register);
        if (createdUser != null) {
            return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
}
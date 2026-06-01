package ru.skypro.homework.service;

import ru.skypro.homework.dto.RegisterRequest;
import ru.skypro.homework.dto.UserResponse;

public interface AuthService {
    String login(String username, String password);
    UserResponse register(RegisterRequest register);
}

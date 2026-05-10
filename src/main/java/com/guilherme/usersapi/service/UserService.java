package com.guilherme.usersapi.service;

import com.guilherme.usersapi.dto.CreateUserRequest;
import com.guilherme.usersapi.dto.UpdateUserRequest;
import com.guilherme.usersapi.dto.UserResponse;
import com.guilherme.usersapi.exception.ApiException;
import com.guilherme.usersapi.model.User;
import com.guilherme.usersapi.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(), user.getName(), user.getUsername(),
                user.getEmail(), user.getCreatedAt(), user.getUpdatedAt()
        );
    }

    public List<UserResponse> findAll() {
        return userRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public UserResponse findById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ApiException("Usuário não encontrado!", HttpStatus.NOT_FOUND));
        return toResponse(user);
    }

    public UserResponse create(CreateUserRequest request) {
        if (userRepository.existsByUsername(request.getUsername()))
            throw new ApiException("Username já existe!", HttpStatus.CONFLICT);
        if (userRepository.existsByEmail(request.getEmail()))
            throw new ApiException("Email já cadastrado!", HttpStatus.CONFLICT);

        User user = new User();
        user.setName(request.getName());
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        return toResponse(userRepository.save(user));
    }

    public UserResponse update(Long id, UpdateUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ApiException("Usuário não encontrado!", HttpStatus.NOT_FOUND));

        if (request.getName() != null) user.setName(request.getName());
        if (request.getEmail() != null) {
            if (userRepository.existsByEmail(request.getEmail()))
                throw new ApiException("Email já cadastrado!", HttpStatus.CONFLICT);
            user.setEmail(request.getEmail());
        }

        return toResponse(userRepository.save(user));
    }

    public void delete(Long id) {
        if (!userRepository.existsById(id))
            throw new ApiException("Usuário não encontrado!", HttpStatus.NOT_FOUND);
        userRepository.deleteById(id);
    }
}
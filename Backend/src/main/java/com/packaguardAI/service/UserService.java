package com.packaguardAI.service;

import java.util.List;
import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.packaguardAI.dto.UserRequest;
import com.packaguardAI.dto.UserResponse;
import com.packaguardAI.dto.UserStatusRequest;
import com.packaguardAI.entity.User;
import com.packaguardAI.exceptions.DuplicateResourceException;
import com.packaguardAI.exceptions.ResourceNotFoundException;
import com.packaguardAI.repository.UserRepository;



@Service
public class UserService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse createUser(UserRequest request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {

            throw new DuplicateResourceException(
                    "Email already exists"
            );
        }

        User user = new User();

        user.setFullName(request.fullName().trim());
        user.setEmail(email);

        user.setPasswordHash(
                passwordEncoder.encode(request.password())
        );

        user.setRole(request.role());
        user.setActive(true);

        User savedUser = userRepository.save(user);

        return convertToResponse(savedUser);
    }


    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }


    @Transactional(readOnly = true)
    public UserResponse getUserById(String userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        )
                );

        return convertToResponse(user);
    }


    @Transactional
    public UserResponse updateUserStatus(
            String userId,
            UserStatusRequest request) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        )
                );

        user.setActive(request.active());

        User updatedUser = userRepository.save(user);

        return convertToResponse(updatedUser);
    }


    private UserResponse convertToResponse(User user) {
        return new UserResponse(
                user.getUserId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.isActive(),
                user.getCreatedAt()
        );
    
    }
}
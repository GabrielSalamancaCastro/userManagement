package com.example.usermanagement.service;

import com.example.usermanagement.model.User;
import com.example.usermanagement.model.UserRequest;
import com.example.usermanagement.model.UserResponse;
import com.example.usermanagement.model.UserUpdateRequest;
import com.example.usermanagement.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    @Autowired
    public UserService(
            UserRepository userRepository,
            @Lazy PasswordEncoder passwordEncoder,
            EmailService emailService
    ){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    public List<User> getAll(){
        return userRepository.findAll();
    }

    public Optional<User> getByEmail(String email){
        return userRepository.findByEmail(email);
    }

    public User getById(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found with id: " + userId));
    }


    public UserResponse save(UserRequest userRequest){
        String token = UUID.randomUUID().toString();

        User user = User.builder()
                .firstName(userRequest.getFirstName())
                .lastName(userRequest.getLastName())
                .email(userRequest.getEmail())
                .phone(userRequest.getPhone())
                .password(passwordEncoder.encode(userRequest.getPassword()))
                .role(userRequest.getRole() != null ? userRequest.getRole() : "ROLE_USER")
                .enabled(false)
                .verificationToken(token)
                .tokenExpiration(LocalDateTime.now().plusHours(24))
                .build();

        User savedUser = userRepository.save(user);
        emailService.sendVerificationEmail(savedUser.getEmail(), token);

        return mapToUserResponse(savedUser);
    }

    public UserResponse update(UUID userId, UserUpdateRequest request, String loggedInEmail) {

        User existing = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found with id: " + userId));

        boolean isOwner = existing.getEmail().equals(loggedInEmail);

        if (!isOwner) {
            throw new RuntimeException("Permission to update this user not granted");
        }

        if (request.getFirstName() != null) existing.setFirstName(request.getFirstName());
        if (request.getLastName() != null) existing.setLastName(request.getLastName());
        if (request.getPhone() != null) existing.setPhone(request.getPhone());
        if (request.getEmail() != null && !request.getEmail().equals(existing.getEmail())) {
            if (userRepository.findByEmail(request.getEmail()).isPresent()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El email ya está en uso");
            }
            existing.setEmail(request.getEmail());
        }

        User savedUser = userRepository.save(existing);

        return mapToUserResponse(savedUser);
    }

    public void delete(UUID userId){

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found with id: " + userId));

        userRepository.delete(user);
    }

    public UserResponse mapToUserResponse(User user){
        return  UserResponse.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .build();
    }
}

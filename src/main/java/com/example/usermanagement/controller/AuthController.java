package com.example.usermanagement.controller;

import com.example.usermanagement.model.LoginRequest;
import com.example.usermanagement.security.JwtService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthController(AuthenticationManager authenticationManager, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody LoginRequest request) {
        // Authenticate User with email and password
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        /**
         * If we get here, authentication succeeded, we extract userDetails.
         * If the authentication fails we are going to receive a BadCredentialsException
         * */
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        // Generate the JWT
        String jwt = jwtService.generateToken(userDetails);

        // Return the token in the response (With the token we could hit the endpoints)
        return ResponseEntity.ok(jwt);
    }
}

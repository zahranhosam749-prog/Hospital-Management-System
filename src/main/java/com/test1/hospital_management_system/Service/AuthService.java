
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.AuthResponseDTO;
import com.test1.hospital_management_system.DTO.LoginRequestDTO;
import com.test1.hospital_management_system.DTO.RegisterRequestDTO;

import com.test1.hospital_management_system.Model.Role;
import com.test1.hospital_management_system.Model.User;

import com.test1.hospital_management_system.Repo.RoleRepository;
import com.test1.hospital_management_system.Repo.UserRepository;

import com.test1.hospital_management_system.Security.JwtService;

import lombok.RequiredArgsConstructor;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    // REGISTER
    public AuthResponseDTO register(RegisterRequestDTO request) {

        String email = normalizeEmail(request.getEmail());

        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email is already registered"
            );
        }

        Role patientRole = roleRepository.findByName("PATIENT")
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "PATIENT role is not configured"
                ));

        User user = new User();

        user.setName(request.getName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(patientRole);

        User savedUser;

        try {
            savedUser = userRepository.save(user);

        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email is already registered"
            );
        }

        String token = jwtService.generateToken(savedUser.getEmail());

        return buildAuthResponse(savedUser, token);
    }

    // LOGIN
    public AuthResponseDTO login(LoginRequestDTO request) {

        String email = normalizeEmail(request.getEmail());

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        email,
                        request.getPassword()
                )
        );

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Authenticated user could not be loaded"
                ));

        String token = jwtService.generateToken(user.getEmail());

        return buildAuthResponse(user, token);
    }

    // BUILD AUTH RESPONSE
    private AuthResponseDTO buildAuthResponse(User user, String token) {

        if (user.getRole() == null || user.getRole().getName() == null) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "User role is not configured"
            );
        }

        return new AuthResponseDTO(
                token,
                "Bearer",
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().getName()
        );
    }

    // NORMALIZE EMAIL
    private String normalizeEmail(String email) {

        if (email == null || email.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Email is required"
            );
        }

        return email.trim().toLowerCase(Locale.ROOT);
    }
}

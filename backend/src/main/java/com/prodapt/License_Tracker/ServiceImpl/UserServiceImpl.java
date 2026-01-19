package com.prodapt.License_Tracker.ServiceImpl;

import com.prodapt.License_Tracker.DTO.UserRequestDTO;
import com.prodapt.License_Tracker.DTO.UserResponseDTO;
import com.prodapt.License_Tracker.Entity.Role;
import com.prodapt.License_Tracker.Entity.User;
import com.prodapt.License_Tracker.Exception.ResourceNotFoundException;
import com.prodapt.License_Tracker.Repository.UserRepo;
import com.prodapt.License_Tracker.Service.UserService;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepo userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepo userRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    @Override
    public UserResponseDTO createUser(UserRequestDTO dto) {

        // 1️⃣ Duplicate username check
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }

        // 2️⃣ Convert DTO → Entity
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setEnabled(true); // Default enabled

        // 3️⃣ Validate & set role
        try {
            user.setRole(Role.valueOf(dto.getRole().toUpperCase()));
        } catch (Exception ex) {
            throw new IllegalArgumentException("Invalid role: " + dto.getRole());
        }

        // 4️⃣ Save user
        User saved = userRepository.save(user);

        // 5️⃣ Convert Entity → Response DTO
        return mapToResponseDTO(saved);
    }

    @Override
    public UserResponseDTO getUserById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found with id: " + id));

        return mapToResponseDTO(user);
    }

    @Override
    public List<UserResponseDTO> getAllUsers() {

        List<User> users = userRepository.findAll();
        List<UserResponseDTO> response = new ArrayList<>();

        for (User user : users) {
            response.add(mapToResponseDTO(user));
        }

        return response;
    }

    @Override
    public UserResponseDTO updateUser(Long id, UserRequestDTO dto) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found with id: " + id));

        // Update username if changed
        if (dto.getUsername() != null && !dto.getUsername().equals(user.getUsername())) {
            if (userRepository.existsByUsername(dto.getUsername())) {
                throw new IllegalArgumentException("Username already exists");
            }
            user.setUsername(dto.getUsername());
        }

        // Update password if provided
        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }

        // Update role if provided
        if (dto.getRole() != null && !dto.getRole().isEmpty()) {
            try {
                user.setRole(Role.valueOf(dto.getRole().toUpperCase()));
            } catch (Exception ex) {
                throw new IllegalArgumentException("Invalid role: " + dto.getRole());
            }
        }

        User updated = userRepository.save(user);
        return mapToResponseDTO(updated);
    }

    @Override
    public UserResponseDTO updateUserRole(Long id, String role) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found with id: " + id));

        // Validate and set new role
        try {
            user.setRole(Role.valueOf(role.toUpperCase()));
        } catch (Exception ex) {
            throw new IllegalArgumentException("Invalid role: " + role);
        }

        User updated = userRepository.save(user);
        return mapToResponseDTO(updated);
    }

    @Override
    public UserResponseDTO toggleUserStatus(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found with id: " + id));

        // Toggle enabled status
        user.setEnabled(!user.getEnabled());

        User updated = userRepository.save(user);
        return mapToResponseDTO(updated);
    }

    @Override
    public void deleteUser(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found with id: " + id));

        userRepository.delete(user);
    }

    // -----------------------------
    // Helper method
    // -----------------------------

    private UserResponseDTO mapToResponseDTO(User user) {

        UserResponseDTO dto = new UserResponseDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setRole(user.getRole().name());
        dto.setEnabled(user.getEnabled());
        dto.setCreatedAt(user.getCreatedAt().toString());

        return dto;
    }
}
package com.prodapt.License_Tracker.Service;

import com.prodapt.License_Tracker.DTO.UserRequestDTO;
import com.prodapt.License_Tracker.DTO.UserResponseDTO;

import java.util.List;

public interface UserService {
    UserResponseDTO createUser(UserRequestDTO dto);
    UserResponseDTO getUserById(Long id);
    List<UserResponseDTO> getAllUsers();
    UserResponseDTO updateUser(Long id, UserRequestDTO dto);
    UserResponseDTO updateUserRole(Long id, String role);
    UserResponseDTO toggleUserStatus(Long id);
    void deleteUser(Long id);
}
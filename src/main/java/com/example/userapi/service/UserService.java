package com.example.userapi.service;

import com.example.userapi.dto.AdminCreateUserRequest;
import com.example.userapi.dto.AdminUpdateUserRequest;
import com.example.userapi.dto.ChangePasswordRequest;
import com.example.userapi.dto.UpdateProfileRequest;
import com.example.userapi.dto.UserResponse;
import java.util.List;

public interface UserService {

    List<UserResponse> findAll();

    UserResponse findById(Long id);

    UserResponse getProfile(String email);

    UserResponse updateProfile(String email, UpdateProfileRequest request);

    void changePassword(String email, ChangePasswordRequest request);

    UserResponse create(AdminCreateUserRequest request);

    UserResponse update(Long id, AdminUpdateUserRequest request);

    void delete(Long id);
}

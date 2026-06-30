package com.turfbooking.service;

import com.turfbooking.dto.request.UserRegisterRequest;
import com.turfbooking.dto.request.UserUpdateRequest;
import com.turfbooking.dto.response.UserResponse;

import java.util.List;

public interface UserService {

    UserResponse registerUser(UserRegisterRequest request);

    UserResponse getUserById(Long id);

    List<UserResponse> getAllUsers();

    UserResponse updateUser(Long id, UserUpdateRequest request);

    void deleteUser(Long id);
}

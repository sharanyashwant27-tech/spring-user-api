package com.example.userapi.service;



import com.example.userapi.domain.Role;

import com.example.userapi.domain.User;

import com.example.userapi.dto.CreateUserRequest;

import com.example.userapi.dto.UpdateUserRequest;

import com.example.userapi.dto.UserResponse;

import com.example.userapi.exception.DuplicateEmailException;

import com.example.userapi.exception.ResourceNotFoundException;

import com.example.userapi.repository.UserRepository;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;



@Service

@Transactional

public class UserServiceImpl implements UserService {



    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;



    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;

        this.passwordEncoder = passwordEncoder;

    }



    @Override

    @Transactional(readOnly = true)

    public List<UserResponse> findAll() {

        return userRepository.findAll().stream()

                .map(UserResponse::from)

                .toList();

    }



    @Override

    @Transactional(readOnly = true)

    public UserResponse findById(Long id) {

        return userRepository.findById(id)

                .map(UserResponse::from)

                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

    }



    @Override

    public UserResponse create(CreateUserRequest request) {

        if (userRepository.existsByEmail(request.email())) {

            throw new DuplicateEmailException(request.email());

        }



        User user = new User(

                request.firstName(),

                request.lastName(),

                request.email(),

                passwordEncoder.encode(request.password())

        );

        user.setRole(request.role() != null ? request.role() : Role.USER);



        return UserResponse.from(userRepository.save(user));

    }



    @Override

    public UserResponse update(Long id, UpdateUserRequest request) {

        User user = userRepository.findById(id)

                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));



        if (userRepository.existsByEmailAndIdNot(request.email(), id)) {

            throw new DuplicateEmailException(request.email());

        }



        user.setFirstName(request.firstName());

        user.setLastName(request.lastName());

        user.setEmail(request.email());

        user.setPassword(passwordEncoder.encode(request.password()));

        return UserResponse.from(userRepository.save(user));

    }



    @Override

    public void delete(Long id) {

        if (!userRepository.existsById(id)) {

            throw new ResourceNotFoundException("User not found with id: " + id);

        }

        userRepository.deleteById(id);

    }

}


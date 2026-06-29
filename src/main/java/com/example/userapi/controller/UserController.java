package com.example.userapi.controller;



import com.example.userapi.dto.CreateUserRequest;

import com.example.userapi.dto.UpdateUserRequest;

import com.example.userapi.dto.UserResponse;

import com.example.userapi.service.UserService;

import jakarta.validation.Valid;

import java.net.URI;

import java.util.List;

import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.DeleteMapping;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.web.bind.annotation.PostMapping;

import org.springframework.web.bind.annotation.PutMapping;

import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;



@RestController

@RequestMapping("/users")

public class UserController {



    private final UserService userService;



    public UserController(UserService userService) {

        this.userService = userService;

    }



    @GetMapping

    @PreAuthorize("hasRole('ADMIN')")

    public List<UserResponse> getAllUsers() {

        return userService.findAll();

    }



    @GetMapping("/{id}")

    @PreAuthorize("hasRole('ADMIN') or @userSecurity.isOwner(#id, authentication)")

    public UserResponse getUserById(@PathVariable Long id) {

        return userService.findById(id);

    }



    @PostMapping

    @PreAuthorize("hasRole('ADMIN')")

    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody CreateUserRequest request) {

        UserResponse created = userService.create(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()

                .path("/{id}")

                .buildAndExpand(created.id())

                .toUri();

        return ResponseEntity.created(location).body(created);

    }



    @PutMapping("/{id}")

    @PreAuthorize("hasRole('ADMIN') or @userSecurity.isOwner(#id, authentication)")

    public UserResponse updateUser(

            @PathVariable Long id,

            @Valid @RequestBody UpdateUserRequest request

    ) {

        return userService.update(id, request);

    }



    @DeleteMapping("/{id}")

    @PreAuthorize("hasRole('ADMIN')")

    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {

        userService.delete(id);

        return ResponseEntity.noContent().build();

    }

}


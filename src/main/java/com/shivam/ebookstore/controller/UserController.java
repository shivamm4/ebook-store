package com.shivam.ebookstore.controller;

import com.shivam.ebookstore.dto.UserDto;
import com.shivam.ebookstore.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class UserController {

    private final UserService userService;
    public UserController(UserService userService) { this.userService = userService; }

    // profile
    @GetMapping("/users/me")
    public ResponseEntity<UserDto> me() {
        return ResponseEntity.ok(userService.me());
    }

    //  list users
    @GetMapping("/admin/users")
    public ResponseEntity<List<UserDto>> listUsers() {
        return ResponseEntity.ok(userService.listUsers());
    }

    // change role
    @PutMapping("/admin/users/{id}/role")
    public ResponseEntity<UserDto> updateRole(@PathVariable Long id, @RequestParam String role) {
        return ResponseEntity.ok(userService.updateRole(id, role));
    }
}

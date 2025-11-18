package com.shivam.ebookstore.service;

import com.shivam.ebookstore.dto.UserDto;
import com.shivam.ebookstore.exception.ResourceNotFoundException;
import com.shivam.ebookstore.model.Role;
import com.shivam.ebookstore.model.User;
import com.shivam.ebookstore.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepo;

    public UserServiceImpl(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    private User currentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private UserDto toDto(User u) {
        UserDto dto = new UserDto();
        dto.setId(u.getId());
        dto.setName(u.getName());
        dto.setEmail(u.getEmail());
        dto.setRole(u.getRole().name());
        return dto;
    }

    @Override
    public UserDto me() {
        return toDto(currentUser());
    }

    @Override
    public List<UserDto> listUsers() {
        return userRepo.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Override
    public UserDto updateRole(Long id, String role) {
        User u = userRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        u.setRole(Role.valueOf(role.toUpperCase()));
        userRepo.save(u);
        return toDto(u);
    }
}

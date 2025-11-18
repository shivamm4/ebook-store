package com.shivam.ebookstore.service;

import com.shivam.ebookstore.dto.UserDto;
import java.util.List;

public interface UserService {
    UserDto me();
    List<UserDto> listUsers();
    UserDto updateRole(Long id, String role);
}

package com.helpdesk.api.service;

import com.helpdesk.api.dto.CreateUserRequest;
import com.helpdesk.api.dto.UserResponse;
import com.helpdesk.api.entity.Role;
import com.helpdesk.api.entity.User;
import com.helpdesk.api.exception.BusinessRuleException;
import com.helpdesk.api.exception.ResourceNotFoundException;
import com.helpdesk.api.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new BusinessRuleException("A user with email '" + request.email() + "' already exists.");
        }

        User user = new User(
                request.fullName().trim(),
                request.email().trim().toLowerCase(),
                request.department().trim(),
                request.role()
        );
        return UserResponse.fromEntity(userRepository.save(user));
    }

    public List<UserResponse> getUsers(Role role) {
        List<User> users = (role != null)
                ? userRepository.findByRole(role)
                : userRepository.findAll();
        return users.stream().map(UserResponse::fromEntity).toList();
    }

    public UserResponse getUserById(Long id) {
        return UserResponse.fromEntity(findEntityById(id));
    }

    public User findEntityById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
    }
}

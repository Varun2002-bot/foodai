package com.foodai.user.service.impl;

import com.foodai.user.dto.request.UpdateUserRoleRequest;
import com.foodai.user.dto.response.UserSummaryResponse;
import com.foodai.user.entity.User;
import com.foodai.user.exception.UserNotFoundException;
import com.foodai.user.repository.UserRepository;
import com.foodai.user.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public List<UserSummaryResponse> listUsers() {
        return userRepository.findAll().stream()
                .map(this::toSummary)
                .toList();
    }

    @Override
    @Transactional
    public UserSummaryResponse updateUserRole(UUID userId, UpdateUserRoleRequest request) {
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
        user.setRole(request.getRole());
        User saved = userRepository.save(user);
        return toSummary(saved);
    }

    private UserSummaryResponse toSummary(User user) {
        return UserSummaryResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }
}


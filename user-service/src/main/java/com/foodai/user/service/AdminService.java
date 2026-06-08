package com.foodai.user.service;

import com.foodai.user.dto.request.UpdateUserRoleRequest;
import com.foodai.user.dto.response.UserSummaryResponse;

import java.util.List;
import java.util.UUID;

public interface AdminService {

    List<UserSummaryResponse> listUsers();

    UserSummaryResponse updateUserRole(UUID userId, UpdateUserRoleRequest request);
}


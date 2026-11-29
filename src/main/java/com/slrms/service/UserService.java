package com.slrms.service;

import com.slrms.dto.PasswordChangeDTO;
import com.slrms.dto.ProfileUpdateDTO;
import com.slrms.dto.PublicRegisterDTO;
import com.slrms.dto.UserCreateDTO;
import com.slrms.dto.UserEditDTO;
import com.slrms.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {

    Page<User> searchUsers(String keyword, Pageable pageable);

    User findById(Long id);

    User findByUsername(String username);

    User createUser(UserCreateDTO dto, User adminUser);

    User registerPublicUser(PublicRegisterDTO dto);

    User updateUser(Long id, UserEditDTO dto, User adminUser);

    void toggleUserStatus(Long id, User adminUser);

    void resetPassword(Long id, String newPassword, User adminUser);

    void updateProfile(User user, ProfileUpdateDTO dto);

    void changePassword(User user, PasswordChangeDTO dto);
}

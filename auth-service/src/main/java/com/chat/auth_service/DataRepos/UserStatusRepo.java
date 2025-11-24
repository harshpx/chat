package com.chat.auth_service.DataRepos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.chat.auth_service.Entities.UserStatus;

@Repository
public interface UserStatusRepo extends JpaRepository<UserStatus, String> {
}

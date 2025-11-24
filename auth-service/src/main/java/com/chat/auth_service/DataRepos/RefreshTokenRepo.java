package com.chat.auth_service.DataRepos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.chat.auth_service.Entities.RefreshToken;

@Repository
public interface RefreshTokenRepo extends JpaRepository<RefreshToken, String> {
  @Modifying
  @Transactional
  @Query("DELETE FROM RefreshToken rt WHERE rt.userId = :userId AND rt.expiry < :timeStamp")
  void deleteExpiredTokens(String userId, long timeStamp);
}

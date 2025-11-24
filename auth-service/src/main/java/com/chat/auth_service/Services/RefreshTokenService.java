package com.chat.auth_service.Services;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chat.auth_service.DataRepos.RefreshTokenRepo;
import com.chat.auth_service.Entities.RefreshToken;
import com.chat.auth_service.Exceptions.InvalidRefreshTokenException;

@Service
public class RefreshTokenService {
  @Autowired
  private RefreshTokenRepo repo;

  public static long refreshTokenDurationMillis = 604800000;

  @SuppressWarnings("null")
  @Transactional
  public String createToken(String userId) {
    long expiry = System.currentTimeMillis() + refreshTokenDurationMillis;
    String refreshToken = UUID.randomUUID().toString();
    repo.deleteExpiredTokens(userId, System.currentTimeMillis());
    repo.save(RefreshToken.builder().token(refreshToken).userId(userId).expiry(expiry).build());
    return refreshToken;
  }

  @Transactional
  @SuppressWarnings("null")
  public String rotateToken(String oldToken, String userId) {
    RefreshToken existingToken = repo.findById(oldToken)
        .orElseThrow(() -> new InvalidRefreshTokenException("No such token exists"));

    if (!existingToken.getUserId().equals(userId)) {
      throw new InvalidRefreshTokenException("Token doesn't belong to this user");
    }
    if (existingToken.getExpiry() < System.currentTimeMillis()) {
      revokeToken(existingToken.getToken());
      throw new InvalidRefreshTokenException("Refresh token expired, login again");
    }

    revokeToken(existingToken.getToken());
    return createToken(userId);
  }

  @SuppressWarnings("null")
  public void revokeToken(String token) {
    repo.deleteById(token);
  }
}

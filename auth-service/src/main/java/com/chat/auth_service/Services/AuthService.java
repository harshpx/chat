package com.chat.auth_service.Services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chat.auth_service.DTOs.UserAuthenticated;
import com.chat.auth_service.DTOs.UserLogin;
import com.chat.auth_service.DTOs.UserRegister;
import com.chat.auth_service.DataRepos.UserRepo;
import com.chat.auth_service.DataRepos.UserStatusRepo;
import com.chat.auth_service.Entities.User;
import com.chat.auth_service.Entities.UserStatus;

@Service
public class AuthService {
  @Autowired
  private UserRepo userRepo;

  @Autowired
  private UserStatusRepo userStatusRepo;

  @Autowired
  private JwtService jwtService;

  @Autowired
  private RefreshTokenService refreshTokenService;

  @Autowired
  private AuthenticationManager authManager;

  @Autowired
  private PasswordEncoder passwordEncoder;

  // for registering a new user
  @SuppressWarnings("null")
  @Transactional
  public UserAuthenticated registerUser(UserRegister signupData) {
    String hashedPassword = passwordEncoder.encode(signupData.getPassword());
    User newUser = User.builder()
        .username(signupData.getUsername())
        .email(signupData.getEmail())
        .name(signupData.getName())
        .password(hashedPassword)
        .build();

    User savedUser = userRepo.save(newUser);
    userStatusRepo.save(UserStatus.builder().user(savedUser).build());

    return mapFromUser(savedUser, generateAccessToken(savedUser.getId()));
  }

  // for authenticating an existing user
  public UserAuthenticated authenticateUser(UserLogin loginData) throws BadCredentialsException {
    String identifier = loginData.getIdentifier();
    String password = loginData.getPassword();

    Authentication auth = authManager.authenticate(new UsernamePasswordAuthenticationToken(identifier, password));

    User authenticatedUser = ((CustomUserDetails) auth.getPrincipal()).getUser();

    return mapFromUser(authenticatedUser, generateAccessToken(authenticatedUser.getId()));
  }

  public String generateAccessToken(String userId) {
    return jwtService.generateAccessToken(userId);
  }

  public String generateRefreshToken(String userId) {
    return refreshTokenService.createToken(userId);
  }

  public String rotateRefreshToken(String oldToken, String userId) {
    return refreshTokenService.rotateToken(oldToken, userId);
  }

  public long getRefreshTokenExpiryDuration() {
    return RefreshTokenService.refreshTokenDurationMillis;
  }

  // helper methods
  private UserAuthenticated mapFromUser(User user, String accessToken) {
    return UserAuthenticated.builder()
        .id(user.getId())
        .username(user.getUsername())
        .email(user.getEmail())
        .name(user.getName())
        .avatarUrl(user.getAvatarUrl())
        .bio(user.getBio())
        .createdAt(user.getCreatedAt())
        .accessToken(accessToken)
        .build();
  }

  @SuppressWarnings("null")
  public ResponseCookie createSecureCookie(String name, String value, long maxAgeInMillis) {
    return ResponseCookie.from(name, value)
        .httpOnly(true)
        .secure(false) // set to true in production
        .path("/api/auth")
        .maxAge(maxAgeInMillis / 1000)
        .sameSite("Strict")
        .build();
  }
}

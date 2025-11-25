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

import com.chat.auth_service.DTOs.UserAccessToken;
import com.chat.auth_service.DTOs.UserInfo;
import com.chat.auth_service.DTOs.UserLogin;
import com.chat.auth_service.DTOs.UserRegister;
import com.chat.auth_service.DataRepos.UserRepo;
import com.chat.auth_service.DataRepos.UserStatusRepo;
import com.chat.auth_service.Entities.User;
import com.chat.auth_service.Entities.UserStatus;
import com.chat.auth_service.Exceptions.UserNotFoundException;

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

  // for registering a new user -> /register
  @SuppressWarnings("null")
  @Transactional
  public UserAccessToken registerUser(UserRegister signupData) {
    String hashedPassword = passwordEncoder.encode(signupData.getPassword());
    User newUser = User.builder()
        .username(signupData.getUsername())
        .email(signupData.getEmail())
        .name(signupData.getName())
        .password(hashedPassword)
        .build();

    User savedUser = userRepo.save(newUser);
    userStatusRepo.save(UserStatus.builder().user(savedUser).build());

    return new UserAccessToken(jwtService.generateAccessToken(savedUser.getId()), savedUser.getId());
  }

  // for authenticating an existing user -> /login
  public UserAccessToken authenticateUser(UserLogin loginData) throws BadCredentialsException {
    String identifier = loginData.getIdentifier();
    String password = loginData.getPassword();

    Authentication auth = authManager.authenticate(new UsernamePasswordAuthenticationToken(identifier, password));

    User authenticatedUser = ((CustomUserDetails) auth.getPrincipal()).getUser();

    return new UserAccessToken(jwtService.generateAccessToken(authenticatedUser.getId()), authenticatedUser.getId());
  }

  // fetch user details -> /me
  @SuppressWarnings("null")
  public UserInfo fetchUserDetails(String userId) {
    User user = userRepo.findById(userId).orElseThrow(() -> new UserNotFoundException("User not found"));
    return UserInfo.builder()
        .id(user.getId())
        .username(user.getUsername())
        .name(user.getName())
        .email(user.getEmail())
        .avatarUrl(user.getAvatarUrl())
        .createdAt(user.getCreatedAt())
        .bio(user.getBio())
        .build();
  }

  public void logout(String refreshToken) {
    refreshTokenService.revokeToken(refreshToken);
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

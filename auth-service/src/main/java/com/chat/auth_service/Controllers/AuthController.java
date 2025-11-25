package com.chat.auth_service.Controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chat.auth_service.DTOs.CommonResponse;
import com.chat.auth_service.DTOs.UserAccessToken;
import com.chat.auth_service.DTOs.UserInfo;
import com.chat.auth_service.DTOs.UserLogin;
import com.chat.auth_service.DTOs.UserRegister;
import com.chat.auth_service.Services.AuthService;

@RestController
@RequestMapping("/auth")
public class AuthController {
  @Autowired
  private AuthService service;

  @GetMapping
  public ResponseEntity<CommonResponse<String>> healthCheck() {
    return ResponseEntity.status(200).body(new CommonResponse<>("Auth service is running!"));
  }

  @PostMapping("/register")
  public ResponseEntity<CommonResponse<UserAccessToken>> register(@RequestBody UserRegister signupData) {
    UserAccessToken token = service.registerUser(signupData);
    String refreshToken = service.generateRefreshToken(token.getUserId());
    ResponseCookie refreshTokenCookie = service.createSecureCookie("refreshToken", refreshToken,
        service.getRefreshTokenExpiryDuration());
    ResponseCookie userIdCookie = service.createSecureCookie("userId", token.getUserId(),
        service.getRefreshTokenExpiryDuration());
    return ResponseEntity.ok()
        .headers(headers -> {
          headers.add(HttpHeaders.SET_COOKIE, refreshTokenCookie.toString());
          headers.add(HttpHeaders.SET_COOKIE, userIdCookie.toString());
        })
        .body(new CommonResponse<>(new UserAccessToken(token.getAccessToken())));
  }

  @PostMapping("/login")
  public ResponseEntity<CommonResponse<UserAccessToken>> login(@RequestBody UserLogin loginData) {
    UserAccessToken token = service.authenticateUser(loginData);
    String refreshToken = service.generateRefreshToken(token.getUserId());
    ResponseCookie refreshTokenCookie = service.createSecureCookie("refreshToken", refreshToken,
        service.getRefreshTokenExpiryDuration());
    ResponseCookie userIdCookie = service.createSecureCookie("userId", token.getUserId(),
        service.getRefreshTokenExpiryDuration());
    return ResponseEntity.ok()
        .headers(headers -> {
          headers.add(HttpHeaders.SET_COOKIE, refreshTokenCookie.toString());
          headers.add(HttpHeaders.SET_COOKIE, userIdCookie.toString());
        })
        .body(new CommonResponse<>(new UserAccessToken(token.getAccessToken())));
  }

  @PostMapping("/refresh")
  public ResponseEntity<CommonResponse<UserAccessToken>> refreshToken(
      @CookieValue(name = "refreshToken", required = false) String oldToken,
      @CookieValue(name = "userId", required = false) String userId) {
    String newRefreshToken = service.rotateRefreshToken(oldToken, userId);
    String newAccessToken = service.generateAccessToken(userId);
    ResponseCookie refreshTokenCookie = service.createSecureCookie("refreshToken", newRefreshToken,
        service.getRefreshTokenExpiryDuration());
    ResponseCookie userIdCookie = service.createSecureCookie("userId", userId,
        service.getRefreshTokenExpiryDuration());
    return ResponseEntity.ok()
        .headers(headers -> {
          headers.add(HttpHeaders.SET_COOKIE, refreshTokenCookie.toString());
          headers.add(HttpHeaders.SET_COOKIE, userIdCookie.toString());
        }).body(new CommonResponse<>(new UserAccessToken(newAccessToken)));
  }

  @GetMapping("/me")
  public ResponseEntity<CommonResponse<UserInfo>> fetchUserDetails(@RequestHeader("x-user-id") String userId) {
    if (userId == null) {
      throw new IllegalArgumentException("User ID header missing");
    }
    UserInfo userInfo = service.fetchUserDetails(userId);
    return ResponseEntity.ok(new CommonResponse<>(userInfo));
  }

  @PostMapping("/logout")
  public ResponseEntity<CommonResponse<String>> logout(
      @CookieValue(name = "refreshToken", required = false) String refreshToken) {
    service.logout(refreshToken);
    ResponseCookie refreshTokenCookie = service.createSecureCookie("refreshToken", "", 0);
    ResponseCookie userIdCookie = service.createSecureCookie("userId", "", 0);
    return ResponseEntity.ok()
        .headers(headers -> {
          headers.add(HttpHeaders.SET_COOKIE, refreshTokenCookie.toString());
          headers.add(HttpHeaders.SET_COOKIE, userIdCookie.toString());
        })
        .body(new CommonResponse<>("Logged out successfully"));
  }
}

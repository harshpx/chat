package com.chat.auth_service.Controllers;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chat.auth_service.DTOs.CommonResponse;
import com.chat.auth_service.DTOs.UserAuthenticated;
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
  public ResponseEntity<CommonResponse<UserAuthenticated>> register(@RequestBody UserRegister signupData) {
    UserAuthenticated registeredUser = service.registerUser(signupData);
    String refreshToken = service.generateRefreshToken(registeredUser.getId());
    ResponseCookie refreshTokenCookie = service.createSecureCookie("refreshToken", refreshToken,
        service.getRefreshTokenExpiryDuration());
    ResponseCookie userIdCookie = service.createSecureCookie("userId", registeredUser.getId(),
        service.getRefreshTokenExpiryDuration());
    return ResponseEntity.ok()
        .headers(headers -> {
          headers.add(HttpHeaders.SET_COOKIE, refreshTokenCookie.toString());
          headers.add(HttpHeaders.SET_COOKIE, userIdCookie.toString());
        })
        .body(new CommonResponse<>(registeredUser));
  }

  @PostMapping("/login")
  public ResponseEntity<CommonResponse<UserAuthenticated>> login(@RequestBody UserLogin loginData) {
    UserAuthenticated authenticatedUser = service.authenticateUser(loginData);
    String refreshToken = service.generateRefreshToken(authenticatedUser.getId());
    ResponseCookie refreshTokenCookie = service.createSecureCookie("refreshToken", refreshToken,
        service.getRefreshTokenExpiryDuration());
    ResponseCookie userIdCookie = service.createSecureCookie("userId", authenticatedUser.getId(),
        service.getRefreshTokenExpiryDuration());
    return ResponseEntity.ok()
        .headers(headers -> {
          headers.add(HttpHeaders.SET_COOKIE, refreshTokenCookie.toString());
          headers.add(HttpHeaders.SET_COOKIE, userIdCookie.toString());
        })
        .body(new CommonResponse<>(authenticatedUser));
  }

  @PostMapping("/refresh")
  public ResponseEntity<CommonResponse<Map<String, String>>> refreshToken(
      @CookieValue(name = "refreshToken", required = false) String oldToken,
      @CookieValue(name = "userId", required = false) String userId) {
    System.out.println(oldToken);
    System.out.println(userId);
    String newRefreshToken = service.rotateRefreshToken(oldToken, userId);
    String newAccessToken = service.generateAccessToken(userId);
    ResponseCookie refreshTokenCookie = service.createSecureCookie("refreshToken", newRefreshToken,
        service.getRefreshTokenExpiryDuration());
    ResponseCookie userIdCookie = service.createSecureCookie("userId", userId,
        service.getRefreshTokenExpiryDuration());

    Map<String, String> response = Map.of("accessToken", newAccessToken);

    return ResponseEntity.ok()
        .headers(headers -> {
          headers.add(HttpHeaders.SET_COOKIE, refreshTokenCookie.toString());
          headers.add(HttpHeaders.SET_COOKIE, userIdCookie.toString());
        }).body(new CommonResponse<>(response));
  }
}

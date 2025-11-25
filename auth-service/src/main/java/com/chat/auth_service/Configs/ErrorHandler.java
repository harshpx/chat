package com.chat.auth_service.Configs;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.chat.auth_service.DTOs.CommonResponse;
import com.chat.auth_service.Exceptions.InvalidRefreshTokenException;
import com.chat.auth_service.Exceptions.UserNotFoundException;

@ControllerAdvice
public class ErrorHandler {
  // username not found
  @ExceptionHandler(UserNotFoundException.class)
  public ResponseEntity<CommonResponse<String>> handleUserNotFound(UserNotFoundException excep) {
    CommonResponse<String> response = new CommonResponse<>(excep.getLocalizedMessage(), false);
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
  }

  // bad credentials
  @ExceptionHandler(BadCredentialsException.class)
  public ResponseEntity<CommonResponse<String>> handleBadCredentials(BadCredentialsException excep) {
    CommonResponse<String> response = new CommonResponse<>("Invalid Credentials", false);
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
  }

  // invalid refresh token
  @ExceptionHandler(InvalidRefreshTokenException.class)
  public ResponseEntity<CommonResponse<String>> handleInvalidRefreshToken(InvalidRefreshTokenException excep) {
    CommonResponse<String> response = new CommonResponse<>(excep.getLocalizedMessage(), false);
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
  }

  // illegal arguments
  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<CommonResponse<String>> handleIllegalArgument(IllegalArgumentException excep) {
    CommonResponse<String> response = new CommonResponse<>(excep.getLocalizedMessage(), false);
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
  }

  // wrong payload data
  @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
  public ResponseEntity<CommonResponse<String>> handleWrongMediaType(HttpMediaTypeNotSupportedException excep) {
    CommonResponse<String> response = new CommonResponse<>(excep.getLocalizedMessage(), false);
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  public ResponseEntity<CommonResponse<String>> handleDataIntegrityViolation(DataIntegrityViolationException excep) {
    CommonResponse<String> response = new CommonResponse<>(excep.getLocalizedMessage(), false);
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
  }

  @ExceptionHandler(InvalidDataAccessApiUsageException.class)
  public ResponseEntity<CommonResponse<String>> handlenvalidDataAccessApiUsage(
      InvalidDataAccessApiUsageException excep) {
    CommonResponse<String> response = new CommonResponse<>(excep.getLocalizedMessage(), false);
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
  }

  // wrong form data
  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<CommonResponse<String>> handleIllegalFormData(HttpMessageNotReadableException excep) {
    CommonResponse<String> response = new CommonResponse<>(excep.getLocalizedMessage(), false);
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
  }

  // generic exception handler
  @ExceptionHandler(Exception.class)
  public ResponseEntity<CommonResponse<String>> handleGenericException(Exception excep) {
    CommonResponse<String> response = new CommonResponse<>("Unexpected Error", false);
    return ResponseEntity.status(500).body(response);
  }
}

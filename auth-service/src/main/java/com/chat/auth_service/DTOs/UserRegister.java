package com.chat.auth_service.DTOs;

import jakarta.validation.constraints.*;
import lombok.*;

@RequiredArgsConstructor
@Getter
@Setter
@Builder
public class UserRegister {
  @NotBlank(message = "Username is required")
  @NonNull
  @Size(min = 3, max = 20, message = "Username must be between 3 and 20 characters")
  @Pattern(regexp = "^[a-zA-Z][a-zA-Z0-9._]{2,29}$", message = "Username must only contain alphabets, numbers, underscores(_) or dots(.)")
  private String username;

  @NotBlank(message = "Name is required")
  @NonNull
  @Size(min = 3, max = 50, message = "Name must be at most 50 characters long")
  @Pattern(regexp = "^[a-zA-Z ]{3,80}$", message = "Name must only contain alphabets and spaces")
  private String name;

  @NotBlank(message = "Email is required")
  @NonNull
  @Size(max = 100, message = "Email must be at most 100 characters long")
  @Email(message = "Email should be valid")
  private String email;

  @NotBlank(message = "Password is required")
  @NonNull
  @Size(min = 8, message = "Password must be at least 8 characters long")
  private String password;
}

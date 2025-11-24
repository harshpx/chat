package com.chat.auth_service.DTOs;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@RequiredArgsConstructor
@Builder
public class UserLogin {
  @NonNull
  @NotBlank(message = "Identifier is required")
  @Size(min = 3, max = 50, message = "Identifier must be between 3 and 50 characters")
  private String identifier;

  @NonNull
  @NotBlank(message = "Password is required")
  @Size(min = 8, message = "Password must be at least 8 characters long")
  private String password;
}

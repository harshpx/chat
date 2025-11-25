package com.chat.auth_service.DTOs;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@RequiredArgsConstructor
public class UserAccessToken {
  @NonNull
  @NotBlank(message = "Access token cannot be blank")
  private String accessToken;

  private String userId;
}

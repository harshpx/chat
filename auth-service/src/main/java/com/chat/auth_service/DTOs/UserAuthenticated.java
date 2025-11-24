package com.chat.auth_service.DTOs;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserAuthenticated {
  private String id;
  private String username;
  private String name;
  private String email;
  private String avatarUrl;
  private String bio;
  private long createdAt;
  private String accessToken;
}

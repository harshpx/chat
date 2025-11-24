package com.chat.auth_service.Entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "refresh_tokens")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefreshToken {
  @Id
  @NonNull
  @Column(nullable = false, updatable = false)
  private String token;

  @NonNull
  @Column(nullable = false)
  private String userId;

  @Column(nullable = false)
  private long expiry;

  @PrePersist
  protected void onCreate() {
    this.expiry = System.currentTimeMillis() + 604800000; // 7 days
  }
}

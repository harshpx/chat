package com.chat.auth_service.Entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_status")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserStatus {
  @Id
  @Column(nullable = false, updatable = false)
  private String userId;

  @OneToOne(fetch = FetchType.LAZY)
  @MapsId
  @JoinColumn(name = "userId")
  private User user;

  @Column(nullable = false)
  @Builder.Default
  private Boolean online = false;

  @Column(nullable = false)
  @Builder.Default
  private long lastSeen = System.currentTimeMillis();

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  @Builder.Default
  private Visibility visibility = Visibility.Everyone;

}

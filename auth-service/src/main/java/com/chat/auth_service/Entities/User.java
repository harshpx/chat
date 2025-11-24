package com.chat.auth_service.Entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(name = "users", indexes = {
    @Index(name = "idx_username", columnList = "username"),
    @Index(name = "idx_email", columnList = "email")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private String id;

  @NotBlank(message = "Username is required")
  @Size(min = 3, max = 20, message = "Username must be between 3 and 20 characters")
  @Pattern(regexp = "^[a-zA-Z][a-zA-Z0-9._]{2,29}$", message = "Username must only contain alphabets, numbers, underscores(_) or dots(.)")
  @Column(nullable = false, unique = true, length = 20)
  private String username;

  @NotBlank(message = "Name is required")
  @Size(min = 3, max = 50, message = "Name must be at most 50 characters long")
  @Pattern(regexp = "^[a-zA-Z ]{3,80}$", message = "Name must only contain alphabets and spaces")
  @Column(nullable = false, length = 80)
  private String name;

  @NotBlank(message = "Email is required")
  @Size(max = 50, message = "Email must be at most 50 characters long")
  @Email(message = "Email should be valid")
  @Column(nullable = false, unique = true, length = 50)
  private String email;

  @NotBlank(message = "Password is required")
  @Size(min = 8, message = "Password must be at least 8 characters long")
  @Column(nullable = false)
  private String password;

  @Column(length = 300)
  @Builder.Default
  private String avatarUrl = "https://i.imgur.com/8GO2mo5.png";

  @Column(length = 100)
  private String bio;

  @Column(nullable = false, updatable = false)
  private long createdAt;

  @Column(nullable = false)
  private long updatedAt;

  @PrePersist
  protected void onCreate() {
    long now = System.currentTimeMillis();
    createdAt = now;
    updatedAt = now;
  }

  @PreUpdate
  protected void onUpdate() {
    updatedAt = System.currentTimeMillis();
  }
}
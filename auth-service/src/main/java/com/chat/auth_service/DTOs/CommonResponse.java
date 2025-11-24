package com.chat.auth_service.DTOs;

import lombok.*;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CommonResponse<T> {
  private T data;
  private boolean success;
  @Builder.Default
  private long timestamp = System.currentTimeMillis();

  public CommonResponse(T data) {
    this.data = data;
    this.success = true;
    this.timestamp = System.currentTimeMillis();
  }

  public CommonResponse(T data, boolean success) {
    this.data = data;
    this.success = success;
    this.timestamp = System.currentTimeMillis();
  }
}

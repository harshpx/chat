package com.chat.gateway.Configs;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

@Component
public class JwtAuthFilter implements GlobalFilter {
  @Autowired
  private JwtService jwtService;

  private static final List<String> PUBLIC_PATHS = List.of("/auth/login", "/auth/register",
      "/auth/refresh", "/auth/logout");

  private AntPathMatcher pathMatcher = new AntPathMatcher();

  @SuppressWarnings("null")
  @Override
  public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
    String path = exchange.getRequest().getURI().getPath();
    // Allow public paths
    for (String publicPath : PUBLIC_PATHS) {
      boolean isMatch = pathMatcher.match(publicPath, path);
      if (isMatch) {
        return chain.filter(exchange);
      }
    }

    // Check for Authorization header
    String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
    if (authHeader == null || !authHeader.startsWith("Bearer ")) {
      exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
      return exchange.getResponse().setComplete();
    }

    String token = authHeader.substring(7);
    if (!jwtService.validateToken(token)) {
      exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
      return exchange.getResponse().setComplete();
    }

    String userId = jwtService.extractUserId(token);

    ServerHttpRequest mutatedRequest = exchange.getRequest().mutate().header("x-user-id", userId).build();
    ServerWebExchange mutatedExchange = exchange.mutate().request(mutatedRequest).build();

    return chain.filter(mutatedExchange);
  }
}
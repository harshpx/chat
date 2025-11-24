package com.chat.auth_service.Services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

import com.chat.auth_service.DataRepos.UserRepo;
import com.chat.auth_service.Entities.User;
import com.chat.auth_service.Exceptions.UserNotFoundException;

@Service
public class CustomUserDetailsService implements UserDetailsService {
  @Autowired
  private UserRepo repo;

  @Override
  public UserDetails loadUserByUsername(String identifier) {
    User user = repo
        .findByUsername(identifier)
        .or(() -> repo.findByEmail(identifier))
        .orElseThrow(() -> new UserNotFoundException("User not found"));
    return new CustomUserDetails(user);
  }
}

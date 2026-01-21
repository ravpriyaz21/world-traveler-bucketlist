package com.example.worldmap.service;

import com.example.worldmap.dto.UserUpdateDto;
import com.example.worldmap.model.User;
import com.example.worldmap.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder encoder;

    public User createUser(String username, String rawPassword, String homeCountry, String themeColor) {
        log.info("event=user_create_attempt username={} homeCountry={} themeColor={}", username, homeCountry, themeColor);
        User user = User.builder()
                .username(username)
                .passwordHash(encoder.encode(rawPassword))
                .homeCountry(homeCountry)
                .themeColor(themeColor)
                .build();
        User saved = userRepository.save(user);
        log.info("event=user_create_success userId={} username={}", saved.getId(), saved.getUsername());
        return saved;
    }

    public User updateUser(User user, UserUpdateDto dto) {
        log.info("event=user_update_attempt userId={} username={} homeCountry={} themeColor={}",
                user.getId(), user.getUsername(), dto.getHomeCountry(), dto.getThemeColor());
        if (dto.getHomeCountry() != null) {
            user.setHomeCountry(dto.getHomeCountry());
        }
        if (dto.getThemeColor() != null) {
            user.setThemeColor(dto.getThemeColor());
        }
        User saved = userRepository.save(user);
        log.info("event=user_update_success userId={} username={}", saved.getId(), saved.getUsername());
        return saved;
    }

    public User getByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

		@Override
		public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
			com.example.worldmap.model.User u = userRepository.findByUsername(username)
					.orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
		
			// If you don't have roles yet, keep it simple:
			return new org.springframework.security.core.userdetails.User(
					u.getUsername(),
					u.getPasswordHash(),   // <-- adjust to your actual password field name
					List.of(new SimpleGrantedAuthority("ROLE_USER"))
			);
		}
    /*public UserDetails loadUserByUsername(String username) {
        User user = getByUsername(username);
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPasswordHash(),
                Collections.emptyList()
        );
    } */
}
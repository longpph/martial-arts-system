package com.martialartssystem.security;

import com.martialartssystem.model.iam.User;
import com.martialartssystem.repository.iam.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        if (email == null || email.isBlank()) {
            throw new UsernameNotFoundException("Email đăng nhập không được để trống.");
        }
        User user = userRepository.findByEmailIgnoreCaseWithRoles(email.trim())
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản với email: " + email));
        return new CustomUserDetails(user);
    }

    @Transactional(readOnly = true)
    public Optional<CustomUserDetails> loadUserById(Long userId) {
        if (userId == null) {
            return Optional.empty();
        }
        return userRepository.findByIdWithRoles(userId)
                .map(CustomUserDetails::new);
    }
}

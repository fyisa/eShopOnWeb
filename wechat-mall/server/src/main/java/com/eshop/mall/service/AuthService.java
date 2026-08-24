package com.eshop.mall.service;

import com.eshop.mall.domain.User;
import com.eshop.mall.dto.AuthResponse;
import com.eshop.mall.dto.LoginRequest;
import com.eshop.mall.dto.RegisterRequest;
import com.eshop.mall.dto.UserProfileResponse;
import com.eshop.mall.exception.BizException;
import com.eshop.mall.repo.UserRepository;
import com.eshop.mall.security.JwtService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new BizException("用户名已存在");
        }
        User user = new User();
        user.setUsername(request.username());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setNickname(request.nickname() == null || request.nickname().isBlank()
                ? request.username()
                : request.nickname());
        user.setRole("USER");
        userRepository.save(user);
        return toAuth(user);
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new BizException(401, "用户名或密码错误"));
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BizException(401, "用户名或密码错误");
        }
        return toAuth(user);
    }

    public User currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof User user)) {
            throw new BizException(401, "请先登录");
        }
        return userRepository.findById(user.getId())
                .orElseThrow(() -> new BizException(401, "请先登录"));
    }

    public UserProfileResponse profile() {
        return UserProfileResponse.from(currentUser());
    }

    private AuthResponse toAuth(User user) {
        return new AuthResponse(jwtService.createToken(user.getId(), user.getUsername()), UserProfileResponse.from(user));
    }
}

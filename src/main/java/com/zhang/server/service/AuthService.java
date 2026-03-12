package com.zhang.server.service;

import cn.hutool.captcha.LineCaptcha;
import cn.hutool.captcha.CaptchaUtil;
import com.zhang.server.dto.request.LoginRequest;
import com.zhang.server.dto.request.RegisterRequest;
import com.zhang.server.dto.response.LoginResponse;
import com.zhang.server.entity.User;
import com.zhang.server.exception.BusinessException;
import com.zhang.server.repository.UserRepository;
import com.zhang.server.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    // 内存存储验证码（生产环境建议用 Redis）
    private final Map<String, String> captchaStore = new ConcurrentHashMap<>();

    /**
     * 生成图形验证码
     */
    public Map<String, String> generateCaptcha() {
        LineCaptcha captcha = CaptchaUtil.createLineCaptcha(130, 48, 4, 50);
        String captchaId = UUID.randomUUID().toString();
        String code = captcha.getCode();

        // 👇 加上这一行：直接把验证码打印在 IDEA 控制台
        System.out.println("====== 测试验证码: [" + code + "] ======");

        String imageBase64 = captcha.getImageBase64Data();

        // 存储验证码（5分钟后过期可用定时清理或Redis TTL）
        captchaStore.put(captchaId, code.toLowerCase());

        return Map.of(
                "captchaId", captchaId,
                "image", imageBase64
        );
    }

    /**
     * 校验验证码
     */
    private void validateCaptcha(String captchaId, String captcha) {
        String storedCode = captchaStore.remove(captchaId);
        if (storedCode == null) {
            throw new BusinessException("验证码已过期，请重新获取");
        }
        if (!storedCode.equals(captcha.toLowerCase())) {
            throw new BusinessException("验证码错误");
        }
    }

    /**
     * 注册
     */
    public void register(RegisterRequest request) {
        // 校验验证码
        validateCaptcha(request.getCaptchaId(), request.getCaptcha());

        // 检查用户名是否已存在
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException("用户名已存在");
        }

        // 创建用户
        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .build();

        userRepository.save(user);
    }

    /**
     * 登录
     */
    public LoginResponse login(LoginRequest request) {
        // 校验验证码
        validateCaptcha(request.getCaptchaId(), request.getCaptcha());

        // 查找用户
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BusinessException("用户名或密码错误"));

        // 校验密码
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        // 生成 Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());

        return LoginResponse.builder()
                .token(token)
                .userId(user.getId())
                .username(user.getUsername())
                .build();
    }
}

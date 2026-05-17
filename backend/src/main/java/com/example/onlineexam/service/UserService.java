package com.example.onlineexam.service;

import com.example.onlineexam.dto.*;
import com.example.onlineexam.entity.Role;
import com.example.onlineexam.entity.User;
import com.example.onlineexam.entity.UserSession;
import com.example.onlineexam.exception.BusinessException;
import com.example.onlineexam.exception.ErrorCode;
import com.example.onlineexam.repository.RoleRepository;
import com.example.onlineexam.repository.UserRepository;
import com.example.onlineexam.repository.UserSessionRepository;
import com.example.onlineexam.util.JwtUtil;
import com.example.onlineexam.util.PasswordUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

// 用户服务，负责用户注册、登录、登出及会话管理。
@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserRepository userRepository;
    private final UserSessionRepository userSessionRepository;
    private final RoleRepository roleRepository;
    private final PasswordUtil passwordUtil;
    private final JwtUtil jwtUtil;
    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper redisObjectMapper; // 将UserDTO转换为Map<String, Object>
    private final UserDtoConverter dtoConverter; // 转换工具类
    
    // 用户注册功能
    @Transactional
    public void register(RegisterRequest request) {
        // 检查用户姓名是否为空
        if (request.getName()==null||request.getName().isBlank()) {
            throw new BusinessException(ErrorCode.PASSWORD_BLANK, "姓名不能为空");
        }
        // 检查用户名是否已存在
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException(1001, "用户名已存在");
        }
        
        // 检查邮箱是否已存在
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException(1002, "邮箱已被注册");
        }
        
        // 检查手机号是否已存在
        if (request.getPhone() != null && !request.getPhone().isEmpty()) {
            if (userRepository.existsByPhone(request.getPhone())) {
                throw new BusinessException(1003, "手机号已被注册");
            }
        }
        
        // 生成盐值和加密密码
        String salt = passwordUtil.generateSalt();
        String hashedPassword = passwordUtil.hashPassword(request.getPassword(), salt);
        
        // 创建用户
        User user = new User();
        user.setName(request.getName());
        user.setUsername(request.getUsername());
        user.setPassword(hashedPassword);
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setSalt(salt);
        user.setIsActive(true);
        
        // 为新用户分配普通用户角色
        Optional<Role> userRole = roleRepository.findByRoleCode("USER");
        if (userRole.isPresent()) {
            Set<Role> roles = new HashSet<>();
            roles.add(userRole.get());
            user.setRoles(roles);
        } else {
            throw new BusinessException(1007, "系统配置错误：未找到普通用户角色");
        }
        
        userRepository.save(user);
    }
    
    // 用户登录功能
    @Transactional
    public AuthResponse login(LoginRequest request, String ipAddress, String userAgent) {
        boolean rememberMe = Boolean.TRUE.equals(request.getRememberMe());
        long ttlSeconds = rememberMe ? jwtUtil.getRememberExpiration() : jwtUtil.getExpiration();

        // 验证验证码（只有在提供验证码时才验证）
        if (request.getCaptcha() != null && !request.getCaptcha().isEmpty()) {
            String captchaKey = "captcha:" + request.getCaptchaId();
            String storedCaptcha = redisTemplate.opsForValue().get(captchaKey);
            
            if (storedCaptcha == null || !storedCaptcha.equalsIgnoreCase(request.getCaptcha())) {
                throw new BusinessException(1004, "验证码错误或已过期");
            }
            
            // 删除验证码
            redisTemplate.delete(captchaKey);
        }
        
        // 查找用户（支持用户名和手机号登录）
        User user = null;
        if (request.getUsername() != null && !request.getUsername().isEmpty()) {
            // 先尝试按用户名查找
            user = userRepository.findByUsername(request.getUsername()).orElse(null);
            
            // 如果按用户名找不到，且用户名看起来像手机号，则按手机号查找
            if (user == null && request.getUsername().matches("^1[3-9]\\d{9}$")) {
                user = userRepository.findByPhone(request.getUsername()).orElse(null);
            }
        }
        
        if (user == null) {
            throw new BusinessException(1005, "用户名或密码错误");
        }
        
        // 验证密码（只有在提供密码时才验证）
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            if (!passwordUtil.verifyPassword(request.getPassword(), user.getSalt(), user.getPassword())) {
                throw new BusinessException(1005, "用户名或密码错误");
            }
        }
        
        // 检查用户是否被禁用
        if (!user.getIsActive()) {
            throw new BusinessException(1006, "用户已被禁用");
        }
        
        // 并发会话控制：普通模式单会话；记住我最多 3 个会话
        handleConcurrentSessions(user.getId(), !rememberMe);
        
        // 更新最后登录时间
        user.setLastLoginTime(LocalDateTime.now());
        userRepository.save(user);
        
        // 生成令牌
        // 生成 JWT Token（携带自定义过期时间）
        String token = jwtUtil.generateToken((long) user.getId(), ttlSeconds);
        // 转换为 DTO（剥离关联对象）
        UserLoginDTO userDTO = dtoConverter.convertToLoginDTO(user);

        // 转换 DTO 为 Map（无循环关联，不会栈溢出）
        Map<String, Object> userStore = redisObjectMapper.convertValue(
                userDTO,
                new TypeReference<Map<String, Object>>() {}
        );

        // 存储会话至 Redis（使用同样的 TTL）
        jwtUtil.storeSessionInRedis(token, userStore, ttlSeconds);
        // 保存会话信息（记住我时将 token 写入 refresh_token 供前端持久化）
        saveUserSession(user.getId(), token, rememberMe ? token : null, ipAddress, userAgent, ttlSeconds);

        // 构建响应
        AuthResponse response = new AuthResponse();
        response.setToken(token);
        response.setRememberMe(rememberMe);
        
        AuthResponse.UserInfo userInfo = new AuthResponse.UserInfo();
        userInfo.setId(user.getId());
        userInfo.setName(user.getName());
        userInfo.setUsername(user.getUsername());
        userInfo.setEmail(user.getEmail());
        userInfo.setCreateTime(user.getCreateTime().toString());
        userInfo.setLastLoginTime(user.getLastLoginTime() != null ? user.getLastLoginTime().toString() : "");
        
        // 设置用户角色信息
        if (user.getRoles() != null && !user.getRoles().isEmpty()) {
            var role = user.getRoles().iterator().next();
            userInfo.setRole(role.getRoleCode());
            userInfo.setRoleName(role.getRoleName());
        }
        
        response.setUserInfo(userInfo);
        
        return response;
    }
    
    /**
     * 处理并发会话，并同步失效 Redis 中的旧 Token
     *
     * @param singleSession true=普通模式仅保留即将创建的新会话；false=记住我模式最多 3 个
     */
    private void handleConcurrentSessions(Long userId, boolean singleSession) {
        LocalDateTime now = LocalDateTime.now();
        List<UserSession> activeSessions = userSessionRepository.findActiveSessionsByUserId(userId, now);

        if (singleSession) {
            invalidateSessions(activeSessions);
            return;
        }

        if (activeSessions.size() >= 3) {
            activeSessions.stream()
                    .min(Comparator.comparing(UserSession::getCreateTime))
                    .ifPresent(this::invalidateSession);
        }
    }

    private void invalidateSessions(List<UserSession> sessions) {
        for (UserSession session : sessions) {
            invalidateSession(session);
        }
    }

    private void invalidateSession(UserSession session) {
        jwtUtil.inValidate(session.getSessionToken());
        session.setIsActive(false);
        userSessionRepository.save(session);
    }

    /**
     * 保存用户会话，expiresAt 与 JWT/Redis TTL 保持一致（秒）
     */
    private void saveUserSession(Long userId, String token, String refreshToken,
                                 String ipAddress, String userAgent, long ttlSeconds) {
        UserSession session = new UserSession();
        session.setUserId(userId);
        session.setSessionToken(token);
        session.setRefreshToken(refreshToken);
        session.setIpAddress(ipAddress);
        session.setUserAgent(userAgent);
        session.setIsActive(true);
        session.setExpiresAt(LocalDateTime.now().plusSeconds(ttlSeconds));
        userSessionRepository.save(session);
    }
    
    /**
     * 退出登录
     */
    @Transactional
    public void logout(String token) {
        jwtUtil.inValidate(token);
        UserSession session = userSessionRepository.findBySessionToken(token)
                .orElse(null);
        
        if (session != null) {
            session.setIsActive(false);
            userSessionRepository.save(session);
        }
    }
}

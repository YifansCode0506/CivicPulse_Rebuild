package com.civicpulse.backend;

import java.sql.SQLException;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service // 表示处理业务逻辑的类，由 Spring 管理。
public class AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String dummyHash;

    public AuthenticationService(
        UserRepository userRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.dummyHash =
            passwordEncoder.encode("unused-login-placeholder");
    }

    public Optional<AuthenticatedUser> authenticate(
        String email,
        String password
    ) throws SQLException {
        var storedUser = userRepository.findByEmail(email);

        String hashToCheck = dummyHash;
        if (storedUser.isPresent()) {
            hashToCheck = storedUser.orElseThrow().passwordHash();
        }

        boolean passwordMatches =
            passwordEncoder.matches(password, hashToCheck); // 检查密码，不能用“重新生成哈希后比较字符串”的方式代替。

        if (storedUser.isEmpty() || !passwordMatches) { // 表示“或者”：账号不存在，或者密码不匹配，都返回空结果。
            return Optional.empty();
        } // 验证成功时，只返回编号、邮箱和角色。

        var user = storedUser.orElseThrow();

        return Optional.of(new AuthenticatedUser(
            user.id(),
            user.email(),
            user.role()
        ));
    }
}
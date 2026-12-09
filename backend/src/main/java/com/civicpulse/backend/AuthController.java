package com.civicpulse.backend;

import jakarta.validation.Valid;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController { // 与类同名。Spring 创建控制器时，会把之前配置好的 PasswordEncoder 传进来。这叫“依赖注入”。

    private final PasswordEncoder passwordEncoder;

    public AuthController(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/api/auth/register") // 接收 POST 请求。之前的 GET 用于读取活动；这里使用 POST 提交注册数据。
    public ResponseEntity<Map<String, String>> register( // 同时设置响应的状态码和返回内容。
        @Valid @RequestBody RegisterRequest request, // 把请求中的 JSON 转成 RegisterRequest。
        BindingResult validation // 执行你定义的输入规则，并让我们检查是否有错误。
    ) throws SQLException {
        if (validation.hasErrors()) {
            return ResponseEntity.badRequest().body(
                Map.of("message", "Invalid email or password.")
            );
        }

        String email = request.email().toLowerCase(Locale.ROOT);
        String passwordHash = passwordEncoder.encode(request.password());

        try (
            var connection = DriverManager.getConnection(
                "jdbc:sqlite:civicpulse.db"
            );
            var statement = connection.prepareStatement("""
                INSERT INTO users (email, password_hash, role)
                VALUES (?, ?, 'USER')
                ON CONFLICT(email) DO NOTHING 
                """)
        ) {
            statement.setString(1, email);
            statement.setString(2, passwordHash);

            int insertedCount = statement.executeUpdate();

            if (insertedCount == 0) {
                return ResponseEntity.status(409).body(
                    Map.of("message", "Unable to register with these details.")
                );
            }
        }

        return ResponseEntity.status(201).body(
            Map.of("message", "Account created.")
        );
    }
}
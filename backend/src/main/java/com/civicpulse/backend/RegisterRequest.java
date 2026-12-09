package com.civicpulse.backend;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
    @NotBlank(message = "Email is required.") // 不能缺失、为空字符串或全是空白
    @Email(message = "Email must be valid.") // 检查邮箱的基本格式，不证明邮箱真实存在
    @Size(max = 254, message = "Email must not exceed 254 characters.") // 限制长度
    String email,

    @NotBlank(message = "Password is required.")
    @Size(
        min = 15,
        max = 128,
        message = "Password must be between 15 and 128 characters." // 规则不满足时使用的错误提示
    )
    String password
) {}
package com.civicpulse.backend;

public record AuthenticatedUser(
    long id,
    String email,
    String role
) {}

// 它表示密码验证通过后的用户身份。与 StoredUser 相比，这里没有密码哈希，后续返回用户信息时可以使用这个类型。
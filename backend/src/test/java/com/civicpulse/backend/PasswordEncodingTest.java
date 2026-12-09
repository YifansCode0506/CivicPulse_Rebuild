package com.civicpulse.backend;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordEncodingTest {

    @Test
    void verifiesPasswords() {
        // var encoder = new Pbkdf2PasswordEncoder(
        //     "",
        //     16,
        //     600_000,
        //     Pbkdf2PasswordEncoder.SecretKeyFactoryAlgorithm.PBKDF2WithHmacSHA256
        // );
        var encoder = new PasswordConfig().passwordEncoder(); //创建配置对象，再调用它的 passwordEncoder() 方法，取得密码工具。
        

        String password = "ExamplePassword123!";
        String hash = encoder.encode(password); //生成密码哈希，保存到 hash 变量。

        assertNotEquals(password, hash); // 存结果不等于明文密码
        assertTrue(encoder.matches(password, hash)); // 正确密码应该匹配
        assertFalse(encoder.matches("WrongPassword123!", hash)); //错误密码不应该匹配
    }
}
package com.civicpulse.backend;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;

@Configuration // 告诉 Spring，这是一个配置类。
public class PasswordConfig {

    @Bean //让 Spring 调用这个方法，并管理它返回的对象。这个被管理的对象叫 Bean。
    public PasswordEncoder passwordEncoder() { //密码工具的接口，规定了 encode、matches 等操作；Pbkdf2PasswordEncoder 是它的一种具体实现。
        return new Pbkdf2PasswordEncoder(
            "",
            16,
            600_000,
            Pbkdf2PasswordEncoder.SecretKeyFactoryAlgorithm.PBKDF2WithHmacSHA256
        );
    }
    // 构造工具时的四个参数依次是：**不使用额外密钥**、**16 字节随机盐**、**600,000 次迭代**、**指定算法**。
    // 盐是工具自动生成的随机数据，会随结果保存；匹配时由工具处理。
    // 600_000 中的下划线只是方便阅读，数值仍是 600000。
}
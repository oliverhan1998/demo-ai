package com.sdcp;

import cn.hutool.crypto.digest.BCrypt;
import org.junit.jupiter.api.Test;

public class BCryptGenTest {

    @Test
    public void generateHash() {
        String admin123Hash = BCrypt.hashpw("admin123", BCrypt.gensalt());
        String user123Hash = BCrypt.hashpw("user123", BCrypt.gensalt());

        System.out.println("=== BCrypt Hash Results ===");
        System.out.println("admin123 hash: " + admin123Hash);
        System.out.println("user123  hash: " + user123Hash);

        // verify
        System.out.println("verify admin123: " + BCrypt.checkpw("admin123", admin123Hash));
        System.out.println("verify user123:  " + BCrypt.checkpw("user123", user123Hash));
    }
}

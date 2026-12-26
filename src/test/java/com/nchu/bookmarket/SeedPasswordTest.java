package com.nchu.bookmarket;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SeedPasswordTest {

    @Test
    void allSeedUserPasswordsAreBcryptHashesOfDemoPassword() throws IOException {
        String sql = Files.readString(Path.of("data.sql"), StandardCharsets.UTF_8);
        Matcher matcher = Pattern.compile("\\$2a\\$\\d{2}\\$[./A-Za-z0-9]{53}").matcher(sql);
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        int count = 0;
        while (matcher.find()) {
            String hash = matcher.group();
            count++;
            assertEquals(60, hash.length());
            assertTrue(hash.startsWith("$2a$"));
            assertTrue(encoder.matches("123456", hash), "hash should verify 123456");
            assertFalse(encoder.matches("not-the-demo-password", hash));
        }
        // 10 个初始化用户
        assertEquals(10, count);
        List<String> userLines = sql.lines().filter(line -> line.matches("^\\(\\d+, '[a-z_]+'.*$")).toList();
        assertEquals(10, userLines.size());
    }
}

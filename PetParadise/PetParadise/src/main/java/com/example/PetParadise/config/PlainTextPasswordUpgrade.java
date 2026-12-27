package com.example.PetParadise.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.regex.Pattern;

/** Hashes passwords saved before BCrypt was added, so those accounts can still sign in. */
@Component
public class PlainTextPasswordUpgrade implements ApplicationRunner {

    private static final Pattern BCRYPT_HASH = Pattern.compile("\\$2[aby]\\$\\d{2}\\$.{53}");

    private final JdbcTemplate jdbcTemplate;
    private final PasswordEncoder passwordEncoder;

    public PlainTextPasswordUpgrade(JdbcTemplate jdbcTemplate, PasswordEncoder passwordEncoder) {
        this.jdbcTemplate = jdbcTemplate;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        jdbcTemplate.queryForList("SELECT id, password FROM customer WHERE password IS NOT NULL").forEach(row -> {
            String password = (String) row.get("password");
            if (!BCRYPT_HASH.matcher(password).matches()) {
                jdbcTemplate.update("UPDATE customer SET password = ? WHERE id = ?",
                        passwordEncoder.encode(password), row.get("id"));
            }
        });
    }
}

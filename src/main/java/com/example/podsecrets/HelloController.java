package com.example.podsecrets;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {
    private static final Logger log = LoggerFactory.getLogger(HelloController.class);

    private final JdbcTemplate jdbcTemplate;
    private final String dbUrl;
    private final String dbUser;

    public HelloController(JdbcTemplate jdbcTemplate,
                           @Value("${spring.datasource.url}") String dbUrl,
                           @Value("${spring.datasource.username}") String dbUser) {
        this.jdbcTemplate = jdbcTemplate;
        this.dbUrl = dbUrl;
        this.dbUser = dbUser;
    }

    @GetMapping("/hello")
    public ResponseEntity<String> hello() {
        log.info("Endpoint /hello invoked");
        try {
            String dbTime = jdbcTemplate.queryForObject("select now()::text", String.class);
            return ResponseEntity.ok("DB url: " + dbUrl + ", DB user: " + dbUser + ", DB time: " + dbTime + "\n");
        } catch (DataAccessException e) {
            String cause = e.getMostSpecificCause().getMessage();
            log.error("DB call failed for user {}: {}", dbUser, cause);
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("DB login failed: either the app or the DB pod wasn't restarted after the password change (" + cause + ")\n");
        }
    }
}

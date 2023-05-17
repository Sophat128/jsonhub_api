package com.example.jsonhubapi.config;


import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ScheduleSql {

    private final JdbcTemplate jdbcTemplate;
    public ScheduleSql(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Scheduled(fixedDelay = 60480000) // run every 1 week
    public void removeUnverifiedUsers() {
        jdbcTemplate.execute("SELECT remove_unverified_user()");
    }

    @Scheduled(fixedDelay = 60) // run every 60
    public void removeIsNotFavourite() {
        jdbcTemplate.execute("SELECT remove_is_not_favourite()");
    }

}


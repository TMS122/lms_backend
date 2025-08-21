package com.example.sms.Models;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class SessionScheduler {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Scheduled(cron = "0 0 6 * * *") // every day at 6:00 AM
    public void insertTodaySessions() {
        jdbcTemplate.execute("SELECT public.insert_today_sessions()");
        System.out.println("Scheduled job executed: insert_today_sessions");
    }
}

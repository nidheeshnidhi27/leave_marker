package com.example.leavemarker.model;

public class Leave {
    public String date;
    public String reason;
    public String status;
    public String userId;
    public long timestamp; // NEW

    public Leave() {}

    public Leave(String date, String reason, String status) {
        this.date = date;
        this.reason = reason;
        this.status = status;
        this.timestamp = System.currentTimeMillis();
    }
}
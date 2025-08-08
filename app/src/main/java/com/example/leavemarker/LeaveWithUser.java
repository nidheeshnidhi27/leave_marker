package com.example.leavemarker;

import com.example.leavemarker.model.Leave;

public class LeaveWithUser {
    public String userId;
    public Leave leave;
    public String timestampKey;

    public LeaveWithUser(String userId, Leave leave, String timestampKey) {
        this.userId = userId;
        this.leave = leave;
        this.timestampKey = timestampKey;
    }
}

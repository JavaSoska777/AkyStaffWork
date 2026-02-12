package ru.akydev.akystaffwork.database;

public class StaffUser {
    
    private String uuid;
    private String username;
    private long firstWork;
    private long lastWork;
    private long totalTime;
    private int bans;
    private int kicks;
    private int mutes;
    
    public StaffUser() {
        this.totalTime = 0;
        this.bans = 0;
        this.kicks = 0;
        this.mutes = 0;
    }
    
    public StaffUser(String uuid, String username) {
        this();
        this.uuid = uuid;
        this.username = username;
    }
    
    public String getUuid() {
        return uuid;
    }
    
    public void setUuid(String uuid) {
        this.uuid = uuid;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public long getFirstWork() {
        return firstWork;
    }
    
    public void setFirstWork(long firstWork) {
        this.firstWork = firstWork;
    }
    
    public long getLastWork() {
        return lastWork;
    }
    
    public void setLastWork(long lastWork) {
        this.lastWork = lastWork;
    }
    
    public long getTotalTime() {
        return totalTime;
    }
    
    public void setTotalTime(long totalTime) {
        this.totalTime = totalTime;
    }
    
    public void addTime(long time) {
        this.totalTime += time;
    }
    
    public int getBans() {
        return bans;
    }
    
    public void setBans(int bans) {
        this.bans = bans;
    }
    
    public void addBan() {
        this.bans++;
    }
    
    public int getKicks() {
        return kicks;
    }
    
    public void setKicks(int kicks) {
        this.kicks = kicks;
    }
    
    public void addKick() {
        this.kicks++;
    }
    
    public int getMutes() {
        return mutes;
    }
    
    public void setMutes(int mutes) {
        this.mutes = mutes;
    }
    
    public void addMute() {
        this.mutes++;
    }
    
    @Override
    public String toString() {
        return "StaffUser{" +
                "uuid='" + uuid + '\'' +
                ", username='" + username + '\'' +
                ", firstWork=" + firstWork +
                ", lastWork=" + lastWork +
                ", totalTime=" + totalTime +
                ", bans=" + bans +
                ", kicks=" + kicks +
                ", mutes=" + mutes +
                '}';
    }
}

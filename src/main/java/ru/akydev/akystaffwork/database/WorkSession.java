package ru.akydev.akystaffwork.database;

public class WorkSession {
    
    private int id;
    private String uuid;
    private long startTime;
    private long endTime;
    private long duration;
    
    public WorkSession() {
    }
    
    public WorkSession(String uuid, long startTime) {
        this.uuid = uuid;
        this.startTime = startTime;
    }
    
    public WorkSession(int id, String uuid, long startTime, long endTime, long duration) {
        this.id = id;
        this.uuid = uuid;
        this.startTime = startTime;
        this.endTime = endTime;
        this.duration = duration;
    }
    
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getUuid() {
        return uuid;
    }
    
    public void setUuid(String uuid) {
        this.uuid = uuid;
    }
    
    public long getStartTime() {
        return startTime;
    }
    
    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }
    
    public long getEndTime() {
        return endTime;
    }
    
    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }
    
    public long getDuration() {
        return duration;
    }
    
    public void setDuration(long duration) {
        this.duration = duration;
    }
    
    public void finishSession() {
        this.endTime = System.currentTimeMillis() / 1000;
        this.duration = this.endTime - this.startTime;
    }
    
    @Override
    public String toString() {
        return "WorkSession{" +
                "id=" + id +
                ", uuid='" + uuid + '\'' +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", duration=" + duration +
                '}';
    }
}

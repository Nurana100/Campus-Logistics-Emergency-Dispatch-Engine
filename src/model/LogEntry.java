//immutable
package model;

public class LogEntry {
    private int time;          
    private LogType type;
    private String message;

    public LogEntry(int time, LogType type, String message) {
        this.time = time;
        this.type = type;
        this.message = message;
    }

    public int getTime() { 
        return time; 
    }
    public LogType getType() { 
        return type; 
    }
    public String getMessage() { 
        return message; 
    }

    @Override
    public String toString() {
        return "[t=" + time + "] " + type + ": " + message;
    }
}
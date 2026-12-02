package system;

public interface Command {
    void execute();
    void undo();
    String describe();
    
}

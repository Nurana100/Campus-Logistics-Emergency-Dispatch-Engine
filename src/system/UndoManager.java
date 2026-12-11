package system;

import structures.ArrayStack;

public class UndoManager {

    private ArrayStack<Command> undoStack;
    private ArrayStack<Command> redoStack;

    public UndoManager() {
        undoStack = new ArrayStack<>();
        redoStack = new ArrayStack<>();
    }
    public void run(Command command) {
        command.execute();
        undoStack.push(command);
        redoStack.clear();
    }
    public boolean undo() {
        if (undoStack.isEmpty()) {
            return false;
        }

        Command command = undoStack.peek();
        command.undo();
        undoStack.pop();
        redoStack.push(command);

        return true;
    }
    public boolean redo() {
        if (redoStack.isEmpty()) {
            return false;
        }

        Command command = redoStack.peek();
        command.execute();
        redoStack.pop();
        undoStack.push(command);

        return true;
    }
    public boolean canUndo() {
        return !undoStack.isEmpty();
    }
    public boolean canRedo() {
        return !redoStack.isEmpty();
    }
    public Command peekUndo() {
        return undoStack.isEmpty() ? null : undoStack.peek();
    }
    public Command peekRedo() {
        return redoStack.isEmpty() ? null : redoStack.peek();
    }
    public int undoCount() {
        return undoStack.size();
    }
    public int redoCount() {
        return redoStack.size();
    }
}
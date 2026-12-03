package system;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class UndoManagerTest {

    private int value = 0;

    private Command createCommand(int amount) {
        return new Command() {

            @Override
            public void execute() {
                value += amount;
            }

            @Override
            public void undo() {
                value -= amount;
            }

            @Override
            public String describe() {
                return "Add " + amount;
            }
        };
    }
    @Test
    public void testRun() {
        UndoManager manager = new UndoManager();

        manager.run(createCommand(10));
        assertEquals(10, value);
        assertTrue(manager.canUndo());
        assertFalse(manager.canRedo());
    }

    @Test
    public void testUndo() {
        UndoManager manager = new UndoManager();

        manager.run(createCommand(10));
        manager.undo();
        assertEquals(0, value);
        assertFalse(manager.canUndo());
        assertTrue(manager.canRedo());
    }

    @Test
    public void testRedo() {
        UndoManager manager = new UndoManager();

        manager.run(createCommand(10));
        manager.undo();
        manager.redo();
        assertEquals(10, value);
        assertTrue(manager.canUndo());
        assertFalse(manager.canRedo());
    }

    @Test
    public void testEmptyStacks() {
        UndoManager manager = new UndoManager();

        assertFalse(manager.undo());
        assertFalse(manager.redo());
    }

    @Test
    public void testMultipleUndo() {
        UndoManager manager = new UndoManager();

        manager.run(createCommand(10));
        manager.run(createCommand(20));
        assertEquals(30, value);
        manager.undo();
        assertEquals(10, value);
        manager.undo();
        assertEquals(0, value);
    }

    @Test
    public void testClearRedoHistory() {
        UndoManager manager = new UndoManager();

        manager.run(createCommand(10));
        manager.undo();
        manager.run(createCommand(20));
        assertEquals(20, value);
        assertFalse(manager.canRedo());
    }
}
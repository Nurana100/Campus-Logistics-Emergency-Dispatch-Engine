package system;

import model.Student;

public class AddStudentCommand implements Command {

    private StudentIndex index;
    private Student student;
    private boolean applied;

    public AddStudentCommand(StudentIndex index, Student student) {
        this.index = index;
        this.student = student;
        this.applied = false;
    }

    public void execute() {
        applied = index.add(student);
    }

    public void undo() {
        if (applied) {
            index.remove(student.getId());
            applied = false;
        }
    }

    public String describe() {
        return "Add student " + student.getId();
    }

    public boolean wasApplied() {
        return applied;
    }
}
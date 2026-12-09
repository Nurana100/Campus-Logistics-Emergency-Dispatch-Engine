package system;

import model.Student;
import structures.AVLTree;
import structures.SinglyLinkedList;

public class StudentIndex {

    private AVLTree<String, Student> tree;

    public StudentIndex() {
        tree = new AVLTree<>();
    }

    public boolean add(Student student) {
        if (student == null) {
            return false;
        }
        return tree.insert(student.getId(), student);
    }

    public Student remove(String id) {
        return tree.delete(id);
    }

    public Student findById(String id) {
        if (id == null) {
            return null;
        }
        return tree.search(id);
    }

    public Student[] findAll() {
        SinglyLinkedList<Student> list = tree.inOrder();
        Student[] result = new Student[list.size()];
        int i = 0;
        while (!list.isEmpty()) {
            result[i] = list.removeFirst();
            i++;
        }
        return result;
    }

    public int size() {
        return tree.size();
    }
}
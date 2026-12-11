/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sdams.model;

import java.util.ArrayList;
import java.util.List;
import sdams.exception.ValidationException;

import sdams.util.FileUtil;
import sdams.util.Generator;
import sdams.util.UserManager;
import sdams.util.Validator;

/**
 *
 * @author xiaow
 */
public class ManageStudentServices implements UserManager {
    
    private static final String USER_FILE = "user.txt";
    private static final String BOOKING_FILE = "booking.txt";
    
    private final ArrayList<User> allUser = new ArrayList<>();  
    private final ArrayList<Student> allStudents = new ArrayList<>();
    private final ArrayList<String> allUserLines = new ArrayList<>();
    
    private String pendingId;
    private String pendingPassword;
    
    @Override
    public void loadUser() {
        allStudents.clear();
        allUserLines.clear();
        allUser.clear();
        FileUtil.read(USER_FILE, allUserLines, stu -> stu);
        for (String line : allUserLines) {          
            String[] parts = line.split("\\|", -1);
            if (parts.length < 7) continue;
            
            Student stu = Student.fromLine(line);            
            if (stu != null) {
                allStudents.add(stu);
                allUser.add(stu);
            } else {
                Staff s = Staff.fromUserLine(line);
                if (s != null) {
                    allUser.add(s);
                    continue;
                }
                Manager m = Manager.fromLine(line);
                if (m != null) {
                    allUser.add(m); 
                }
            }
        }
    }
    
    @Override
    public void addUser(String name, String email, String phoneNum) {
        clearPending();
        loadUser();
        String password = Generator.passwordGenerator();

        Validator.userValidator(name, email, password, phoneNum);
        Validator.dupEmailChecker(email, null, allUser);
        Validator.inputFieldChecker(new ArrayList<>(List.of(name, email, password, phoneNum)));

        String id = Generator.idGenerator("", USER_FILE);
        Student student = new Student(id, name, email, password, phoneNum, "Active");
        allUserLines.add(student.toLine());
        allStudents.add(student);

        if (!FileUtil.write(USER_FILE, allUserLines, s -> s)) {
            loadUser();
            throw new ValidationException("Failed to save new student. Please try again.");
        }

        this.pendingId = id;
        this.pendingPassword = password;
    }
    
    @Override
    public void updateUser(String id, String name, String email, String password, String phoneNum) {
        loadUser();
        Validator.userValidator(name, email, password, phoneNum);
        Validator.dupEmailChecker(email, id, allUser);
        Validator.inputFieldChecker(new ArrayList<>(List.of(name, email, password, phoneNum)));

        Student student = findById(id);
        if (student == null) throw new ValidationException("Student not found: " + id);

        student.setName(name);
        student.setEmail(email);
        student.setPassword(password);
        student.setPhoneNum(phoneNum);
        replaceUserLine(id, student.toLine());

        if (!FileUtil.write(USER_FILE, allUserLines, s -> s)) {
            loadUser();
            throw new ValidationException("Failed to save changes. Please try again.");
        }
    }
    
    @Override
    public void deleteUser(String id) {
        loadUser();
        Student student = findById(id);
        if (student == null) throw new ValidationException("Student not found: " + id);

        if (!student.isActive()) throw new ValidationException("Student is already inactive: " + id);

        if (hasActiveBookings(id)) {
            throw new ValidationException(
                    "Cannot deactivate this student.\n\n"
                    + "They still have active class bookings.\n"
                    + "Cancel or complete those bookings first.");
        }

        student.setStatus("Inactive");
        replaceUserLine(id, student.toLine());

        if (!FileUtil.write(USER_FILE, allUserLines, s -> s)) {
            loadUser();
            throw new ValidationException("Failed to save changes. Please try again.");
        }
    }
    
    private boolean hasActiveBookings(String studentId) {
        ArrayList<String> lines = new ArrayList<>();
        FileUtil.read(BOOKING_FILE, lines, s -> s);

        for (String l : lines) {
            String[] p = l.split("\\|", -1);
            if (p.length < 4) continue;
            if (!p[1].trim().equals(studentId)) continue;

            String status = p[3].trim();
            if (status.equalsIgnoreCase("Completed") || status.equalsIgnoreCase("Cancelled")) continue;
            return true;
        }
        return false;
    }
    
    public ArrayList<Student> getAllStudents() {
        return new ArrayList<>(allStudents);
    }

    public Student findById(String id) {
        for (Student stu : allStudents) {
            if (stu.getId().equals(id)) {
                return stu;
            }
        }
        return null;
    }

    public int count() {
        int n = 0;
        for (Student s : allStudents) {
            if (s.isActive()) n++;
        }
        return n;
    }
    
    private boolean replaceUserLine(String id, String newLine) {
        for (int i = 0; i < allUserLines.size(); i++) {
            String[] parts = allUserLines.get(i).split("\\|", -1);
            if (parts.length >= 7 && parts[0].trim().equals(id)) {
                allUserLines.set(i, newLine);
                return true;
            }
        }
        return false;
    }
    
    public String getPendingId() {
        return this.pendingId;
    }

    public String getPendingPassword() {
        return this.pendingPassword;
    }
    
    public void clearPending() {
        this.pendingId = null;
        this.pendingPassword = null;
    }
}

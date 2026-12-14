/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package sdams.model;

/**
 *
 * @author xiaow
 */

import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import sdams.exception.ValidationException;
import sdams.util.FileUtil;
import sdams.util.Generator;
import sdams.util.UserManager;
import sdams.util.Validator;

public class ManageStaffServices implements UserManager {

    private static final String USER_FILE  = "user.txt";
    private static final String STAFF_FILE = "staff.txt";
    private static final String CLASS_FILE = "class.txt";

    private final ArrayList<Staff> allStaff = new ArrayList<>();
    private final ArrayList<User> allUser = new ArrayList<>();
    private final ArrayList<String> allUserLines = new ArrayList<>();
    private final ArrayList<String> salaryLines = new ArrayList<>();
    
    private String pendingId;
    private String pendingPassword;

    @Override
    public void loadUser() {
        allStaff.clear();
        allUser.clear();
        allUserLines.clear();
        salaryLines.clear();
        
        FileUtil.read(STAFF_FILE, salaryLines, s -> s);
        FileUtil.read(USER_FILE, allUserLines, s -> s);
        
        for (String line : allUserLines) {
            Staff s = Staff.fromLines(line, salaryLines);
            
            if (s != null) {
                allStaff.add(s);  
                allUser.add(s);
            } else {
                Student stu = Student.fromLine(line);
                if (stu != null) {
                    allUser.add(stu);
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
        loadUser();
        String password = Generator.passwordGenerator();
        Validator.userValidator(name, email, password, phoneNum);
        Validator.dupEmailChecker(email, null, allUser); 
        Validator.inputFieldChecker(new ArrayList<>(List.of(name, email, password, phoneNum)));
        String id = Generator.idGenerator("", USER_FILE);

        this.pendingId = id;
        this.pendingPassword = password;
    }
    
    public String addStaff(String name, String email, String phone, String role, double salary) {
        try {
            addUser(name, email, phone);
        } catch (RuntimeException ex) {
            clearPending();
            JOptionPane.showMessageDialog(null,
                    ex.getMessage() == null ? "Validation failed." : ex.getMessage(),
                    "Validation", JOptionPane.ERROR_MESSAGE);
            return null;
        }

        if (salary < 0) {
            clearPending();
            JOptionPane.showMessageDialog(null,
                    "Salary must be 0 or greater.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }

        String id = pendingId;
        String password = pendingPassword;
        clearPending();

        String shortRole = normalizeRole(role);
        Staff staff = switch (shortRole) {
            case "Instructor" ->  new Instructor(id, name, email, password, phone, "Active", salary);
            case "Facilities" -> new FacOfficer(id, name, email, password, phone, "Active", salary);
            case "Attendance" -> new AttOfficer(id, name, email, password, phone, "Active", salary);
            case "Admin" -> new Admin(id, name, email, password, phone, "Active", salary); //CHANGED
            default -> new Instructor(id, name, email, password, phone, "Active", salary);
        };

        allStaff.add(staff);
        allUserLines.add(staff.toLine());
        salaryLines.add(staff.toSalaryLine());

        if (saveBothFiles()) {
            JOptionPane.showMessageDialog(null, "Staff created successfully!\n\nID: " + id + "\nPassword: " + password);
        } else {
            loadUser();
            return null;
        }       
        return id;
    }
    
    @Override
    public void updateUser(String id, String name, String email, String password, String phoneNum) {
        loadUser();
        // role cannot be edited
        Validator.userValidator(name, email, password, phoneNum);
        Validator.dupEmailChecker(email, id, allUser);
        Validator.inputFieldChecker(new ArrayList<>(List.of(name, email, password, phoneNum)));

        Staff staff = findById(id);
        if (staff == null) throw new ValidationException("Staff not found: " + id);

        staff.setName(name);
        staff.setEmail(email);
        staff.setPassword(password);
        staff.setPhoneNum(phoneNum);
        replaceUserLine(id, staff.toLine());
    }
    
    public void updateStaff(String id, String name, String email, String password, String phoneNum, double salary) {
        if (salary < 0) {
            throw new ValidationException("Salary must be 0 or greater.");
        }

        updateUser(id, name, email, password, phoneNum);
        
        Staff staff = findById(id);
        staff.setSalary(salary); 
        replaceSalaryLine(staff);
        
        if (!saveBothFiles()) {
            loadUser();
            throw new ValidationException("Failed to save changes. Please try again.");
        }
        
        if (saveBothFiles()) {
            JOptionPane.showMessageDialog(null, "Staff " + id + " updated successfully!");
        } 
        
        return;
    }

    @Override
    public void deleteUser(String id) {
        loadUser();
        Staff staff = findById(id);
        if (staff == null) throw new ValidationException("Staff not found: " + id);

        if (!staff.isActive()) throw new ValidationException("Staff is already inactive: " + id);

        if (staff instanceof Instructor && hasActiveClasses(id)) {
            throw new ValidationException(
                    "Cannot deactivate this instructor.\n\n"
                    + "They still have upcoming classes scheduled.\n"
                    + "Complete or cancel those classes first.");
        }
        
        staff.setStatus("Inactive");
        replaceUserLine(id, staff.toLine());

        if (!FileUtil.write(USER_FILE, allUserLines, s -> s)) {
            loadUser();
            throw new ValidationException("Failed to save changes. Please try again.");
        } else {
            JOptionPane.showMessageDialog(null, "Staff "+ id + " has been set to inactive.");
        }
    }
    private boolean hasActiveClasses(String instructorId) {
        ArrayList<String> lines = new ArrayList<>();
        FileUtil.read(CLASS_FILE, lines, s -> s);

        for (String l : lines) {
            String[] p = l.split("\\|", -1);
            if (p.length < 9) continue;
            if (!p[3].trim().equals(instructorId)) continue;

            String status = p[8].trim();
            if (status.equalsIgnoreCase("Completed") || status.equalsIgnoreCase("Cancelled")) continue;
            return true;
        }
        return false;
    }

    public ArrayList<Staff> getAllStaff() {
        return new ArrayList<>(allStaff);
    }

    public Staff findById(String id) {
        for (Staff s : allStaff) {
            if (s.getId().equals(id)) {
                return s;
            }
        }
        return null;
    }

    public int countByType(Class<? extends Staff> type) {
        int n = 0;
        for (Staff s : allStaff) {
            if (s.isActive() && type.isInstance(s)) { // only count active staff
                n++;
            }
        }
        return n;
    }

    private String normalizeRole(String role) {
        if (role == null) return "Instructor";
        String r = role.trim().toLowerCase();
        
        return switch (r) {
            case "instructor" -> "Instructor";
            case "facilities officer" -> "Facilities";
            case "attendance officer" -> "Attendance";
            case "admin" -> "Admin";
            default -> "Instructor";
        };
        
    }
    
    private void clearPending() {
        pendingId = null;
        pendingPassword = null;
    }

    private void replaceUserLine(String id, String newLine) {
        for (int i = 0; i < allUserLines.size(); i++) {
            String[] parts = allUserLines.get(i).split("\\|", -1);
            if (parts.length >= 7 && parts[0].trim().equals(id)) {
                allUserLines.set(i, newLine);
                return;
            }
        }
    }

    private void replaceSalaryLine(Staff staff) {
        for (int i = 0; i < salaryLines.size(); i++) {
            String[] p = salaryLines.get(i).split("\\|", -1);
            if (p.length >= 2 && p[0].trim().equals(staff.getId())) {
                salaryLines.set(i, staff.toSalaryLine());
                return;
            }
        }
        salaryLines.add(staff.toSalaryLine());// append if not found
    }
    
    private boolean saveBothFiles() { // make sure both files in sync
        ArrayList<String> userBackup  = new ArrayList<>();
        ArrayList<String> staffBackup = new ArrayList<>();
        FileUtil.read(USER_FILE,  userBackup,  s -> s);
        FileUtil.read(STAFF_FILE, staffBackup, s -> s);

        if (!FileUtil.write(USER_FILE, allUserLines, s -> s)) {
            // rollback both files
            FileUtil.write(USER_FILE,  userBackup,  s -> s);
            FileUtil.write(STAFF_FILE, staffBackup, s -> s);
            return false;
        }
        if (!FileUtil.write(STAFF_FILE, salaryLines, s -> s)) {
            // rollback both files
            FileUtil.write(USER_FILE,  userBackup,  s -> s);
            FileUtil.write(STAFF_FILE, staffBackup, s -> s);
            return false;
        }
        return true; 
    }
}
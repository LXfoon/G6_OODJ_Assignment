/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sdams.model;

import java.util.ArrayList;
import javax.swing.JComboBox;
import sdams.util.FileUtil;

/**
 *
 * @author User
 */
public class IssueRules {
    public static final String FILE = "facility_problem.txt";

    public static ArrayList<FacilityProblem> loadAll() {
        ArrayList<FacilityProblem> list = new ArrayList<>();
        FileUtil.read(FILE, list, FacilityProblem::fromLine);
        list.removeIf(p -> p == null);
        return list;
    }

    public static void saveAll(ArrayList<FacilityProblem> list) {
        FileUtil.write(FILE, list, FacilityProblem::toLine);
    }

    public static FacilityProblem findById(ArrayList<FacilityProblem> list, String id) {
        for (FacilityProblem p : list) {
            if (p.getProblemId().equals(id)) return p;
        }
        return null;
    }

    public static Equipment findEquipment(String id) {
        ArrayList<Equipment> eq = new ArrayList<>();
        FileUtil.read("equipment.txt", eq, Equipment::fromLine);
        for (Equipment e : eq) {
            if (e != null && e.getEquipmentId().equalsIgnoreCase(id.trim())) return e;
        }
        return null;
    }

    public static boolean selectCategory(JComboBox<String> cmb, String category) {
        for (int i = 0; i < cmb.getItemCount(); i++) {
            if (cmb.getItemAt(i).trim().equalsIgnoreCase(category.trim())) {
                cmb.setSelectedIndex(i);
                return true;
            }
        }
        return false;
    }

    public static boolean isPending(FacilityProblem p) {
        return p != null && p.getStatus() != null
                && p.getStatus().trim().equalsIgnoreCase("Pending");
    }

    // action = "update" or "delete". null = allowed, otherwise the reason.
    public static String whyNotChangeable(FacilityProblem p, String user, String action) {
        if (p == null) {
            return "This problem no longer exists.";
        }
        if (!isPending(p)) {
            return "Only Pending problems can be " + action + "d.\n"
                 + "This one is \"" + p.getStatus() + "\" and the facilities officer is already handling it.";
        }
        if (user == null || !user.equals(p.getReportedBy())) {
            return "You can only " + action + " problems that you reported.";
        }
        return null;
    }

    // One-time repair: makes every stored category equal to its equipment's category in equipment.txt
    public static void repairCategories() {
        ArrayList<Equipment> eqList = new ArrayList<>();
        FileUtil.read("equipment.txt", eqList, Equipment::fromLine);
        ArrayList<FacilityProblem> all = loadAll();
        boolean changed = false;
        for (FacilityProblem p : all) {
            String id = p.getEquipmentId();
            if (id == null || id.isEmpty() || id.equals("N/A")) continue;
            for (Equipment e : eqList) {
                if (e != null && e.getEquipmentId().equalsIgnoreCase(id.trim())) {
                    String real = e.getCategory().trim();
                    if (!real.equals(p.getCategory().trim())) {
                        p.setCategory(real);
                        changed = true;
                    }
                    break;
                }
            }
        }
        if (changed) saveAll(all);
    }
}

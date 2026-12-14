/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package sdams.gui;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.general.DefaultPieDataset;

import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.TreeMap;
import java.util.TreeSet;
import javax.swing.table.DefaultTableModel;
import sdams.model.AttendanceRecord;
import sdams.model.AttendanceRecord.AttStatus;
import sdams.model.ClassSession;
import sdams.model.Student;
import sdams.util.FileUtil;
import sdams.util.LoggedInChecker;
import sdams.util.ReportGenerator;

/**
 *
 * @author Foon
 */
public class AttReport extends javax.swing.JFrame implements ReportGenerator<AttendanceRecord>{
@Override
public void setVisible(boolean b){
    if(b && !LoggedInChecker.loginChecker(this)){
        return;
    }

    super.setVisible(b);
}
ArrayList<AttendanceRecord> allAtt = new ArrayList<>();
ArrayList<Student> allStudent = new ArrayList<>();
ArrayList<ClassSession> allClasses = new ArrayList<>();
TreeSet<String> studentLists = new TreeSet<>();
TreeSet<String> classLists = new TreeSet<>();
TreeMap<String, int[]> students = new TreeMap<>();
TreeMap<String, int[]> classes = new TreeMap<>();
    /**
     * Creates new form AttReport
     */
    public AttReport() {
        initComponents();
        setLocationRelativeTo(null);
        classTable.getColumnModel().getColumn(0).setPreferredWidth(20);
        classTable.getColumnModel().getColumn(3).setPreferredWidth(60);
        classTable.getColumnModel().getColumn(4).setPreferredWidth(30);
        loadData();
        populateFilters();
        applyFilter();
        
        classDropdown.addActionListener(e -> {
            Object selection = classDropdown.getSelectedItem();
            if(classDropdown.getSelectedItem().equals("All")){
                studentDropdown.setEnabled(true);
            } else {
                studentDropdown.setEnabled(false);
            }
            if (selection != null) applyFilter();
        });
        
        studentDropdown.addActionListener(e -> {
            Object selection = studentDropdown.getSelectedItem();
            if (selection != null) applyFilter();
            if(studentDropdown.getSelectedItem().equals("All")){
                classDropdown.setEnabled(true);
            }else{
                classDropdown.setEnabled(false);
            }
        });
    }
    
    private String getStudentName(String studentId){
        String studentName = "";
        for(Student s : allStudent){
            if(s.getId() == null) continue;
            
            if(s.getId().equalsIgnoreCase(studentId) && "Student".equalsIgnoreCase(s.getRole())){
                studentName = s.getName() == null ? "" : s.getName();
                break;
            }
        }
        return studentName;
    }
    
    private String getClassName(String classId){
        String className = "";
        for(ClassSession c : allClasses){
            if(c.getClassId() == null) continue;
            
            if(c.getClassId().equalsIgnoreCase(classId)){
                className = c.getClassName() == null ? "" : c.getClassName();
                break;
            }
        }
        return className;
    }
    
    private void getStatusCount(TreeMap<String, int[]> itemList, String itemId, AttendanceRecord a){
        if(!itemList.containsKey(itemId)){
            itemList.put(itemId, new int[]{0,0,0});
        }

        int[] selectedStatusCount = itemList.get(itemId);

        if(a.getStatus() == AttStatus.Present) {
            selectedStatusCount[0] ++;
        }else if(a.getStatus() == AttStatus.Late){
            selectedStatusCount[1] ++;
        } else if(a.getStatus() == AttStatus.Absent) {
            selectedStatusCount[2] ++;
        }
    }
    
    private void addClassRow(DefaultTableModel classModel){
        for(String classId : classes.keySet()){
            classModel.addRow(new Object[]{
                classId,
                getClassName(classId),
                classes.get(classId)[0],
                classes.get(classId)[1],
                classes.get(classId)[2]
            });
        }
    }
    
    private void addStudentRow(DefaultTableModel studentModel){
        for(String studentId : students.keySet()){
            studentModel.addRow(new Object[]{
                studentId,
                getStudentName(studentId),
                students.get(studentId)[0],
                students.get(studentId)[1],
                students.get(studentId)[2]
            });
        }
    }
    
    private void showPie(int present, int late, int absent) {
        DefaultPieDataset<String> data = new DefaultPieDataset<>();
        data.setValue("Present", present);
        data.setValue("Late", late);
        data.setValue("Absent", absent);

        JFreeChart chart = ChartFactory.createPieChart(null, data, true, true, false);
        ChartPanel panel = new ChartPanel(chart);
        panel.setPreferredSize(new java.awt.Dimension(300, 200));

        chartHolder.removeAll();
        chartHolder.setLayout(new java.awt.BorderLayout());
        chartHolder.add(panel, java.awt.BorderLayout.CENTER);
        chartHolder.revalidate();
        chartHolder.repaint();
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        bckBtn = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        classTable = new javax.swing.JTable();
        clearBtn = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        lateCountTxt = new javax.swing.JLabel();
        presentCountTxt = new javax.swing.JLabel();
        absentCountTxt = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        totalCountTxt = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        studentTable = new javax.swing.JTable();
        studentDropdown = new javax.swing.JComboBox<>();
        classDropdown = new javax.swing.JComboBox<>();
        chartHolder = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setText("Attendance Report");

        bckBtn.setText("Back to Main Menu");
        bckBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bckBtnActionPerformed(evt);
            }
        });

        classTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Class  ", "Present", "Late", "Absent"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(classTable);

        clearBtn.setText("Clear");
        clearBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                clearBtnActionPerformed(evt);
            }
        });

        jLabel2.setFont(new java.awt.Font("Segoe UI", 3, 14)); // NOI18N
        jLabel2.setText("Status Count:");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        jLabel3.setText("Present:");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        jLabel4.setText("Late:");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        jLabel5.setText("Absent:");

        lateCountTxt.setText("XXX");

        presentCountTxt.setText("XXX");

        absentCountTxt.setText("XXX");

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel6.setText("Total Attended:");

        totalCountTxt.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        totalCountTxt.setText("XXX");

        jLabel7.setFont(new java.awt.Font("Segoe UI", 3, 14)); // NOI18N
        jLabel7.setText("Class Reports:");

        jLabel8.setFont(new java.awt.Font("Segoe UI", 3, 14)); // NOI18N
        jLabel8.setText("Student Reports:");

        studentTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Student ", "Present", "Late", "Absent"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(studentTable);

        studentDropdown.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        classDropdown.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        chartHolder.setBackground(new java.awt.Color(204, 204, 255));

        javax.swing.GroupLayout chartHolderLayout = new javax.swing.GroupLayout(chartHolder);
        chartHolder.setLayout(chartHolderLayout);
        chartHolderLayout.setHorizontalGroup(
            chartHolderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );
        chartHolderLayout.setVerticalGroup(
            chartHolderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 200, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addGroup(layout.createSequentialGroup()
                                    .addComponent(jLabel3)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(presentCountTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(30, 30, 30))
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                    .addComponent(jLabel5)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(absentCountTxt, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                    .addComponent(jLabel4)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(lateCountTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 93, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addComponent(jLabel6)
                            .addComponent(jLabel2)
                            .addComponent(totalCountTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(chartHolder, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(bckBtn))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel7)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 461, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 461, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel8))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(clearBtn)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(studentDropdown, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(classDropdown, javax.swing.GroupLayout.PREFERRED_SIZE, 188, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
            .addGroup(layout.createSequentialGroup()
                .addGap(290, 290, 290)
                .addComponent(jLabel1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(clearBtn)
                    .addComponent(studentDropdown, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(classDropdown, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jLabel8))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel3)
                            .addComponent(presentCountTxt))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel4)
                            .addComponent(lateCountTxt))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel5)
                            .addComponent(absentCountTxt))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel6)
                        .addGap(2, 2, 2)
                        .addComponent(totalCountTxt)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(chartHolder, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 142, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(24, 24, 24)
                        .addComponent(jLabel7)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(bckBtn)
                .addContainerGap(12, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void bckBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bckBtnActionPerformed
        new AttendanceHome().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_bckBtnActionPerformed

    private void clearBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_clearBtnActionPerformed
        resetFilters();
    }//GEN-LAST:event_clearBtnActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(AttReport.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(AttReport.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(AttReport.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(AttReport.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new AttReport().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel absentCountTxt;
    private javax.swing.JButton bckBtn;
    private javax.swing.JPanel chartHolder;
    private javax.swing.JComboBox<String> classDropdown;
    private javax.swing.JTable classTable;
    private javax.swing.JButton clearBtn;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lateCountTxt;
    private javax.swing.JLabel presentCountTxt;
    private javax.swing.JComboBox<String> studentDropdown;
    private javax.swing.JTable studentTable;
    private javax.swing.JLabel totalCountTxt;
    // End of variables declaration//GEN-END:variables

    @Override
    public void loadData() {
        try{
            allAtt.clear();
            allStudent.clear();
            allClasses.clear();
            FileUtil.read("attendance.txt", allAtt, AttendanceRecord::fromLine);
            FileUtil.read("user.txt", allStudent, Student::fromLine);
            FileUtil.read("class.txt", allClasses, ClassSession::fromLine);
            
        }catch (Exception e){
            System.out.println("Error: "+e.getMessage());
        }
    }

    @Override
    public void applyFilter() {
        classes.clear();
        students.clear();
        DefaultTableModel classModel = (DefaultTableModel) classTable.getModel();
        DefaultTableModel studentModel = (DefaultTableModel) studentTable.getModel();
        classModel.setRowCount(0);
        studentModel.setRowCount(0);
        
        Object studentSel = studentDropdown.getSelectedItem();
        String studFilter = studentSel == null ? "All" : studentSel.toString();

        Object classSel = classDropdown.getSelectedItem();
        String classFilterId = "All";
        if(classSel != null){
            String selVal = classSel.toString();
            classFilterId = selVal.contains("-") ? selVal.split("-")[0].trim() : selVal.trim();
        }
                
        boolean updateStud = false;
        boolean updateClass = false;
        
        for(AttendanceRecord a : allAtt){
            if(a.getAttId() == null || a.getClassId() == null || a.getStudentId() == null) continue;
            String studentName = getStudentName(a.getStudentId()).toLowerCase();
            
            boolean matchStud = studFilter.equals("All") || studentName.equalsIgnoreCase(studFilter);
            boolean matchClass = classFilterId.equals("All") || a.getClassId().equalsIgnoreCase(classFilterId);
            
            if(matchStud && matchClass){
                getStatusCount(classes, a.getClassId(), a);
                getStatusCount(students, a.getStudentId(), a);
                
                if(!studFilter.equals("All")) updateStud = true;
                if(!classFilterId.equals("All")) updateClass = true;
            }
        }
        
        if(updateStud){
            addStudentRow(studentModel);
            updateSummary(studentModel);
        } else if(updateClass){
            addClassRow(classModel);
            updateSummary(classModel);
        } else {
            addStudentRow(studentModel);
            addClassRow(classModel);
            updateSummary(classModel);
        }
    }

    @Override
    public void resetFilters() {
        studentDropdown.setSelectedItem("All");
        classDropdown.setSelectedItem("All");
        studentDropdown.setEnabled(true);
        classDropdown.setEnabled(true);
    }

    @Override
    public void populateFilters() {
        studentLists.clear();
        studentDropdown.removeAllItems();
        studentDropdown.addItem("All");
        
        classLists.clear();
        classDropdown.removeAllItems();
        classDropdown.addItem("All");
        
        for(AttendanceRecord a : allAtt){
            if(a.getAttId() == null) continue;
            
            if(a.getStudentId() != null){
                studentLists.add(getStudentName(a.getStudentId()));
            }
            
            if(a.getClassId() != null){
                classLists.add(a.getClassId() + " - " + getClassName(a.getClassId()));
            }
        }
        
        for(String student : studentLists){
            studentDropdown.addItem(student);
        }
        
        for(String classItem : classLists){
            classDropdown.addItem(classItem);
        }
    }

    @Override
    public void updateSummary(DefaultTableModel model) {
        int presentCount = 0, lateCount = 0, absentCount = 0, totalCount = 0;
        
        for(int i=0; i<model.getRowCount(); i++){
            presentCount += Integer.parseInt(model.getValueAt(i, 2).toString());
            lateCount += Integer.parseInt(model.getValueAt(i, 3).toString());
            absentCount += Integer.parseInt(model.getValueAt(i, 4).toString());
        }
        
        totalCount = presentCount + lateCount;
        
        presentCountTxt.setText(String.valueOf(presentCount));
        lateCountTxt.setText(String.valueOf(lateCount));
        absentCountTxt.setText(String.valueOf(absentCount));
        totalCountTxt.setText(String.valueOf(totalCount));
        showPie(presentCount, lateCount, absentCount);
    }
}

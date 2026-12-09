/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package sdams.gui;

import java.util.ArrayList;
import java.util.regex.Pattern;
import javax.swing.JOptionPane;
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import sdams.model.ClassSession;
import sdams.model.Rating;
import sdams.model.Student;
import sdams.util.FileUtil;
import sdams.util.LoggedInChecker;

/**
 *
 * @author xiaow
 */
public class InsViewRatings extends javax.swing.JFrame {
    
    @Override
    public void setVisible(boolean b){
        if(b && !LoggedInChecker.loginChecker(this)){
            return;
        }
        
        super.setVisible(b);
    }
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(InsViewRatings.class.getName());
    
    private final ArrayList<Rating> allRatings = new ArrayList<>();
    private final ArrayList<Student> allStudents = new ArrayList<>();
    private final ArrayList<ClassSession>  allClasses = new ArrayList<>();
    
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;
    
    /**
     * Creates new form InsViewRatings
     */
    public InsViewRatings() {
        initComponents();
        setLocationRelativeTo(null);
        
        tableModel = (DefaultTableModel) ratingsTable.getModel();
        sorter = new TableRowSorter<>(tableModel);
        ratingsTable.setRowSorter(sorter);

        viewDetailsBtn.setEnabled(false);
        ratingsTable.getSelectionModel().addListSelectionListener(e -> {
            int viewRow = ratingsTable.getSelectedRow();
            if (viewRow < 0) {
                viewDetailsBtn.setEnabled(false);
                return;
            }

            int modelRow = ratingsTable.convertRowIndexToModel(viewRow);
            String ratingId = (String) tableModel.getValueAt(modelRow, 0);

            Rating selectedRating = null;
            for (Rating r : allRatings) {
                if (r.getRatingId().equals(ratingId)) { 
                    selectedRating = r; break; 
                }
            }

            boolean isRated = selectedRating != null && selectedRating.getStatus() == Rating.RatingStatus.Rated;

            viewDetailsBtn.setEnabled(isRated);
        });

        loadData();
        refreshTable();
        updateTotal();
    }
    
    private void loadData() {
        allRatings.clear();
        allStudents.clear();
        allClasses.clear();

        // Load ratings, keep only those addressed to this instructor
        ArrayList<Rating> temp = new ArrayList<>();
        FileUtil.read("rating.txt", temp, Rating::fromLine);
        for (Rating r : temp) {
            if (r == null || r.getInstructorId() == null) continue;
            if (!r.getInstructorId().equalsIgnoreCase(LoggedIn.getId())) continue;
            allRatings.add(r);
        }
        FileUtil.read("user.txt",  allStudents, Student::fromLine);
        FileUtil.read("class.txt", allClasses, ClassSession::fromLine);
    }
    
    private String getStudentName(String studentId) {
        if (studentId == null) return "(unknown)";
        for (Student s : allStudents) {
            if (s.getId() != null && s.getId().equalsIgnoreCase(studentId)) {
                return s.getName() == null ? "(unknown)" : s.getName();
            }
        }
        return "-";
    }
    
    private String getClassName(String classId) {
        if (classId == null) return "(unknown)";
        for (ClassSession c : allClasses) {
            if (c.getClassId() != null && c.getClassId().equalsIgnoreCase(classId)) {
                return c.getClassName() == null ? "(unknown)" : c.getClassName();
            }
        }
        return "-";
    }
    
    private boolean isRated(Rating r) {
        return r != null && r.getStatus() == Rating.RatingStatus.Rated;
    }
    
    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Rating r : allRatings) {
            boolean rated = isRated(r);

            String scoreStr  = rated ? String.valueOf(r.getScore()) : "-";
            String dateStr = (r.getRatingDate() == null) ? "-" : r.getRatingDate().toString();
            String statusStr = (r.getStatus() == null) ? "-" : r.getStatus().toString();

            tableModel.addRow(new Object[]{
                r.getRatingId(),
                getStudentName(r.getStudentId()),
                getClassName(r.getClassId()),
                scoreStr,
                dateStr,
                statusStr
            });
        }
    }
    
    private void applyFilter() {
        String q = searchField.getText().trim();
        if (q.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(q)));
        }
        updateTotal();
    }
    
    private void updateTotal() {
         int totalRated = 0;
        int totalUnrated = 0;
        for (Rating r : allRatings) {
            if (isRated(r)) {
                totalRated++;
            }
            else if (r != null && r.getStatus() == Rating.RatingStatus.Unrated) {
                totalUnrated++;
            }
        }
        int totalAll = totalRated + totalUnrated;

        ratingsTotal.setText("Total Ratings: " + totalAll 
                + " (Rated: " + totalRated 
                + ", Unrated: " + totalUnrated + ")");
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pageTitle = new javax.swing.JLabel();
        searchLabel = new javax.swing.JLabel();
        searchField = new javax.swing.JTextField();
        searchBtn = new javax.swing.JButton();
        resetBtn = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        ratingsTable = new javax.swing.JTable();
        ratingsTotal = new javax.swing.JLabel();
        backBtn = new javax.swing.JButton();
        viewDetailsBtn = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent evt) {
                formWindowClosing(evt);
            }
        });

        pageTitle.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        pageTitle.setText(" My Ratings From Students");

        searchLabel.setText("Search :");

        searchBtn.setText("Search");
        searchBtn.setFocusable(false);
        searchBtn.addActionListener(this::searchBtnActionPerformed);

        resetBtn.setText("Reset");
        resetBtn.setFocusable(false);
        resetBtn.addActionListener(this::resetBtnActionPerformed);

        ratingsTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Student", "Class", "Score", "Date", "Status"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(ratingsTable);
        if (ratingsTable.getColumnModel().getColumnCount() > 0) {
            ratingsTable.getColumnModel().getColumn(0).setResizable(false);
            ratingsTable.getColumnModel().getColumn(1).setResizable(false);
            ratingsTable.getColumnModel().getColumn(2).setResizable(false);
            ratingsTable.getColumnModel().getColumn(3).setResizable(false);
            ratingsTable.getColumnModel().getColumn(4).setResizable(false);
            ratingsTable.getColumnModel().getColumn(5).setResizable(false);
        }

        ratingsTotal.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        ratingsTotal.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        ratingsTotal.setText("Total Ratings: XX (Rated: XX, Unrated: XX)");

        backBtn.setText("Back to Main Menu");
        backBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        backBtn.setFocusable(false);
        backBtn.addActionListener(this::backBtnActionPerformed);

        viewDetailsBtn.setText("View Details");
        viewDetailsBtn.addActionListener(this::viewDetailsBtnActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(backBtn)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 93, Short.MAX_VALUE)
                        .addComponent(pageTitle)
                        .addGap(244, 244, 244))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane1)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(searchLabel)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(searchField, javax.swing.GroupLayout.PREFERRED_SIZE, 201, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(searchBtn)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(resetBtn)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(viewDetailsBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 128, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(21, 21, 21))))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(ratingsTotal)
                .addGap(288, 288, 288))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pageTitle)
                    .addComponent(backBtn))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(ratingsTotal)
                .addGap(7, 7, 7)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(searchLabel)
                    .addComponent(searchField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(searchBtn)
                    .addComponent(resetBtn)
                    .addComponent(viewDetailsBtn))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 464, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(23, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void searchBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchBtnActionPerformed
        applyFilter();
        if (ratingsTable.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this,
                    "No matches for \"" + searchField.getText().trim() + "\".",
                    "No results", JOptionPane.INFORMATION_MESSAGE);
        }
    }//GEN-LAST:event_searchBtnActionPerformed

    private void resetBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_resetBtnActionPerformed
        searchField.setText("");
        sorter.setRowFilter(null);
        updateTotal();
    }//GEN-LAST:event_resetBtnActionPerformed

    private void backBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_backBtnActionPerformed
        goBack();
    }//GEN-LAST:event_backBtnActionPerformed

    private void viewDetailsBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_viewDetailsBtnActionPerformed
        int viewRow = ratingsTable.getSelectedRow();
        if (viewRow < 0) return;

        int modelRow = ratingsTable.convertRowIndexToModel(viewRow);
        String ratingId = (String) tableModel.getValueAt(modelRow, 0);

        Rating selectedRating = null;
        for (Rating r : allRatings) {
            if (r.getRatingId().equals(ratingId)) { 
                selectedRating = r; 
                break; 
            }
        }
        
        if (selectedRating == null || !isRated(selectedRating)) return;

        String comment = selectedRating.getComment();
        if (comment == null || comment.isBlank() || comment.equals("-")) {
            comment = "(no comment provided)";
        }

        JOptionPane.showMessageDialog(this,
                "Score: " + selectedRating.getScore() + "/5\n\n"
                + "Comment:\n" + comment,
                "Comment for " + selectedRating.getRatingId(),
                JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_viewDetailsBtnActionPerformed

    private void formWindowClosing(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowClosing
        goBack();
    }//GEN-LAST:event_formWindowClosing

    private void goBack() {
        InstructorHome insHome = new InstructorHome();
        insHome.setVisible(true);
        this.dispose();
    }
    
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
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new InsViewRatings().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton backBtn;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel pageTitle;
    private javax.swing.JTable ratingsTable;
    private javax.swing.JLabel ratingsTotal;
    private javax.swing.JButton resetBtn;
    private javax.swing.JButton searchBtn;
    private javax.swing.JTextField searchField;
    private javax.swing.JLabel searchLabel;
    private javax.swing.JButton viewDetailsBtn;
    // End of variables declaration//GEN-END:variables
}

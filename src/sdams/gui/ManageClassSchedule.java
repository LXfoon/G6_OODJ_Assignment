/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package sdams.gui;

import java.time.LocalDate;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import sdams.model.Booking;
import sdams.model.ClassSession;
import sdams.model.Payment;
import sdams.util.FileUtil;
import sdams.util.LoggedInChecker;

/**
 *
 * @author Mei Shi
 */
public class ManageClassSchedule extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(ManageClassSchedule.class.getName());

    @Override
    public void setVisible(boolean b){
        if(b && !LoggedInChecker.loginChecker(this)){
            return;
        }
        
        super.setVisible(b);
    }
    
    private ArrayList<ClassSession> classList = new ArrayList<>();
    private ArrayList<Booking> bookingList = new ArrayList<>();
    private ArrayList<Payment> paymentList = new ArrayList<>();
    private DefaultTableModel tableModel;
    
    /**
     * Creates new form ManageClassSchedule
     */
    public ManageClassSchedule() {
        initComponents();
        loadSchedule();
        
        datePicker.addDateChangeListener(e -> filterSchedule());
        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filterSchedule();
            }
            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filterSchedule();
            }
            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                filterSchedule();
            }
        });
    }
    
    private void loadSchedule(){
        try{
            // clear existing table rows
            DefaultTableModel model = (DefaultTableModel) tblClass.getModel();
            model.setRowCount(0);
            
            // get current instructor id
            String instructorId = LoggedIn.getId();
            if(instructorId == null || instructorId.trim().isEmpty()){
                JOptionPane.showMessageDialog(null, "Unable to identify the logged-in instructor. Please log in again.");
                return;
            }
            
            // read class information
            classList.clear();
            FileUtil.read("class.txt", classList, ClassSession::fromLine);
            
            // declare counters
            int activeClass = 0;
            int cancelClass = 0;
            
            // display all classes
            for(ClassSession cs : classList){
                // only current intructor's class schedule
                if(!cs.getInstructorId().equals(instructorId)){
                    continue;
                }
            
                model.addRow(new Object[]{
                    cs.getClassId(), cs.getClassName(), cs.getDiscipline(), cs.getDate(), cs.getStartTime(), cs.getEndTime(), cs.getFee(), cs.getAvailableSlots(), cs.getStatus()
                });
                
                if(cs.getStatus() == ClassSession.ClassStatus.Available || cs.getStatus() == ClassSession.ClassStatus.Full){
                    activeClass++;
                } else if(cs.getStatus() == ClassSession.ClassStatus.Cancelled){
                    cancelClass++;
                }
            }
            
            // show message
            lblTitle.setText("Total Classes: " + model.getRowCount() + "  |  Active Classes: " + activeClass + "  |  Cancelled Classes: " + cancelClass);
            
        } catch(Exception e){
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
        }
    }
    
    private void filterSchedule(){
        // clear existing table rows
        DefaultTableModel model = (DefaultTableModel) tblClass.getModel();
        model.setRowCount(0);
        
        // get current instructor id
        String instructorId = LoggedIn.getId();
        if(instructorId == null || instructorId.trim().isEmpty()){
            JOptionPane.showMessageDialog(null, "Unable to identify the logged-in instructor. Please log in again.");
            return;
        }
        
        // get filter values
        String search = txtSearch.getText().trim().toLowerCase();
        String status = String.valueOf(cmbStatus.getSelectedItem());
        LocalDate date = datePicker.getDate();
        
        // declare counters
        int activeClass = 0;
        int cancelClass = 0;
            
        // check each class schedule
        for(ClassSession cs : classList){
            // only current intructor's class schedule
            if(!cs.getInstructorId().equals(instructorId)){
                continue;
            }
            
            boolean matchSearch = search.isEmpty() || cs.getClassId().toLowerCase().contains(search) || cs.getClassName().toLowerCase().contains(search) || cs.getDiscipline().toLowerCase().contains(search);
            boolean matchDate = date == null || cs.getDate().equals(date);
            boolean matchStatus;
            if(status.equals("All Status")){
                matchStatus = true;
            } else if(status.equals("Active")){
                matchStatus = cs.getStatus() == ClassSession.ClassStatus.Available || cs.getStatus() == ClassSession.ClassStatus.Full;
            } else{
                matchStatus = cs.getStatus().toString().equalsIgnoreCase(status);
            }
            
            if(matchSearch && matchStatus && matchDate){
                model.addRow(new Object[]{
                    cs.getClassId(), cs.getClassName(), cs.getDiscipline(), cs.getDate(), cs.getStartTime(), cs.getEndTime(), cs.getFee(), cs.getAvailableSlots(), cs.getStatus()
                });
                
                if(cs.getStatus() == ClassSession.ClassStatus.Available || cs.getStatus() == ClassSession.ClassStatus.Full){
                    activeClass++;
                } else if(cs.getStatus() == ClassSession.ClassStatus.Cancelled){
                    cancelClass++;
                }
            }
        }
            
        // show message
        lblTitle.setText("Total Classes: " + model.getRowCount() + "  |  Active Classes: " + activeClass + "  |  Cancelled Classes: " + cancelClass);     
    }
    
    public void refreshSchedule(){
        loadSchedule();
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
        lblTitle = new javax.swing.JLabel();
        btnAdd = new javax.swing.JButton();
        txtSearch = new javax.swing.JTextField();
        cmbStatus = new javax.swing.JComboBox<>();
        btnReset = new javax.swing.JButton();
        datePicker = new com.github.lgooddatepicker.components.DatePicker();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblClass = new javax.swing.JTable();
        btnBack = new javax.swing.JButton();
        btnCancel = new javax.swing.JButton();
        btnUpdate = new javax.swing.JButton();
        btnMarkCompleted = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);

        jLabel1.setText("ManageClass Schedule");
        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N

        lblTitle.setText("Total Classes: xx   Active: xx   Cancelled: xx");

        btnAdd.setText("+ Add Class");
        btnAdd.addActionListener(this::btnAddActionPerformed);

        txtSearch.addActionListener(this::txtSearchActionPerformed);

        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All Status", "Active", "Available", "Full", "Cancelled", "Completed" }));
        cmbStatus.addActionListener(this::cmbStatusActionPerformed);

        btnReset.setText("Reset");
        btnReset.addActionListener(this::btnResetActionPerformed);

        tblClass.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Class Name", "Disciplines", "Date", "Start Time", "End Time", "Fee (RM)", "Slots", "Status"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.Integer.class, java.lang.Integer.class, java.lang.Integer.class, java.lang.Double.class, java.lang.Integer.class, java.lang.String.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblClass);
        if (tblClass.getColumnModel().getColumnCount() > 0) {
            tblClass.getColumnModel().getColumn(0).setPreferredWidth(40);
            tblClass.getColumnModel().getColumn(1).setPreferredWidth(150);
            tblClass.getColumnModel().getColumn(2).setPreferredWidth(100);
            tblClass.getColumnModel().getColumn(3).setPreferredWidth(80);
            tblClass.getColumnModel().getColumn(4).setPreferredWidth(75);
            tblClass.getColumnModel().getColumn(5).setPreferredWidth(75);
        }

        btnBack.setText("Back");
        btnBack.addActionListener(this::btnBackActionPerformed);

        btnCancel.setText("Cancel Class");
        btnCancel.addActionListener(this::btnCancelActionPerformed);

        btnUpdate.setText("Update");
        btnUpdate.addActionListener(this::btnUpdateActionPerformed);

        btnMarkCompleted.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnMarkCompleted.setText("Mark as Completed");
        btnMarkCompleted.addActionListener(this::btnMarkCompletedActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblTitle)
                .addGap(289, 289, 289))
            .addGroup(layout.createSequentialGroup()
                .addGap(272, 272, 272)
                .addComponent(jLabel1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(31, 31, 31)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnBack)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnUpdate)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnCancel)
                        .addGap(18, 18, 18)
                        .addComponent(btnMarkCompleted))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 248, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(datePicker, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnReset)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 53, Short.MAX_VALUE)
                        .addComponent(btnAdd)))
                .addGap(31, 31, 31))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblTitle)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(datePicker, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnReset, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnAdd, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 397, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 26, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnBack)
                    .addComponent(btnCancel)
                    .addComponent(btnUpdate)
                    .addComponent(btnMarkCompleted))
                .addGap(20, 20, 20))
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        InstructorHome instructorHome = new InstructorHome();
        instructorHome.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btnBackActionPerformed

    private void txtSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSearchActionPerformed
        filterSchedule();
    }//GEN-LAST:event_txtSearchActionPerformed

    private void cmbStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbStatusActionPerformed
        filterSchedule();
    }//GEN-LAST:event_cmbStatusActionPerformed

    private void btnResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetActionPerformed
        txtSearch.setText("");
        cmbStatus.setSelectedIndex(0);
        datePicker.clear();
        
        filterSchedule();
    }//GEN-LAST:event_btnResetActionPerformed

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        AddClass addClass = new AddClass(this);
        addClass.setLocationRelativeTo(this);
        this.setVisible(false);
        addClass.setVisible(true);
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
        try{
            // check selected row
            int selectedRow = tblClass.getSelectedRow();
            if(selectedRow == -1){
                JOptionPane.showMessageDialog(null, "Please select a class to update.");
                return;
            }
            
            // get selected class id
            int modelRow = tblClass.convertRowIndexToModel(selectedRow);
            String classId = tblClass.getModel().getValueAt(modelRow, 0).toString();
            
            // get current instructor id
            String instructorId = LoggedIn.getId();
            if(instructorId == null || instructorId.trim().isEmpty()){
                JOptionPane.showMessageDialog(null, "Unable to identify the logged-in instructor. Please log in again.");
                return;
            }
            
            // read latest class record
            classList.clear();
            FileUtil.read("class.txt", classList, ClassSession::fromLine);
            
            // find selected class record
            ClassSession selectedClass = null;
            for(ClassSession cs : classList){
                if(cs.getClassId().equals(classId)){
                    selectedClass = cs;
                    break;
                }
            }
            
            // check class record
            if(selectedClass == null){
                JOptionPane.showMessageDialog(null, "Class record not found.");
                return;
            }
            
            if(!selectedClass.getInstructorId().equals(instructorId)){
                JOptionPane.showMessageDialog(null, "You are not allowed to update this class.");
                return;
            }
            
            // check class status
            if(selectedClass.getStatus() != ClassSession.ClassStatus.Available && selectedClass.getStatus() != ClassSession.ClassStatus.Full){
                JOptionPane.showMessageDialog(null, "Only Available or Full classes can be updated.");
                return;
            }
            
            // open UpdateClass frame
            UpdateClass updateClass = new UpdateClass(this, selectedClass.getClassId());
            updateClass.setLocationRelativeTo(this);
            this.setVisible(false);
            updateClass.setVisible(true);
        } catch(Exception e){
            JOptionPane.showMessageDialog(null, "Error processing to update class: " + e.getMessage());
        }
    }//GEN-LAST:event_btnUpdateActionPerformed

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        try{
            // must select a row
            int selectedRow = tblClass.getSelectedRow();
            if(selectedRow == -1){
                JOptionPane.showMessageDialog(null, "Please select a class to cancel.");
                return;
            }
            
            // get selected class ID
            int modelRow = tblClass.convertRowIndexToModel(selectedRow);
            String classId = tblClass.getModel().getValueAt(modelRow, 0).toString();
            
            // get current instructor id
            String instructorId = LoggedIn.getId();
            if(instructorId == null || instructorId.trim().isEmpty()){
                JOptionPane.showMessageDialog(null, "Unable to identify the logged-in instructor. Please log in again.");
                return;
            }
            
            // reload latest records
            bookingList.clear();
            classList.clear();
            paymentList.clear();
            
            FileUtil.read("booking.txt", bookingList, Booking::fromLine);
            FileUtil.read("class.txt", classList, ClassSession::fromLine);
            FileUtil.read("payment.txt", paymentList, Payment::fromLine);

            // find selected class
            ClassSession selectedClass = null;
            for(ClassSession cs : classList){
                if(cs.getClassId().equals(classId)){
                    selectedClass = cs;
                    break;
                }
            }

            if(selectedClass == null){
                JOptionPane.showMessageDialog(null, "Class records not found.");
                return;
            }

            // check instructor ownership
            if(!selectedClass.getInstructorId().equals(instructorId)){
                JOptionPane.showMessageDialog(null, "You are not allowed to cancel this class!");
                return;
            }
            
            // check class status
            if(selectedClass.getStatus() != ClassSession.ClassStatus.Available && selectedClass.getStatus() != ClassSession.ClassStatus.Full){
                JOptionPane.showMessageDialog(null, "Only Available or Full classes can be cancelled.");
                return;
            }
            
            // confirm cancellation
            int confirm = JOptionPane.showConfirmDialog(null, "Are you sure you want to cancel this class?", "Confirm Cancellation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if(confirm != JOptionPane.YES_OPTION){
                return;
            }
            
            // updated class status
            selectedClass.setStatus(ClassSession.ClassStatus.Cancelled);
            
            // store booking IDs that are cancelled
            ArrayList<String> cancelledBookingIds = new ArrayList<>();
            
            // cancel related bookings
            for(Booking b : bookingList){
                if(b.getClassId().equals(classId)){
                    if(b.getStatus() == Booking.BookingStatus.Booked || b.getStatus() == Booking.BookingStatus.Rescheduled){
                        b.setStatus(Booking.BookingStatus.Cancelled);
                        cancelledBookingIds.add(b.getBookingId());
                    }
                }
            }
            
            // refund related paid payments
            for(Payment p : paymentList){
                if(cancelledBookingIds.contains(p.getBookingId())){
                    if(p.getStatus() == Payment.PaymentStatus.Paid){
                        p.setStatus(Payment.PaymentStatus.Refunded);
                    }
                }
            }
            
            // save update
            if(FileUtil.write("booking.txt", bookingList, Booking::toLine)
                    && FileUtil.write("class.txt", classList, ClassSession::toLine)
                    && FileUtil.write("payment.txt", paymentList, Payment::toLine)){
                JOptionPane.showMessageDialog(null, "Class cancelled successfully!\n" 
                    + "Related bookings have been cancelled and paid payments have been marked as refunded.");
                loadSchedule();
            } else{
                JOptionPane.showMessageDialog(null,
                        "Failed to save all records. Some records may have been partially updated. Please contact the Administrator.", 
                        "Warning",
                        JOptionPane.WARNING_MESSAGE);
            }
        } catch(Exception e){
            JOptionPane.showMessageDialog(null, "Error cancelling class: " + e.getMessage());
        }
    }//GEN-LAST:event_btnCancelActionPerformed

    private void btnMarkCompletedActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMarkCompletedActionPerformed
        try{
            // must select a row
            int selectedRow = tblClass.getSelectedRow();
            if(selectedRow == -1){
                JOptionPane.showMessageDialog(null, "Please select a class first.");
                return;
            }
            
            // get selected class ID
            int modelRow = tblClass.convertRowIndexToModel(selectedRow);
            String classId = tblClass.getModel().getValueAt(modelRow, 0).toString();
            
            // get current instructor id
            String instructorId = LoggedIn.getId();
            if(instructorId == null || instructorId.trim().isEmpty()){
                JOptionPane.showMessageDialog(null, "Unable to identify the logged-in instructor. Please log in again.");
                return;
            }
            
            // reload latest records
            classList.clear();
            FileUtil.read("class.txt", classList, ClassSession::fromLine);
            
            // find selected class
            ClassSession selectedClass = null;
            for(ClassSession cs : classList){
                if(cs.getClassId().equals(classId)){
                    selectedClass = cs;
                    break;
                }
            }

            if(selectedClass == null){
                JOptionPane.showMessageDialog(null, "Class records not found.");
                return;
            }
            
            // check instructor ownership
            if(!selectedClass.getInstructorId().equals(instructorId)){
                JOptionPane.showMessageDialog(null, "You are not allowed to mark this class as completed!");
                return;
            }
            
            // check class status
            if(selectedClass.getStatus() != ClassSession.ClassStatus.Available && selectedClass.getStatus() != ClassSession.ClassStatus.Full){
                JOptionPane.showMessageDialog(null, "Only Available or Full classes can be Marked as Completed.");
                return;
            }
            
            // confirm completion
            int confirm = JOptionPane.showConfirmDialog(null, "Are you sure you want to mark this class as Completed?", "Confirm Completion", JOptionPane.YES_NO_OPTION);
            if(confirm != JOptionPane.YES_OPTION){
                return;
            }
            
            // updated class status
            selectedClass.setStatus(ClassSession.ClassStatus.Completed);
            
            // read latest booking record
            ArrayList<Booking> bookingList = new ArrayList<>();
            FileUtil.read("booking.txt", bookingList, Booking::fromLine);
            
            // update related booking status
            for(Booking b : bookingList){
                if(b.getClassId().equals(classId) 
                        && (b.getStatus() == Booking.BookingStatus.Booked
                        || b.getStatus() == Booking.BookingStatus.Rescheduled)){
                    b.setStatus(Booking.BookingStatus.Completed);
                }
            }
            
            // save update
            if(FileUtil.write("booking.txt", bookingList, Booking::toLine) 
                    && FileUtil.write("class.txt", classList, ClassSession::toLine)){
                JOptionPane.showMessageDialog(null, "Class and related bookings have been marked as Completed!");
                
                // Refresh schedule table
                refreshSchedule();
            } else{
                JOptionPane.showMessageDialog(null,
                        "Failed to save all records. Some records may have been partially updated. Please contact the Administrator.",
                        "Warning",
                        JOptionPane.WARNING_MESSAGE);
            }
        } catch(Exception e){
            JOptionPane.showMessageDialog(null, "Error mark as completed the class: " + e.getMessage());
        }
    }//GEN-LAST:event_btnMarkCompletedActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new ManageClassSchedule().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnMarkCompleted;
    private javax.swing.JButton btnReset;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JComboBox<String> cmbStatus;
    private com.github.lgooddatepicker.components.DatePicker datePicker;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JTable tblClass;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
}

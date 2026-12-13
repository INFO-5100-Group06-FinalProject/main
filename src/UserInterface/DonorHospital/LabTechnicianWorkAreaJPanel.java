package UserInterface.DonorHospital;

import Business.Medical.BloodType;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import Business.Util.Validator;
import Business.WorkQueue.RequestStatus;
import Business.WorkQueue.TissueTypingRequest;
import Business.WorkQueue.WorkRequest;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

public class LabTechnicianWorkAreaJPanel extends javax.swing.JPanel {

    // the card deck from MainJFrame
    private JPanel userProcessContainer;
    // the lab tech who is logged in
    private UserAccount account;
    // the Donor Lab, its inbox is shared by every lab tech
    private Organization organization;

    public LabTechnicianWorkAreaJPanel(JPanel userProcessContainer, UserAccount account,
            Organization organization) {
        initComponents();
        this.userProcessContainer = userProcessContainer;
        this.account = account;
        this.organization = organization;
        // make the title bold and bigger
        lblTitle.setFont(lblTitle.getFont().deriveFont(java.awt.Font.BOLD, 18f));
        // set the table columns and make the cells read only
        tblQueue.setModel(new DefaultTableModel(new Object[][]{}, new String[]{"Request", "Donor", "Blood Type", "From", "Status", "Assigned To"}) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        });
        for (BloodType type : BloodType.values()) {
            cmbConfirmedType.addItem(type);
        }
        populateTable();
    }

    private void populateTable() {
        DefaultTableModel model = (DefaultTableModel) tblQueue.getModel();
        model.setRowCount(0); // clear old rows so we dont get duplicates
        for (WorkRequest request : organization.getWorkQueue().getWorkRequests()) {
            // only show tissue typing requests
            if (!(request instanceof TissueTypingRequest)) continue;
            TissueTypingRequest typing = (TissueTypingRequest) request;
            Object[] row = new Object[6];
            row[0] = typing;
            row[1] = typing.getDonor().getName();
            row[2] = typing.getDonor().getBloodType();
            row[3] = typing.getSender().getEmployee().getName();
            row[4] = typing.getStatus();
            // blank if nobody has taken it yet
            row[5] = typing.getReceiver() == null ? "" : typing.getReceiver().getUsername();
            model.addRow(row);
        }
    }

    // the clicked request, or null (with a popup) if nothing is selected
    private TissueTypingRequest getSelectedRequest() {
        int selectedRow = tblQueue.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a request first.");
            return null;
        }
        return (TissueTypingRequest) tblQueue.getValueAt(selectedRow, 0);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitle = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblQueue = new javax.swing.JTable();
        btnAssign = new javax.swing.JButton();
        btnStart = new javax.swing.JButton();
        btnRefresh = new javax.swing.JButton();
        lblConfirmed = new javax.swing.JLabel();
        cmbConfirmedType = new javax.swing.JComboBox<>();
        lblHla = new javax.swing.JLabel();
        txtHla = new javax.swing.JTextField();
        btnComplete = new javax.swing.JButton();
        lblReason = new javax.swing.JLabel();
        txtReason = new javax.swing.JTextField();
        btnReject = new javax.swing.JButton();

        lblTitle.setText("Donor Lab Queue");

        jScrollPane1.setViewportView(tblQueue);

        btnAssign.setText("Assign to Me");
        btnAssign.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAssignActionPerformed(evt);
            }
        });

        btnStart.setText("Start Processing");
        btnStart.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnStartActionPerformed(evt);
            }
        });

        btnRefresh.setText("Refresh");
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });

        lblConfirmed.setText("Confirmed Blood Type");

        lblHla.setText("HLA Result");

        btnComplete.setText("Complete");
        btnComplete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCompleteActionPerformed(evt);
            }
        });

        lblReason.setText("Reject Reason");

        btnReject.setText("Reject");
        btnReject.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRejectActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblTitle))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 720, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnAssign, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnStart, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblConfirmed)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbConfirmedType, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblHla)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtHla, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnComplete, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblReason)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtReason, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnReject, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitle, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnAssign, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnStart, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblConfirmed, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbConfirmedType, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblHla, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtHla, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnComplete, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblReason, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtReason, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnReject, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnAssignActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAssignActionPerformed
        TissueTypingRequest request = getSelectedRequest();
        if (request == null) return;
        // only a fresh request can be claimed so 2 techs can't grab the same one
        if (request.getStatus() != RequestStatus.SENT) {
            JOptionPane.showMessageDialog(this, "This request is already " + request.getStatus() + ".");
            return;
        }
        request.assignTo(account); // status becomes Assigned
        populateTable();
    }//GEN-LAST:event_btnAssignActionPerformed

    private void btnStartActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStartActionPerformed
        TissueTypingRequest request = getSelectedRequest();
        if (request == null) return;
        // only the person who claimed it can start it
        if (request.getReceiver() != account) {
            JOptionPane.showMessageDialog(this, "Assign this request to yourself first.");
            return;
        }
        if (request.getStatus() != RequestStatus.ASSIGNED) {
            JOptionPane.showMessageDialog(this, "Only an Assigned request can be started.");
            return;
        }
        request.startProcessing(); // status becomes Processing
        // pre-pick the donor's current blood type to save a click
        cmbConfirmedType.setSelectedItem(request.getDonor().getBloodType());
        populateTable();
    }//GEN-LAST:event_btnStartActionPerformed

    private void btnCompleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCompleteActionPerformed
        TissueTypingRequest request = getSelectedRequest();
        if (request == null) return;
        if (request.getReceiver() != account || request.getStatus() != RequestStatus.PROCESSING) {
            JOptionPane.showMessageDialog(this, "Start processing this request first.");
            return;
        }
        String hla = txtHla.getText().trim();
        if (Validator.isBlank(hla)) {
            JOptionPane.showMessageDialog(this, "Enter the HLA result (for example A2 B7 DR15).");
            return;
        }
        BloodType confirmed = (BloodType) cmbConfirmedType.getSelectedItem();
        // write the lab results into the request
        request.setConfirmedBloodType(confirmed);
        request.setHlaResult(hla);
        // if the lab found a different type, fix the donor's record too
        request.getDonor().setBloodType(confirmed);
        // status becomes Completed, the note shows up in the coordinator's table
        request.complete("Blood type " + confirmed + ", HLA " + hla);
        txtHla.setText("");
        populateTable();
        JOptionPane.showMessageDialog(this, "Typing completed.");
    }//GEN-LAST:event_btnCompleteActionPerformed

    private void btnRejectActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRejectActionPerformed
        TissueTypingRequest request = getSelectedRequest();
        if (request == null) return;
        // can't reject something that's already finished
        if (!request.getStatus().isOpen()) {
            JOptionPane.showMessageDialog(this, "This request is already closed.");
            return;
        }
        if (request.getReceiver() != null && request.getReceiver() != account) {
            JOptionPane.showMessageDialog(this, "Only " + request.getReceiver().getUsername() + " can reject this.");
            return;
        }
        String reason = txtReason.getText().trim();
        if (Validator.isBlank(reason)) {
            JOptionPane.showMessageDialog(this, "Type a reason (for example sample damaged).");
            return;
        }
        request.reject(reason); // status becomes Rejected
        txtReason.setText("");
        populateTable();
    }//GEN-LAST:event_btnRejectActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        populateTable();
    }//GEN-LAST:event_btnRefreshActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblTitle;
    private javax.swing.JTable tblQueue;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JButton btnAssign;
    private javax.swing.JButton btnStart;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JLabel lblConfirmed;
    private javax.swing.JComboBox<Object> cmbConfirmedType;
    private javax.swing.JLabel lblHla;
    private javax.swing.JTextField txtHla;
    private javax.swing.JButton btnComplete;
    private javax.swing.JLabel lblReason;
    private javax.swing.JTextField txtReason;
    private javax.swing.JButton btnReject;
    // End of variables declaration//GEN-END:variables
}

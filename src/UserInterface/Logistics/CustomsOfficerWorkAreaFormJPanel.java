/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package UserInterface.Logistics;
import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import Business.WorkQueue.CustomsClearanceRequest;
import Business.WorkQueue.RequestStatus;
import Business.WorkQueue.WorkRequest;
import java.awt.CardLayout;
import java.time.format.DateTimeFormatter;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
/**
 *
 * @author asmita
 */
public class CustomsOfficerWorkAreaFormJPanel extends javax.swing.JPanel {
    
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private JPanel container;
    private UserAccount account;
    private Organization organization;
    private Enterprise enterprise;
    private EcoSystem system;

    private DefaultTableModel tableModel;

    public CustomsOfficerWorkAreaFormJPanel(JPanel container, UserAccount account,
                                            Organization organization, Enterprise enterprise, EcoSystem system) {
        initComponents();
        this.container = container;
        this.account = account;
        this.organization = organization;
        this.enterprise = enterprise;
        this.system = system;

        configureControls();
        populateTable();
    }

   private void configureControls() {
        if (titleLabel != null && account != null && account.getEmployee() != null) {
            titleLabel.setText("Customs Officer Work Area — " + account.getEmployee().getName());
        }

        String[] cols = {"Request ID", "Transport ID", "Organ", "Origin -> Destination", "Courier", "Assigned Officer", "Status", "Permit #", "Requested At"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        requestTable.setModel(tableModel);
        requestTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        requestTable.setAutoCreateRowSorter(true);

        statusFilterCombo.setModel(new DefaultComboBoxModel<>(
            new String[]{"ALL", "SENT", "ASSIGNED", "PROCESSING", "COMPLETED", "REJECTED"}
        ));
        statusFilterCombo.addActionListener(e -> populateTable());
    }

    public final void populateTable() {
        tableModel.setRowCount(0);
        if (organization == null) return;

        String filter = (String) statusFilterCombo.getSelectedItem();
        for (WorkRequest wr : organization.getWorkQueue().getWorkRequests()) {
            if (!(wr instanceof CustomsClearanceRequest ccr)) continue;
            if (!"ALL".equals(filter) && !ccr.getStatus().name().equals(filter)) continue;

            String route = ccr.getTransport().getPickupLocation() + " -> " + ccr.getTransport().getDropoffLocation();
            String receiverName = ccr.getReceiver() != null ? ccr.getReceiver().getUsername() : "Unassigned";
            String permit = ccr.getPermitNumber() != null ? ccr.getPermitNumber() : "-";
            String reqDate = ccr.getRequestDate() != null ? ccr.getRequestDate().format(FMT) : "-";

            tableModel.addRow(new Object[]{
                ccr,
                ccr.getTransport().getId(),
                ccr.getTransport().getOrgan().getType(),
                route,
                ccr.getSender().getUsername(),
                receiverName,
                ccr.getStatus(),
                permit,
                reqDate
            });
        }
    }

    private CustomsClearanceRequest getSelectedRequest() {
        int viewRow = requestTable.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a customs clearance request first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        int modelRow = requestTable.convertRowIndexToModel(viewRow);
        return (CustomsClearanceRequest) tableModel.getValueAt(modelRow, 0);
    }

    private void handleAssign() {
        CustomsClearanceRequest req = getSelectedRequest();
        if (req == null) return;
        try {
            req.assignTo(account);
            populateTable();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Action Not Allowed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleStartProcessing() {
        CustomsClearanceRequest req = getSelectedRequest();
        if (req == null) return;
        try {
            if (req.getReceiver() != null && req.getReceiver() != account) {
                JOptionPane.showMessageDialog(this, "This request is assigned to another officer.", "Access Denied", JOptionPane.WARNING_MESSAGE);
                return;
            }
            req.startProcessing();
            populateTable();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Action Not Allowed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleApprove() {
        CustomsClearanceRequest req = getSelectedRequest();
        if (req == null) return;
        if (req.getReceiver() != account) {
            JOptionPane.showMessageDialog(this, "Assign this request to yourself before approving it.",
                    "Not Your Request", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String permit = permitField.getText().trim();
        if (permit.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a valid Customs Permit Number before approving.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            if (req.getStatus() == RequestStatus.ASSIGNED) {
                req.startProcessing();
            }
            req.setPermitNumber(permit);
            req.complete("Cleared under permit " + permit);
            permitField.setText("");
            populateTable();
            JOptionPane.showMessageDialog(this, "Customs clearance approved (" + permit + ").", "Cleared", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Action Not Allowed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleReject() {
        CustomsClearanceRequest req = getSelectedRequest();
        if (req == null) return;
        String reason = JOptionPane.showInputDialog(this, "Enter rejection reason:", "Reject Clearance", JOptionPane.QUESTION_MESSAGE);
        if (reason == null) return;
        if (reason.isBlank()) {
            JOptionPane.showMessageDialog(this, "A rejection reason is required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            req.reject(reason.trim());
            populateTable();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Action Not Allowed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void logout() {
        if (container != null && container.getLayout() instanceof CardLayout cl) {
            container.remove(this);
            cl.previous(container);
        }
    }

    /**
     * Creates new form CustomsOfficerWorkAreaFormJPanel
     */
    public CustomsOfficerWorkAreaFormJPanel() {
        initComponents();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        titleLabel = new javax.swing.JLabel();
        filterLabel = new javax.swing.JLabel();
        statusFilterCombo = new javax.swing.JComboBox<>();
        refreshBtn = new javax.swing.JButton();
        logoutBtn = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        requestTable = new javax.swing.JTable();
        assignBtn = new javax.swing.JButton();
        processBtn = new javax.swing.JButton();
        permitLabel = new javax.swing.JLabel();
        permitField = new javax.swing.JTextField();
        approveBtn = new javax.swing.JButton();
        rejectBtn = new javax.swing.JButton();

        titleLabel.setText("Customs Clearance Work Area - Cara Customs ");

        filterLabel.setText("FIlter Status");

        statusFilterCombo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "ALL", "SENT", "ASSIGNED", "PROCESSING", "COMPLETED", "REJECTED" }));

        refreshBtn.setText("Refresh");
        refreshBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                refreshBtnActionPerformed(evt);
            }
        });

        logoutBtn.setText("Logout");
        logoutBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                logoutBtnActionPerformed(evt);
            }
        });

        requestTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Request ID", "Transport ID", "Organ ", "Route", "Sender", "Assigned To", "Status", "Permit #", "Requested Act"
            }
        ));
        jScrollPane1.setViewportView(requestTable);

        assignBtn.setText("Assign To Me");
        assignBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                assignBtnActionPerformed(evt);
            }
        });

        processBtn.setText("Start Inspection");
        processBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                processBtnActionPerformed(evt);
            }
        });

        permitLabel.setText("Permit #");

        approveBtn.setText("Approve Clearance");
        approveBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                approveBtnActionPerformed(evt);
            }
        });

        rejectBtn.setText("Reject");
        rejectBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rejectBtnActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(432, Short.MAX_VALUE)
                .addComponent(titleLabel)
                .addGap(166, 166, 166))
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(assignBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(66, 66, 66)
                                .addComponent(processBtn))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(permitLabel)
                                .addGap(18, 18, 18)
                                .addComponent(permitField, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(57, 57, 57)
                                .addComponent(approveBtn)
                                .addGap(61, 61, 61)
                                .addComponent(rejectBtn)))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(43, 43, 43)
                        .addComponent(filterLabel)
                        .addGap(49, 49, 49)
                        .addComponent(statusFilterCombo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(85, 85, 85)
                        .addComponent(refreshBtn))
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(logoutBtn)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(titleLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(filterLabel)
                    .addComponent(statusFilterCombo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(refreshBtn))
                .addGap(35, 35, 35)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 312, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(27, 27, 27)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(assignBtn)
                    .addComponent(processBtn))
                .addGap(41, 41, 41)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(permitLabel)
                    .addComponent(permitField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(approveBtn)
                    .addComponent(rejectBtn))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 37, Short.MAX_VALUE)
                .addComponent(logoutBtn)
                .addGap(31, 31, 31))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void refreshBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_refreshBtnActionPerformed
       populateTable();
    }//GEN-LAST:event_refreshBtnActionPerformed

    private void logoutBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_logoutBtnActionPerformed
        logout();
    }//GEN-LAST:event_logoutBtnActionPerformed

    private void assignBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_assignBtnActionPerformed
        handleAssign();
    }//GEN-LAST:event_assignBtnActionPerformed

    private void processBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_processBtnActionPerformed
        handleStartProcessing();
    }//GEN-LAST:event_processBtnActionPerformed

    private void approveBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_approveBtnActionPerformed
        handleApprove();
    }//GEN-LAST:event_approveBtnActionPerformed

    private void rejectBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rejectBtnActionPerformed
        handleReject();
    }//GEN-LAST:event_rejectBtnActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton approveBtn;
    private javax.swing.JButton assignBtn;
    private javax.swing.JLabel filterLabel;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JButton logoutBtn;
    private javax.swing.JTextField permitField;
    private javax.swing.JLabel permitLabel;
    private javax.swing.JButton processBtn;
    private javax.swing.JButton refreshBtn;
    private javax.swing.JButton rejectBtn;
    private javax.swing.JTable requestTable;
    private javax.swing.JComboBox<String> statusFilterCombo;
    private javax.swing.JLabel titleLabel;
    // End of variables declaration//GEN-END:variables
}

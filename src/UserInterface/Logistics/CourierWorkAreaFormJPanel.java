/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package UserInterface.Logistics;
import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Organization.Organization;
import Business.Organization.OrganizationType;
import Business.UserAccount.UserAccount;
import Business.WorkQueue.CustomsClearanceRequest;
import Business.WorkQueue.DeliveryConfirmationRequest;
import Business.WorkQueue.RequestStatus;
import Business.WorkQueue.TransportRequest;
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
public class CourierWorkAreaFormJPanel extends javax.swing.JPanel {
    
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private JPanel container;
    private UserAccount account;
    private Organization organization;
    private Enterprise enterprise;
    private EcoSystem system;

    private DefaultTableModel tableModel;

    public CourierWorkAreaFormJPanel() {
        initComponents();
    }

    public CourierWorkAreaFormJPanel(JPanel container, UserAccount account,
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
        if (titlelabel != null && account != null && account.getEmployee() != null) {
            titlelabel.setText("Medical Courier Work Area — " + account.getEmployee().getName());
        }

        String[] cols = {"Request ID", "Organ", "Route", "Sender", "Courier", "Transport Status", "Customs Status", "Permit #", "Requested At"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        transportTable.setModel(tableModel);
        transportTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        transportTable.setAutoCreateRowSorter(true);

        statusFilterCombo.setModel(new DefaultComboBoxModel<>(
            new String[]{"ALL", "SENT", "ASSIGNED", "PROCESSING", "COMPLETED", "REJECTED"}
        ));
    }

    public final void populateTable() {
        tableModel.setRowCount(0);
        if (organization == null) return;

        String filter = (String) statusFilterCombo.getSelectedItem();
        for (WorkRequest wr : organization.getWorkQueue().getWorkRequests()) {
            if (!(wr instanceof TransportRequest tr)) continue;
            if (!"ALL".equals(filter) && !tr.getStatus().name().equals(filter)) continue;

            String pickedUp = tr.getPickedUpAt() != null ? tr.getPickedUpAt().format(FMT) : "Pending";
            String customsStatus = findCustomsStatus(tr);

            tableModel.addRow(new Object[]{
                tr,
                tr.getOrgan().getType(),
                tr.getPickupLocation(),
                tr.getDropoffLocation(),
                tr.getStatus().isOpen() ? Math.round(tr.hoursRemaining() * 10) / 10.0 : null,
                pickedUp,
                customsStatus,
                tr.getStatus()
            });
        }
    }

    private String findCustomsStatus(TransportRequest tr) {
        CustomsClearanceRequest linked = findLinkedCustomsRequest(tr);
        if (linked == null) return "Not Requested";
        if (linked.getStatus() == RequestStatus.REJECTED) return "REJECTED - request again";
        if (linked.getStatus() == RequestStatus.COMPLETED && linked.getPermitNumber() != null) {
            return "CLEARED (" + linked.getPermitNumber() + ")";
        }
        return linked.getStatus().name();
    }

    private CustomsClearanceRequest findLinkedCustomsRequest(TransportRequest tr) {
        if (enterprise == null) return null;
        Organization customsOrg = enterprise.findOrganization(OrganizationType.CUSTOMS_CLEARANCE);
        if (customsOrg == null) return null;
        for (WorkRequest wr : customsOrg.getWorkQueue().getWorkRequests()) {
            if (wr instanceof CustomsClearanceRequest ccr && ccr.getTransport() == tr) {
                return ccr;
            }
        }
        return null;
    }

    private TransportRequest getSelectedTransport() {
        int viewRow = transportTable.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a transport request first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        int modelRow = transportTable.convertRowIndexToModel(viewRow);
        return (TransportRequest) tableModel.getValueAt(modelRow, 0);
    }

    private void handleAssign() {
        TransportRequest tr = getSelectedTransport();
        if (tr == null) return;
        try {
            tr.assignTo(account);
            populateTable();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Action Not Allowed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handlePickup() {
        TransportRequest tr = getSelectedTransport();
        if (tr == null) return;
        try {
            if (tr.getStatus() == RequestStatus.ASSIGNED) {
                tr.startProcessing();
            } else if (tr.getStatus() != RequestStatus.PROCESSING) {
                JOptionPane.showMessageDialog(this, "Assign the transport request to yourself first.", "Invalid State", JOptionPane.WARNING_MESSAGE);
                return;
            }
            tr.markPickedUp();
            populateTable();
            JOptionPane.showMessageDialog(this, "Organ marked as picked up at " + tr.getPickupLocation() + ".", "Picked Up", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Action Not Allowed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRequestCustoms() {
        TransportRequest tr = getSelectedTransport();
        if (tr == null) return;
        if (tr.getPickedUpAt() == null) {
            JOptionPane.showMessageDialog(this, "Mark the organ as picked up before requesting customs clearance.", "Pickup Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        CustomsClearanceRequest existing = findLinkedCustomsRequest(tr);
        if (existing != null && existing.getStatus() != RequestStatus.REJECTED) {
            JOptionPane.showMessageDialog(this, "A customs clearance request already exists for this shipment.", "Duplicate Request", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Organization customsOrg = enterprise != null ? enterprise.findOrganization(OrganizationType.CUSTOMS_CLEARANCE) : null;
        if (customsOrg == null) {
            JOptionPane.showMessageDialog(this, "Customs Clearance Organization not found in this enterprise.", "Configuration Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        CustomsClearanceRequest ccr = new CustomsClearanceRequest(
            account, tr, "Cross-border clearance for " + tr.getOrgan().getType()
        );
        ccr.submitTo(customsOrg);
        populateTable();
        JOptionPane.showMessageDialog(this, "Customs clearance request " + ccr.getId() + " sent to Customs Clearance.", "Request Sent", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleConfirmDelivery() {
        TransportRequest tr = getSelectedTransport();
        if (tr == null) return;
        if (tr.getStatus() == RequestStatus.COMPLETED) {
            JOptionPane.showMessageDialog(this, "This transport is already completed.", "Already Completed", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        CustomsClearanceRequest ccr = findLinkedCustomsRequest(tr);
        if (ccr == null || ccr.getStatus() != RequestStatus.COMPLETED) {
            JOptionPane.showMessageDialog(this, "Customs clearance must be COMPLETED before confirming delivery.", "Customs Pending", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Organization recipientOrg = tr.getSender().getOrganization();
        if (recipientOrg == null) {
            JOptionPane.showMessageDialog(this, "Destination hospital organization could not be resolved.", "Routing Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String[] conditions = {"Optimal - Cold Chain Intact", "Acceptable - Minor Delay", "Compromised - Urgent Review"};
        String condition = (String) JOptionPane.showInputDialog(
            this, "Select organ condition upon arrival:", "Confirm Delivery",
            JOptionPane.QUESTION_MESSAGE, null, conditions, conditions[0]
        );
        if (condition == null) return;

        try {
            DeliveryConfirmationRequest dcr = new DeliveryConfirmationRequest(account, tr, condition);
            dcr.submitTo(recipientOrg);
            tr.complete("Delivered to " + tr.getDropoffLocation() + " (" + condition + ")");
            populateTable();
            String timely = dcr.deliveredWithinTimeLimit() ? "ON TIME" : "PAST DEADLINE";
            JOptionPane.showMessageDialog(this,
                "Delivery confirmed (" + dcr.getId() + ") — Status: " + timely + ".",
                "Delivery Confirmed", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Delivery Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void logout() {
        if (container != null && container.getLayout() instanceof CardLayout cl) {
            container.remove(this);
            cl.previous(container);
        }
    }

    /**
     * Creates new form CourierWorkAreaFormJPanel
     */
    
   
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        titlelabel = new javax.swing.JLabel();
        filterlabel = new javax.swing.JLabel();
        statusFilterCombo = new javax.swing.JComboBox<>();
        Refreshbtn = new javax.swing.JButton();
        Logoutbtn = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        transportTable = new javax.swing.JTable();
        assignBtn = new javax.swing.JButton();
        customsBtn = new javax.swing.JButton();
        pickupBtn = new javax.swing.JButton();
        delivertBtn = new javax.swing.JButton();

        titlelabel.setText("Medical Courrier Work Area");

        filterlabel.setText("Filter Status");

        statusFilterCombo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "ALL", "SENT", "ASSIGNED", "PROCESSING", "COMPLETED", "REJECTED" }));
        statusFilterCombo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                statusFilterComboActionPerformed(evt);
            }
        });

        Refreshbtn.setText("Refresh");
        Refreshbtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                RefreshbtnActionPerformed(evt);
            }
        });

        Logoutbtn.setText("Logout");
        Logoutbtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                LogoutbtnActionPerformed(evt);
            }
        });

        transportTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Request Id", "Organ", "Pick Up ", "Drop Off", "Hrs Left", "Picked Up", "Customs Status", "Transport Status"
            }
        ));
        jScrollPane1.setViewportView(transportTable);

        assignBtn.setText("Assign to me");
        assignBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                assignBtnActionPerformed(evt);
            }
        });

        customsBtn.setText("Request Customs Clearance");
        customsBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                customsBtnActionPerformed(evt);
            }
        });

        pickupBtn.setText("Start & Mark Picked Up");
        pickupBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                pickupBtnActionPerformed(evt);
            }
        });

        delivertBtn.setText("Confirm Delivery to Hospital");
        delivertBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                delivertBtnActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(45, 45, 45)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(assignBtn)
                    .addComponent(customsBtn))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(delivertBtn)
                    .addComponent(pickupBtn))
                .addGap(19, 19, 19))
            .addGroup(layout.createSequentialGroup()
                .addGap(153, 153, 153)
                .addComponent(titlelabel, javax.swing.GroupLayout.PREFERRED_SIZE, 172, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 674, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(filterlabel)
                        .addGap(18, 18, 18)
                        .addComponent(statusFilterCombo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(Refreshbtn)
                        .addGap(34, 34, 34)
                        .addComponent(Logoutbtn)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(titlelabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(filterlabel)
                    .addComponent(statusFilterCombo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Refreshbtn)
                    .addComponent(Logoutbtn))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pickupBtn)
                    .addComponent(assignBtn))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(customsBtn)
                    .addComponent(delivertBtn))
                .addContainerGap(243, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void statusFilterComboActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_statusFilterComboActionPerformed
        populateTable();
    }//GEN-LAST:event_statusFilterComboActionPerformed

    private void RefreshbtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_RefreshbtnActionPerformed
        populateTable();
    }//GEN-LAST:event_RefreshbtnActionPerformed

    private void LogoutbtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_LogoutbtnActionPerformed
        logout();
    }//GEN-LAST:event_LogoutbtnActionPerformed

    private void assignBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_assignBtnActionPerformed
        handleAssign();
    }//GEN-LAST:event_assignBtnActionPerformed

    private void customsBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_customsBtnActionPerformed
        handleRequestCustoms();
    }//GEN-LAST:event_customsBtnActionPerformed

    private void pickupBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pickupBtnActionPerformed
        handlePickup();
    }//GEN-LAST:event_pickupBtnActionPerformed

    private void delivertBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_delivertBtnActionPerformed
        handleConfirmDelivery();
    }//GEN-LAST:event_delivertBtnActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton Logoutbtn;
    private javax.swing.JButton Refreshbtn;
    private javax.swing.JButton assignBtn;
    private javax.swing.JButton customsBtn;
    private javax.swing.JButton delivertBtn;
    private javax.swing.JLabel filterlabel;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JButton pickupBtn;
    private javax.swing.JComboBox<String> statusFilterCombo;
    private javax.swing.JLabel titlelabel;
    private javax.swing.JTable transportTable;
    // End of variables declaration//GEN-END:variables
}

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package UserInterface.RecipientHospital;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Enterprise.RecipientHospitalEnterprise;
import Business.Medical.Organ;
import Business.Medical.Recipient;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import Business.WorkQueue.DeliveryConfirmationRequest;
import Business.WorkQueue.OrganOfferRequest;
import Business.WorkQueue.PatientPrepRequest;
import Business.WorkQueue.RequestStatus;
import Business.WorkQueue.TransportRequest;
import Business.WorkQueue.WorkRequest;
import UserInterface.Common.WorkQueueTableJPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.time.format.DateTimeFormatter;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 *
 * @author connorcotton
 */


public class DeliveriesJPanel extends javax.swing.JPanel {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("MMM d, HH:mm");

    private final JPanel CardSequencePanel;
    private final UserAccount account;
    private final Organization organization;
    private final RecipientHospitalEnterprise hospital;
    private final EcoSystem system;

    private WorkQueueTableJPanel deliveriesTable;

    public DeliveriesJPanel(JPanel container, UserAccount account,
            Organization organization, Enterprise enterprise, EcoSystem system) {
        this.CardSequencePanel = container;
        this.account = account;
        this.organization = organization;
        this.hospital = (RecipientHospitalEnterprise) enterprise;
        this.system = system;
        initComponents();
        setUpTable();
        updateButtons();
  }
        private void setUpTable() {
        // The courier sends deliveries to the Transplant Unit, which is the surgeon's organization
        deliveriesTable = new WorkQueueTableJPanel(organization.getWorkQueue(), DeliveryConfirmationRequest.class);
        deliveriesTable.addSelectionListener(this::updateButtons);
        TablePanel.add(deliveriesTable, BorderLayout.CENTER);
        txtDetails.setEditable(false);
    }

    private DeliveryConfirmationRequest selectedDelivery() {
        WorkRequest r = deliveriesTable.getSelectedRequest();
        return (r instanceof DeliveryConfirmationRequest) ? (DeliveryConfirmationRequest) r : null;
    }

    private boolean isMine(WorkRequest r) {
        return r != null && r.getReceiver() == account;
    }

    /** Delivery -> transport -> organ -> the offer that accepted it -> the patient. */
    private Recipient patientFor(DeliveryConfirmationRequest d) {
        OrganOfferRequest offer = hospital.findAcceptedOfferFor(d.getTransport().getOrgan());
        return (offer == null) ? null : offer.getMatchedRecipient();
    }

    /** True only when the nurse completed prep and marked the patient ready. */
    private boolean isPatientReady(Recipient patient) {
        if (patient == null) return false;
        PatientPrepRequest prep = hospital.findPrepFor(patient);
        return prep != null && prep.isPatientReady();
    }

    private void updateButtons() {
        DeliveryConfirmationRequest d = selectedDelivery();
        RequestStatus status = (d == null) ? null : d.getStatus();
        Recipient patient = (d == null) ? null : patientFor(d);

        btnAssign.setEnabled(status == RequestStatus.SENT);
        btnReceive.setEnabled(status == RequestStatus.ASSIGNED && isMine(d));
        btnCompleteTransplant.setEnabled(status == RequestStatus.PROCESSING && isMine(d)
                && d.deliveredWithinTimeLimit()
                && isPatientReady(patient));
        btnReject.setEnabled(isMine(d)
                && (status == RequestStatus.ASSIGNED || status == RequestStatus.PROCESSING));

        showDetails(d, patient);
    }

    private void showDetails(DeliveryConfirmationRequest d, Recipient patient) {
        if (d == null) {
            txtDetails.setText("Select a delivery to check the organ and the patient.");
            return;
        }
        TransportRequest t = d.getTransport();
        Organ organ = t.getOrgan();
        StringBuilder sb = new StringBuilder();
        sb.append("Delivery:       ").append(d.getId()).append("   (").append(d.getStatus()).append(")\n");
        sb.append("Organ:          ").append(organ).append("\n");
        sb.append("Courier:        ").append(d.getSender().getEmployee().getName()).append("\n");
        sb.append("Delivered at:   ").append(TIME.format(d.getDeliveredAt())).append("\n");
        sb.append("Deadline:       ").append(TIME.format(t.getDeadline()))
          .append(d.deliveredWithinTimeLimit() ? "   (arrived in time)" : "   (ARRIVED LATE)").append("\n");
        sb.append("Condition:      ").append(d.getOrganCondition()).append("\n");
        sb.append("Patient:        ").append(patient == null ? "Unknown" : patient.getName()).append("\n");
        sb.append("Patient ready:  ").append(isPatientReady(patient) ? "Yes" : "No - waiting on Patient Care").append("\n");
        if (d.getResolutionNote() != null) {
            sb.append("Outcome:        ").append(d.getResolutionNote()).append("\n");
        }
        txtDetails.setText(sb.toString());
        txtDetails.setCaretPosition(0);
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot do that", JOptionPane.WARNING_MESSAGE);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblIncoming = new javax.swing.JLabel();
        lblDeliveries = new javax.swing.JLabel();
        btnBack = new javax.swing.JButton();
        TablePanel = new javax.swing.JPanel();
        btnAssign = new javax.swing.JButton();
        btnReceive = new javax.swing.JButton();
        btnCompleteTransplant = new javax.swing.JButton();
        btnReject = new javax.swing.JButton();
        lblCheck = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtDetails = new javax.swing.JTextArea();

        setBackground(new java.awt.Color(0, 153, 153));

        lblIncoming.setFont(new java.awt.Font("Helvetica Neue", 0, 24)); // NOI18N
        lblIncoming.setText("Incoming Options");

        lblDeliveries.setFont(new java.awt.Font("Helvetica Neue", 1, 36)); // NOI18N
        lblDeliveries.setText("Deliveries");

        btnBack.setText("Back");
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });

        TablePanel.setLayout(new java.awt.BorderLayout());

        btnAssign.setText("Assign to Me");
        btnAssign.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAssignActionPerformed(evt);
            }
        });

        btnReceive.setText("Recieve Organ");
        btnReceive.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReceiveActionPerformed(evt);
            }
        });

        btnCompleteTransplant.setText("Complete Transplant");
        btnCompleteTransplant.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCompleteTransplantActionPerformed(evt);
            }
        });

        btnReject.setText("Reject Organ");
        btnReject.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRejectActionPerformed(evt);
            }
        });

        lblCheck.setFont(new java.awt.Font("Helvetica Neue", 0, 24)); // NOI18N
        lblCheck.setText("Organ and Patient Check");

        txtDetails.setColumns(20);
        txtDetails.setRows(5);
        jScrollPane1.setViewportView(txtDetails);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(125, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 640, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCheck, javax.swing.GroupLayout.PREFERRED_SIZE, 386, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnAssign)
                        .addGap(46, 46, 46)
                        .addComponent(btnReceive)
                        .addGap(18, 18, 18)
                        .addComponent(btnCompleteTransplant)
                        .addGap(46, 46, 46)
                        .addComponent(btnReject))
                    .addComponent(lblIncoming, javax.swing.GroupLayout.PREFERRED_SIZE, 386, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblDeliveries, javax.swing.GroupLayout.PREFERRED_SIZE, 400, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(253, 253, 253)
                        .addComponent(btnBack)))
                .addGap(50, 50, 50))
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(107, 107, 107)
                    .addComponent(TablePanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGap(108, 108, 108)))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addComponent(lblDeliveries, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(btnBack))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblIncoming, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(209, 209, 209)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAssign)
                    .addComponent(btnReceive)
                    .addComponent(btnCompleteTransplant)
                    .addComponent(btnReject))
                .addGap(18, 18, 18)
                .addComponent(lblCheck, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(46, Short.MAX_VALUE))
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(135, 135, 135)
                    .addComponent(TablePanel, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap(300, Short.MAX_VALUE)))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        // TODO add your handling code here:
        CardSequencePanel.remove(this);
        ((CardLayout) CardSequencePanel.getLayout()).next(CardSequencePanel);
    }//GEN-LAST:event_btnBackActionPerformed

    private void btnAssignActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAssignActionPerformed
        // TODO add your handling code here:
        DeliveryConfirmationRequest d = selectedDelivery();
        if (d == null) return;
        try {
            d.assignTo(account);
            deliveriesTable.refresh();
            updateButtons();
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }//GEN-LAST:event_btnAssignActionPerformed

    private void btnReceiveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReceiveActionPerformed
        // TODO add your handling code here:
        DeliveryConfirmationRequest d = selectedDelivery();
        if (d == null) return;
        try {
            d.startProcessing();
            deliveriesTable.refresh();
            updateButtons();
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }//GEN-LAST:event_btnReceiveActionPerformed

    private void btnCompleteTransplantActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCompleteTransplantActionPerformed
        // TODO add your handling code here:
        DeliveryConfirmationRequest d = selectedDelivery();
        if (d == null) return;
        Recipient patient = patientFor(d);
        if (patient == null) {
            JOptionPane.showMessageDialog(this, "No accepted patient found for this organ.");
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
                "Record the " + d.getTransport().getOrgan().getType() + " transplant for "
                + patient.getName() + " as complete?",
                "Complete transplant", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            d.complete("Transplant performed for " + patient.getName()
                    + " by " + account.getEmployee().getName());
            patient.setTransplanted(true);
            JOptionPane.showMessageDialog(this, "Transplant recorded. " + patient.getName()
                    + " is now marked Transplanted on the waitlist.");
            deliveriesTable.refresh();
            updateButtons();
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }//GEN-LAST:event_btnCompleteTransplantActionPerformed

    private void btnRejectActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRejectActionPerformed
        // TODO add your handling code here:
                DeliveryConfirmationRequest d = selectedDelivery();
        if (d == null) return;
        String reason = JOptionPane.showInputDialog(this,
                "Why is this organ being refused? (e.g. arrived late, damaged in transit)");
        if (reason == null) return;
        if (reason.isBlank()) {
            JOptionPane.showMessageDialog(this, "Please enter a reason.");
            return;
        }
        try {
            if (d.getStatus() == RequestStatus.ASSIGNED) d.startProcessing();
            d.reject(reason.trim());
            deliveriesTable.refresh();
            updateButtons();
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }//GEN-LAST:event_btnRejectActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel TablePanel;
    private javax.swing.JButton btnAssign;
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnCompleteTransplant;
    private javax.swing.JButton btnReceive;
    private javax.swing.JButton btnReject;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblCheck;
    private javax.swing.JLabel lblDeliveries;
    private javax.swing.JLabel lblIncoming;
    private javax.swing.JTextArea txtDetails;
    // End of variables declaration//GEN-END:variables


    
}

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package UserInterface.Common;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Enterprise.EnterpriseType;
import Business.Enterprise.RecipientHospitalEnterprise;
import Business.Medical.Organ;
import Business.Medical.Recipient;
import Business.Organization.Organization;
import Business.Organization.OrganizationType;
import Business.UserAccount.UserAccount;
import Business.WorkQueue.OrganOfferRequest;
import Business.WorkQueue.RequestRouter;
import Business.WorkQueue.RequestStatus;
import Business.WorkQueue.TransportRequest;
import Business.WorkQueue.WorkRequest;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class OrganOffersJPanel extends javax.swing.JPanel {

    private final JPanel CardSequencePanel;
    private final UserAccount account;
    private final Organization organization;
    private final Enterprise enterprise;
    private final EcoSystem system;

    private WorkQueueTableJPanel offersTable;
    private List<Recipient> currentMatches = new ArrayList<>();

    public OrganOffersJPanel(JPanel container, UserAccount account,
            Organization organization, Enterprise enterprise, EcoSystem system) {
        this.CardSequencePanel = container;
        this.account = account;
        this.organization = organization;
        this.enterprise = enterprise;
        this.system = system;
        initComponents();
        setUpTables();
        updateButtons();
    }
    private void setUpTables() {
        // Shared offers table, dropped into the empty panel from the Design tab
        offersTable = new WorkQueueTableJPanel(organization.getWorkQueue(), OrganOfferRequest.class);
        offersTable.addSelectionListener(this::updateButtons);
        tablePanel.add(offersTable, BorderLayout.CENTER);

        // Patients table: read-only, one row at a time
        tblPatients.setModel(new DefaultTableModel(
                new Object[]{"ID", "Patient", "Age", "Blood Type", "Urgency (1-5)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        });
        tblPatients.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPatients.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) updateAcceptButton();
        });
    }

    /** The selected offer, or null when nothing is selected. */
    private OrganOfferRequest selectedOffer() {
        WorkRequest r = offersTable.getSelectedRequest();
        return (r instanceof OrganOfferRequest) ? (OrganOfferRequest) r : null;
    }

    /** True when the logged-in user is the one working this request. */
    private boolean isMine(WorkRequest r) {
        return r != null && r.getReceiver() == account;
    }

    /** Turns buttons on and off to match the selected offer's status. */
    private void updateButtons() {
        OrganOfferRequest offer = selectedOffer();
        RequestStatus status = (offer == null) ? null : offer.getStatus();

        btnAssign.setEnabled(status == RequestStatus.SENT);
        btnReview.setEnabled(status == RequestStatus.ASSIGNED && isMine(offer));
        btnRejectOffer.setEnabled(isMine(offer)
                && (status == RequestStatus.ASSIGNED || status == RequestStatus.PROCESSING));

        loadMatches(offer);
        updateAcceptButton();
    }

    /** Accept needs an offer I'm reviewing AND a patient picked. */
    private void updateAcceptButton() {
        OrganOfferRequest offer = selectedOffer();
        btnAcceptOffer.setEnabled(offer != null && isMine(offer)
                && offer.getStatus() == RequestStatus.PROCESSING
                && tblPatients.getSelectedRow() >= 0);
    }

    /** Fills the patients table, but only while I'm reviewing the offer. */
    private void loadMatches(OrganOfferRequest offer) {
        DefaultTableModel model = (DefaultTableModel) tblPatients.getModel();
        model.setRowCount(0);
        currentMatches = new ArrayList<>();

        if (offer == null || offer.getStatus() != RequestStatus.PROCESSING || !isMine(offer)) {
            lblPatients.setText("Compatible Patients");
            return;
        }
        Organ organ = offer.getOrgan();
        lblPatients.setText(String.format("Compatible Patients for %s (%s, %.1f h left)",
                organ.getType(), organ.getBloodType(), organ.hoursRemaining()));

        RecipientHospitalEnterprise hospital = (RecipientHospitalEnterprise) enterprise;
        currentMatches = hospital.findCompatibleRecipients(organ);
        for (Recipient p : currentMatches) {
            model.addRow(new Object[]{p.getId(), p.getName(), p.getAge(), p.getBloodType(), p.getUrgency()});
        }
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

        btnAssign = new javax.swing.JButton();
        btnReview = new javax.swing.JButton();
        lblIncomingOffers = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblPatients = new javax.swing.JTable();
        btnAcceptOffer = new javax.swing.JButton();
        btnRejectOffer = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        btnBack = new javax.swing.JButton();
        tablePanel = new javax.swing.JPanel();
        lblPatients = new javax.swing.JLabel();

        setBackground(new java.awt.Color(50, 145, 120));

        btnAssign.setText("Assign to Me");
        btnAssign.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAssignActionPerformed(evt);
            }
        });

        btnReview.setText("Start Review");
        btnReview.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReviewActionPerformed(evt);
            }
        });

        lblIncomingOffers.setFont(new java.awt.Font("Helvetica Neue", 0, 24)); // NOI18N
        lblIncomingOffers.setText("Incoming Offers");

        tblPatients.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "Patient", "Age", "Blood Type", "Urgency (1-5)"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(tblPatients);

        btnAcceptOffer.setText("Accept Offer");
        btnAcceptOffer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAcceptOfferActionPerformed(evt);
            }
        });

        btnRejectOffer.setText("Reject Offer");
        btnRejectOffer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRejectOfferActionPerformed(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("Helvetica Neue", 1, 36)); // NOI18N
        jLabel1.setText("Organ Offers");

        btnBack.setText("Back");
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });

        tablePanel.setLayout(new java.awt.BorderLayout());

        lblPatients.setFont(new java.awt.Font("Helvetica Neue", 0, 24)); // NOI18N
        lblPatients.setText("Compatible Patients");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(144, 144, 144)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(tablePanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(btnAcceptOffer)
                            .addGap(115, 115, 115)
                            .addComponent(btnRejectOffer))
                        .addComponent(jScrollPane2)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(btnAssign)
                            .addGap(115, 115, 115)
                            .addComponent(btnReview))
                        .addComponent(lblIncomingOffers, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 400, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(253, 253, 253)
                            .addComponent(btnBack)))
                    .addComponent(lblPatients, javax.swing.GroupLayout.PREFERRED_SIZE, 227, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(31, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(39, 39, 39)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(21, 21, 21)
                        .addComponent(btnBack)))
                .addGap(18, 18, 18)
                .addComponent(lblIncomingOffers, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 222, Short.MAX_VALUE)
                .addComponent(tablePanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblPatients, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAssign)
                    .addComponent(btnReview))
                .addGap(24, 24, 24)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAcceptOffer)
                    .addComponent(btnRejectOffer))
                .addGap(26, 26, 26))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        // TODO add your handling code here:
          CardSequencePanel.remove(this);
        ((CardLayout) CardSequencePanel.getLayout()).next(CardSequencePanel);
    }//GEN-LAST:event_btnBackActionPerformed

    private void btnAssignActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAssignActionPerformed
        // TODO add your handling code here:
                OrganOfferRequest offer = selectedOffer();
        if (offer == null) return;
        try {
            offer.assignTo(account);
            offersTable.refresh();
            updateButtons();
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }//GEN-LAST:event_btnAssignActionPerformed

    private void btnReviewActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReviewActionPerformed
        // TODO add your handling code here:
                OrganOfferRequest offer = selectedOffer();
        if (offer == null) return;
        try {
            offer.startProcessing();
            offersTable.refresh();
            updateButtons();
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }//GEN-LAST:event_btnReviewActionPerformed

    private void btnAcceptOfferActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAcceptOfferActionPerformed
        // TODO add your handling code here:
                OrganOfferRequest offer = selectedOffer();
        int row = tblPatients.getSelectedRow();
        if (offer == null || row < 0) return;
        Recipient patient = currentMatches.get(tblPatients.convertRowIndexToModel(row));

        int ok = JOptionPane.showConfirmDialog(this,
                "Accept " + offer.getOrgan() + " for " + patient.getName() + "?\n"
                + "A transport request will be sent to the logistics carrier.",
                "Confirm acceptance", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;

        try {
            // 1. Close the offer: the organ now belongs to this patient
            offer.acceptFor(patient);

            // 2. Ask the logistics carrier to move it (cross-enterprise)
            TransportRequest transport = new TransportRequest(account, offer.getOrgan(),
                    offer.getSender().getEnterprise().getName(), enterprise.getName(),
                    offer.getOrgan().getType() + " for " + patient.getName());
            Organization transportDesk = RequestRouter.findOrganization(system,
                    EnterpriseType.LOGISTICS, OrganizationType.TRANSPORT);
            transport.submitTo(transportDesk);

            JOptionPane.showMessageDialog(this, "Offer accepted for " + patient.getName()
                    + ".\nTransport request " + transport.getId() + " sent to "
                    + transportDesk.getEnterprise().getName() + ".");
            offersTable.refresh();
            updateButtons();
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }//GEN-LAST:event_btnAcceptOfferActionPerformed

    private void btnRejectOfferActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRejectOfferActionPerformed
        // TODO add your handling code here:
                OrganOfferRequest offer = selectedOffer();
        if (offer == null) return;
        String reason = JOptionPane.showInputDialog(this, "Reason for rejecting " + offer.getOrgan() + ":");
        if (reason == null) return;                 // user pressed Cancel
        if (reason.isBlank()) {
            JOptionPane.showMessageDialog(this, "Please enter a reason.");
            return;
        }
        try {
            if (offer.getStatus() == RequestStatus.ASSIGNED) offer.startProcessing();
            offer.reject(reason.trim());
            offersTable.refresh();
            updateButtons();
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }//GEN-LAST:event_btnRejectOfferActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAcceptOffer;
    private javax.swing.JButton btnAssign;
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnRejectOffer;
    private javax.swing.JButton btnReview;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblIncomingOffers;
    private javax.swing.JLabel lblPatients;
    private javax.swing.JPanel tablePanel;
    private javax.swing.JTable tblPatients;
    // End of variables declaration//GEN-END:variables
}

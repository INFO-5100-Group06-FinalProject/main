package UserInterface.DonorHospital;

import Business.EcoSystem;
import Business.Enterprise.DonorHospitalEnterprise;
import Business.Enterprise.Enterprise;
import Business.Enterprise.EnterpriseType;
import Business.Medical.BloodType;
import Business.Medical.Donor;
import Business.Medical.Organ;
import Business.Network.Network;
import Business.Organization.Organization;
import Business.Organization.OrganizationType;
import Business.UserAccount.UserAccount;
import Business.Util.Validator;
import Business.WorkQueue.OrganOfferRequest;
import Business.WorkQueue.RequestStatus;
import Business.WorkQueue.TissueTypingRequest;
import Business.WorkQueue.WorkRequest;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

public class DonorCoordinatorWorkAreaJPanel extends javax.swing.JPanel {

    // the card deck from MainJFrame
    private JPanel userProcessContainer;
    // the coordinator who is logged in, requests get sent from this account
    private UserAccount account;
    // our hospital, it holds the donor list
    private DonorHospitalEnterprise enterprise;
    // the whole system, used to find the recipient hospitals in our network
    private EcoSystem system;

    public DonorCoordinatorWorkAreaJPanel(JPanel userProcessContainer, UserAccount account,
            DonorHospitalEnterprise enterprise, EcoSystem system) {
        initComponents();
        this.userProcessContainer = userProcessContainer;
        this.account = account;
        this.enterprise = enterprise;
        this.system = system;
        // make the title bold and bigger
        lblTitle.setFont(lblTitle.getFont().deriveFont(java.awt.Font.BOLD, 18f));
        lblMyRequests.setFont(lblMyRequests.getFont().deriveFont(java.awt.Font.BOLD));
        // set the table columns and make the cells read only
        tblDonors.setModel(new DefaultTableModel(new Object[][]{}, new String[]{"Donor", "ID", "Age", "Blood Type", "Typing", "Organs"}) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        });
        // set the table columns and make the cells read only
        tblRequests.setModel(new DefaultTableModel(new Object[][]{}, new String[]{"Request", "Type", "Sent To", "Status", "Note"}) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        });

        // fill the Blood Type dropdown with all 8 types
        for (BloodType type : BloodType.values()) {
            cmbBloodType.addItem(type);
        }
        // status filter: All plus every status (Sent, Assigned, Processing...)
        cmbStatusFilter.addItem("All");
        for (RequestStatus status : RequestStatus.values()) {
            cmbStatusFilter.addItem(status);
        }
        refreshAll();
    }

    // reload every part of the screen, every button calls this after changing something
    private void refreshAll() {
        populateDonorTable();
        populateOrganComboBox();
        populateRecipientHospitalComboBox();
        populateRequestTable();
    }

    private void populateDonorTable() {
        DefaultTableModel model = (DefaultTableModel) tblDonors.getModel();
        model.setRowCount(0); // clear old rows so we dont get duplicates
        for (Donor donor : enterprise.getDonors()) {
            TissueTypingRequest typing = enterprise.findTypingRequest(donor);
            Object[] row = new Object[6];
            row[0] = donor; // the object itself so buttons can grab it back
            row[1] = donor.getId();
            row[2] = donor.getAge();
            row[3] = donor.getBloodType();
            // "Not requested" or the lab request's status (Sent, Completed...)
            row[4] = typing == null ? "Not requested" : typing.getStatus();
            row[5] = donor.getOrgans().size();
            model.addRow(row);
        }
    }

    // organs that are still alive and haven't been offered yet
    private void populateOrganComboBox() {
        cmbOrgan.removeAllItems();
        for (Donor donor : enterprise.getDonors()) {
            for (Organ organ : donor.getOrgans()) {
                if (organ.isViable() && !isAlreadyOffered(organ)) {
                    cmbOrgan.addItem(organ);
                }
            }
        }
    }

    // did I already send an offer for this organ that wasn't rejected or cancelled?
    private boolean isAlreadyOffered(Organ organ) {
        for (WorkRequest request : account.getWorkQueue().getWorkRequests()) {
            if (request instanceof OrganOfferRequest
                    && ((OrganOfferRequest) request).getOrgan() == organ
                    && request.getStatus() != RequestStatus.REJECTED
                    && request.getStatus() != RequestStatus.CANCELLED) {
                return true;
            }
        }
        return false;
    }

    // find our network, then list every recipient hospital in it
    private void populateRecipientHospitalComboBox() {
        cmbRecipientHospital.removeAllItems();
        for (Network network : system.getNetworks()) {
            if (network.getEnterpriseDirectory().getEnterprises().contains(enterprise)) {
                for (Enterprise e : network.getEnterpriseDirectory().getEnterprises()) {
                    if (e.getEnterpriseType() == EnterpriseType.RECIPIENT_HOSPITAL) {
                        cmbRecipientHospital.addItem(e);
                    }
                }
            }
        }
    }

    // everything I've sent, same objects as the lab and Boston see so status updates live
    private void populateRequestTable() {
        DefaultTableModel model = (DefaultTableModel) tblRequests.getModel();
        model.setRowCount(0);
        Object filter = cmbStatusFilter.getSelectedItem();
        for (WorkRequest request : account.getWorkQueue().getWorkRequests()) {
            // a status is picked (not "All") so skip rows that don't match
            if (filter instanceof RequestStatus && request.getStatus() != filter) continue;
            Object[] row = new Object[5];
            row[0] = request;
            row[1] = request.getRequestType();
            row[2] = request.getDestination().getEnterprise().getName() + " > " + request.getDestination().getName();
            row[3] = request.getStatus();
            row[4] = request.getResolutionNote() == null ? "" : request.getResolutionNote();
            model.addRow(row);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitle = new javax.swing.JLabel();
        lblDonorName = new javax.swing.JLabel();
        txtDonorName = new javax.swing.JTextField();
        lblAge = new javax.swing.JLabel();
        txtDonorAge = new javax.swing.JTextField();
        lblBloodType = new javax.swing.JLabel();
        cmbBloodType = new javax.swing.JComboBox<>();
        btnRegisterDonor = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblDonors = new javax.swing.JTable();
        btnRequestTyping = new javax.swing.JButton();
        lblOrgan = new javax.swing.JLabel();
        cmbOrgan = new javax.swing.JComboBox<>();
        lblHospital = new javax.swing.JLabel();
        cmbRecipientHospital = new javax.swing.JComboBox<>();
        btnSendOffer = new javax.swing.JButton();
        lblMyRequests = new javax.swing.JLabel();
        lblStatus = new javax.swing.JLabel();
        cmbStatusFilter = new javax.swing.JComboBox<>();
        btnRefresh = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblRequests = new javax.swing.JTable();

        lblTitle.setText("Donor Coordinator");

        lblDonorName.setText("Donor Name");

        lblAge.setText("Age");

        lblBloodType.setText("Blood Type");

        btnRegisterDonor.setText("Register Donor");
        btnRegisterDonor.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegisterDonorActionPerformed(evt);
            }
        });

        jScrollPane1.setViewportView(tblDonors);

        btnRequestTyping.setText("Request Tissue Typing");
        btnRequestTyping.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRequestTypingActionPerformed(evt);
            }
        });

        lblOrgan.setText("Organ");

        lblHospital.setText("Recipient Hospital");

        btnSendOffer.setText("Send Organ Offer");
        btnSendOffer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSendOfferActionPerformed(evt);
            }
        });

        lblMyRequests.setText("My Requests");

        lblStatus.setText("Status");

        cmbStatusFilter.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbStatusFilterActionPerformed(evt);
            }
        });

        btnRefresh.setText("Refresh");
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });

        jScrollPane2.setViewportView(tblRequests);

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
                        .addComponent(lblDonorName)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtDonorName, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblAge)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtDonorAge, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblBloodType)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbBloodType, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnRegisterDonor, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 720, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnRequestTyping, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblOrgan)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbOrgan, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblHospital)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbRecipientHospital, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnSendOffer, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblMyRequests)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblStatus)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbStatusFilter, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 720, javax.swing.GroupLayout.PREFERRED_SIZE)))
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
                    .addComponent(lblDonorName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtDonorName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblAge, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtDonorAge, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblBloodType, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbBloodType, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRegisterDonor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnRequestTyping, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblOrgan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbOrgan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblHospital, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbRecipientHospital, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSendOffer, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblMyRequests, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbStatusFilter, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnRegisterDonorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegisterDonorActionPerformed
        String name = txtDonorName.getText().trim();
        String ageText = txtDonorAge.getText().trim();
        BloodType bloodType = (BloodType) cmbBloodType.getSelectedItem();

        if (!Validator.isValidName(name)) {
            JOptionPane.showMessageDialog(this, "Donor name can only have letters, spaces, ' and -.");
            return;
        }
        // turn the text into a number, if they typed "abc" show a popup instead of crashing
        int age;
        try {
            age = Integer.parseInt(ageText);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Age must be a whole number.");
            return;
        }
        // donors have to be adults, Connors check caps it at 120
        if (age < 18 || !Validator.isValidAge(age)) {
            JOptionPane.showMessageDialog(this, "Donor age must be between 18 and 120.");
            return;
        }
        enterprise.registerDonor(name, age, bloodType);
        txtDonorName.setText("");
        txtDonorAge.setText("");
        populateDonorTable();
        JOptionPane.showMessageDialog(this, "Donor registered.");
    }//GEN-LAST:event_btnRegisterDonorActionPerformed

    private void btnRequestTypingActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRequestTypingActionPerformed
        int selectedRow = tblDonors.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a donor first.");
            return;
        }
        Donor donor = (Donor) tblDonors.getValueAt(selectedRow, 0);

        // no second request if one is already open or done, a rejected one can be sent again
        TissueTypingRequest existing = enterprise.findTypingRequest(donor);
        if (existing != null && existing.getStatus() != RequestStatus.REJECTED) {
            JOptionPane.showMessageDialog(this, "This donor already has a typing request ("
                    + existing.getStatus() + ").");
            return;
        }
        // our own hospital's lab, not just "the first lab" anywhere (the Lab 7 bug)
        Organization lab = enterprise.findOrganization(OrganizationType.DONOR_LAB);
        if (lab == null) {
            JOptionPane.showMessageDialog(this, "This hospital has no Donor Lab yet. Ask the enterprise admin.");
            return;
        }
        // cross-organization request: Donor Management to Donor Lab
        TissueTypingRequest request = new TissueTypingRequest(account, donor,
                "Please confirm blood type and HLA for " + donor.getName());
        request.submitTo(lab);
        refreshAll();
        JOptionPane.showMessageDialog(this, "Tissue typing request sent to " + lab.getName() + ".");
    }//GEN-LAST:event_btnRequestTypingActionPerformed

    private void btnSendOfferActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSendOfferActionPerformed
        Organ organ = (Organ) cmbOrgan.getSelectedItem();
        Enterprise hospital = (Enterprise) cmbRecipientHospital.getSelectedItem();

        if (organ == null) {
            JOptionPane.showMessageDialog(this, "No organs ready to offer. A surgeon has to recover one first.");
            return;
        }
        if (hospital == null) {
            JOptionPane.showMessageDialog(this, "There's no recipient hospital in this network.");
            return;
        }
        // no offer until the lab confirmed the donor's type
        if (!enterprise.hasCompletedTyping(organ.getDonor())) {
            JOptionPane.showMessageDialog(this, "The lab hasn't finished typing this donor yet.");
            return;
        }
        Organization transplantUnit = hospital.findOrganization(OrganizationType.TRANSPLANT_UNIT);
        if (transplantUnit == null) {
            JOptionPane.showMessageDialog(this, hospital.getName() + " has no Transplant Unit yet.");
            return;
        }
        // cross-enterprise request: Toronto (Canada) to Boston (US)
        OrganOfferRequest offer = new OrganOfferRequest(account, organ,
                organ + " available, " + String.format("%.1f", organ.hoursRemaining()) + " hours left");
        offer.submitTo(transplantUnit);
        refreshAll();
        JOptionPane.showMessageDialog(this, "Offer sent to " + hospital.getName() + ".");
    }//GEN-LAST:event_btnSendOfferActionPerformed

    private void cmbStatusFilterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbStatusFilterActionPerformed
        // picked a different status, redraw the table
        populateRequestTable();
    }//GEN-LAST:event_cmbStatusFilterActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        // pick up changes the lab or surgeon made
        refreshAll();
    }//GEN-LAST:event_btnRefreshActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblDonorName;
    private javax.swing.JTextField txtDonorName;
    private javax.swing.JLabel lblAge;
    private javax.swing.JTextField txtDonorAge;
    private javax.swing.JLabel lblBloodType;
    private javax.swing.JComboBox<Object> cmbBloodType;
    private javax.swing.JButton btnRegisterDonor;
    private javax.swing.JTable tblDonors;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JButton btnRequestTyping;
    private javax.swing.JLabel lblOrgan;
    private javax.swing.JComboBox<Object> cmbOrgan;
    private javax.swing.JLabel lblHospital;
    private javax.swing.JComboBox<Object> cmbRecipientHospital;
    private javax.swing.JButton btnSendOffer;
    private javax.swing.JLabel lblMyRequests;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JComboBox<Object> cmbStatusFilter;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JTable tblRequests;
    private javax.swing.JScrollPane jScrollPane2;
    // End of variables declaration//GEN-END:variables
}

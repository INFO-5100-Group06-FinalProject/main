package UserInterface.DonorHospital;

import Business.Enterprise.DonorHospitalEnterprise;
import Business.Medical.Donor;
import Business.Medical.Organ;
import Business.Medical.OrganType;
import Business.UserAccount.UserAccount;
import java.time.format.DateTimeFormatter;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

public class ProcurementSurgeonWorkAreaJPanel extends javax.swing.JPanel {

    // the card deck from MainJFrame
    private JPanel userProcessContainer;
    // the surgeon who is logged in
    private UserAccount account;
    // our hospital, it holds the donor list
    private DonorHospitalEnterprise enterprise;
    // how to print dates, like "Dec 6 13:55"
    private final DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("MMM d HH:mm");

    public ProcurementSurgeonWorkAreaJPanel(JPanel userProcessContainer, UserAccount account,
            DonorHospitalEnterprise enterprise) {
        initComponents();
        this.userProcessContainer = userProcessContainer;
        this.account = account;
        this.enterprise = enterprise;
        // make the title bold and bigger
        lblTitle.setFont(lblTitle.getFont().deriveFont(java.awt.Font.BOLD, 18f));
        lblOrgans.setFont(lblOrgans.getFont().deriveFont(java.awt.Font.BOLD));
        // set the table columns and make the cells read only
        tblDonors.setModel(new DefaultTableModel(new Object[][]{}, new String[]{"Donor", "Blood Type", "Typing Done", "Organs"}) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        });
        // set the table columns and make the cells read only
        tblOrgans.setModel(new DefaultTableModel(new Object[][]{}, new String[]{"Organ", "Donor", "Recovered", "Expires", "Hours Left", "Viable"}) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        });
        for (OrganType type : OrganType.values()) {
            cmbOrganType.addItem(type);
        }
        populateTables();
    }

    private void populateTables() {
        DefaultTableModel donorModel = (DefaultTableModel) tblDonors.getModel();
        donorModel.setRowCount(0);
        DefaultTableModel organModel = (DefaultTableModel) tblOrgans.getModel();
        organModel.setRowCount(0);

        for (Donor donor : enterprise.getDonors()) {
            Object[] row = new Object[4];
            row[0] = donor;
            row[1] = donor.getBloodType();
            row[2] = enterprise.hasCompletedTyping(donor) ? "Yes" : "No";
            row[3] = donor.getOrgans().size();
            donorModel.addRow(row);

            // every organ already recovered from this donor
            for (Organ organ : donor.getOrgans()) {
                Object[] organRow = new Object[6];
                organRow[0] = organ;
                organRow[1] = donor.getName();
                organRow[2] = organ.getRecoveredAt().format(timeFormat);
                organRow[3] = organ.getExpiresAt().format(timeFormat);
                organRow[4] = String.format("%.1f", organ.hoursRemaining());
                // flag dead organs so nobody offers them
                organRow[5] = organ.isViable() ? "Yes" : "EXPIRED";
                organModel.addRow(organRow);
            }
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitle = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblDonors = new javax.swing.JTable();
        lblOrgan = new javax.swing.JLabel();
        cmbOrganType = new javax.swing.JComboBox<>();
        btnRecover = new javax.swing.JButton();
        btnRefresh = new javax.swing.JButton();
        lblOrgans = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblOrgans = new javax.swing.JTable();

        lblTitle.setText("Organ Recovery");

        jScrollPane1.setViewportView(tblDonors);

        lblOrgan.setText("Organ");

        btnRecover.setText("Recover Organ");
        btnRecover.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRecoverActionPerformed(evt);
            }
        });

        btnRefresh.setText("Refresh");
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });

        lblOrgans.setText("Recovered Organs");

        jScrollPane2.setViewportView(tblOrgans);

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
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 600, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblOrgan)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbOrganType, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnRecover, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblOrgans))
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
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblOrgan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbOrganType, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRecover, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblOrgans, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnRecoverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRecoverActionPerformed
        int selectedRow = tblDonors.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a donor first.");
            return;
        }
        Donor donor = (Donor) tblDonors.getValueAt(selectedRow, 0);
        OrganType type = (OrganType) cmbOrganType.getSelectedItem();

        // no surgery before the lab confirms the type
        if (!enterprise.hasCompletedTyping(donor)) {
            JOptionPane.showMessageDialog(this, "Wait for the lab to finish typing this donor.");
            return;
        }
        // a person has 2 kidneys and 2 lungs but only 1 heart, liver and pancreas
        int alreadyRecovered = 0;
        for (Organ organ : donor.getOrgans()) {
            if (organ.getType() == type) alreadyRecovered++;
        }
        int maxAllowed = (type == OrganType.KIDNEY || type == OrganType.LUNG) ? 2 : 1;
        if (alreadyRecovered >= maxAllowed) {
            JOptionPane.showMessageDialog(this, "A donor only has " + maxAllowed + " " + type + ".");
            return;
        }
        // Connors method makes the organ and starts its clock right now
        Organ organ = donor.recoverOrgan(type);
        populateTables();
        JOptionPane.showMessageDialog(this, organ + " recovered. It must be transplanted within "
                + type.getMaxHoursOutsideBody() + " hours.");
    }//GEN-LAST:event_btnRecoverActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        populateTables();
    }//GEN-LAST:event_btnRefreshActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblTitle;
    private javax.swing.JTable tblDonors;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblOrgan;
    private javax.swing.JComboBox<Object> cmbOrganType;
    private javax.swing.JButton btnRecover;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JLabel lblOrgans;
    private javax.swing.JTable tblOrgans;
    private javax.swing.JScrollPane jScrollPane2;
    // End of variables declaration//GEN-END:variables
}

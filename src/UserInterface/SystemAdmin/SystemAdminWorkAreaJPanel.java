package UserInterface.SystemAdmin;

import Business.EcoSystem;
import UserInterface.Reporting.NetworkReportJPanel;
import java.awt.CardLayout;
import javax.swing.JPanel;
import UserInterface.Common.OrganJourneyJPanel;
import Business.UserAccount.UserAccount;
import UserInterface.Common.ManageProfileJPanel;
import java.awt.CardLayout;


// System Admin menu: the first screen sysadmin sees after login
public class SystemAdminWorkAreaJPanel extends javax.swing.JPanel {

    // the card deck from MainJFrame so this screen can open and close other screens
    private JPanel userProcessContainer;
    // the whole system (networks, hospitals, logins) so we can change it
    private EcoSystem system;
    private UserAccount account;

    public SystemAdminWorkAreaJPanel(JPanel userProcessContainer, UserAccount account, EcoSystem system) {
        this.account = account;
        initComponents();
        this.userProcessContainer = userProcessContainer;
        this.system = system;
        // make the title bold and bigger
        lblTitle.setFont(lblTitle.getFont().deriveFont(java.awt.Font.BOLD, 18f));
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitle = new javax.swing.JLabel();
        btnManageNetworks = new javax.swing.JButton();
        btnManageEnterprises = new javax.swing.JButton();
        btnManageAdmins = new javax.swing.JButton();
        btnNetworkReport = new javax.swing.JButton();
        btnOrganJourney = new javax.swing.JButton();
        btnMyProfile = new javax.swing.JButton();

        lblTitle.setText("System Admin");

        btnManageNetworks.setText("Manage Networks");
        btnManageNetworks.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnManageNetworksActionPerformed(evt);
            }
        });

        btnManageEnterprises.setText("Manage Enterprises");
        btnManageEnterprises.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnManageEnterprisesActionPerformed(evt);
            }
        });

        btnManageAdmins.setText("Manage Enterprise Admins");
        btnManageAdmins.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnManageAdminsActionPerformed(evt);
            }
        });

        btnNetworkReport.setText("Network Report");
        btnNetworkReport.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNetworkReportActionPerformed(evt);
            }
        });

        btnOrganJourney.setText("Organ Journey");
        btnOrganJourney.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnOrganJourneyActionPerformed(evt);
            }
        });

        btnMyProfile.setText("My Profile");
        btnMyProfile.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMyProfileActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitle)
                    .addComponent(btnManageNetworks, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnManageEnterprises, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnManageAdmins, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnNetworkReport, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnOrganJourney, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnMyProfile, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblTitle)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnManageNetworks)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnManageEnterprises)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnManageAdmins)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnNetworkReport)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnOrganJourney)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnMyProfile)
                .addContainerGap(8, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnManageNetworksActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnManageNetworksActionPerformed
        // open the Manage Networks screen on top of the menu
        ManageNetworksJPanel panel = new ManageNetworksJPanel(userProcessContainer, system);
        userProcessContainer.add("ManageNetworks", panel);
        CardLayout layout = (CardLayout) userProcessContainer.getLayout();
        layout.next(userProcessContainer);
    }//GEN-LAST:event_btnManageNetworksActionPerformed

    private void btnManageEnterprisesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnManageEnterprisesActionPerformed
        // open the Manage Enterprises screen
        ManageEnterprisesJPanel panel = new ManageEnterprisesJPanel(userProcessContainer, system);
        userProcessContainer.add("ManageEnterprises", panel);
        CardLayout layout = (CardLayout) userProcessContainer.getLayout();
        layout.next(userProcessContainer);
    }//GEN-LAST:event_btnManageEnterprisesActionPerformed

    private void btnManageAdminsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnManageAdminsActionPerformed
        // open the Manage Enterprise Admins screen
        ManageEnterpriseAdminsJPanel panel = new ManageEnterpriseAdminsJPanel(userProcessContainer, system);
        userProcessContainer.add("ManageAdmins", panel);
        CardLayout layout = (CardLayout) userProcessContainer.getLayout();
        layout.next(userProcessContainer);
    }//GEN-LAST:event_btnManageAdminsActionPerformed

    private void btnNetworkReportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNetworkReportActionPerformed
        // open Asmita's network report, her Back button brings you back here
        NetworkReportJPanel panel = new NetworkReportJPanel(userProcessContainer, system);
        userProcessContainer.add("NetworkReport", panel);
        CardLayout layout = (CardLayout) userProcessContainer.getLayout();
        layout.next(userProcessContainer);
    }//GEN-LAST:event_btnNetworkReportActionPerformed

    private void btnOrganJourneyActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnOrganJourneyActionPerformed
        // TODO add your handling code here:
        OrganJourneyJPanel page = new OrganJourneyJPanel(userProcessContainer, system);
        userProcessContainer.add("OrganJourney", page);
        ((CardLayout) userProcessContainer.getLayout()).next(userProcessContainer);
    }//GEN-LAST:event_btnOrganJourneyActionPerformed

    private void btnMyProfileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMyProfileActionPerformed
        // TODO add your handling code here:
        ManageProfileJPanel page = new ManageProfileJPanel(userProcessContainer, account);
        userProcessContainer.add("ManageProfile", page);
        ((CardLayout) userProcessContainer.getLayout()).next(userProcessContainer);
    }//GEN-LAST:event_btnMyProfileActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnManageAdmins;
    private javax.swing.JButton btnManageEnterprises;
    private javax.swing.JButton btnManageNetworks;
    private javax.swing.JButton btnMyProfile;
    private javax.swing.JButton btnNetworkReport;
    private javax.swing.JButton btnOrganJourney;
    private javax.swing.JLabel lblTitle;
    // End of variables declaration//GEN-END:variables
}

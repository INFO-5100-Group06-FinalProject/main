/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package UserInterface.RecipientHospital;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Enterprise.RecipientHospitalEnterprise;
import Business.Medical.BloodType;
import Business.Medical.OrganType;
import Business.Medical.Recipient;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import Business.Util.Validator;
import java.awt.CardLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
/**
 *
 * @author connorcotton
 */
public class WaitlistJPanel extends javax.swing.JPanel {

    private final JPanel CardSequencePanel;
    private final UserAccount account;
    private final Organization organization;
    private final RecipientHospitalEnterprise hospital;
    private final EcoSystem system;

    /** The Recipient objects behind each table row, in model order. */
    private List<Recipient> rows = new ArrayList<>();
    
        /** The form's values after they pass validation. */
    private record FormValues(String name, int age, BloodType bloodType, OrganType organ, int urgency) { }

    public WaitlistJPanel(JPanel container, UserAccount account,
            Organization organization, Enterprise enterprise, EcoSystem system) {
        this.CardSequencePanel = container;
        this.account = account;
        this.organization = organization;
        this.hospital = (RecipientHospitalEnterprise) enterprise;
        this.system = system;
        initComponents();
        setUpForm();
        refreshTable();
        updateButtons();
    }

    private void setUpForm() {
        // Dropdowns filled straight from the enums: no typos, always in sync
        cmbBloodType.setModel(new DefaultComboBoxModel<>(BloodType.values()));
        cmbOrgan.setModel(new DefaultComboBoxModel<>(OrganType.values()));
        spnUrgency.setModel(new SpinnerNumberModel(3, 1, 5, 1));   // start 3, min 1, max 5, step 1

        tblWaitlist.setModel(new DefaultTableModel(
                new Object[]{"ID", "Name", "Age", "Blood Type", "Organ Needed", "Urgency", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
            @Override
            public Class<?> getColumnClass(int col) {
                return (col == 2 || col == 5) ? Integer.class : Object.class;  // sort Age, Urgency as numbers
            }
        });
        tblWaitlist.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblWaitlist.setAutoCreateRowSorter(true);
        tblWaitlist.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedIntoForm();
                updateButtons();
            }
        });
    }

    /** Rebuilds the table from the hospital's waitlist. */
    private void refreshTable() {
        DefaultTableModel model = (DefaultTableModel) tblWaitlist.getModel();
        model.setRowCount(0);
        rows = new ArrayList<>(hospital.getWaitlist());
        for (Recipient r : rows) {
            model.addRow(new Object[]{r.getId(), r.getName(), r.getAge(), r.getBloodType(),
                r.getOrganNeeded(), r.getUrgency(), r.isTransplanted() ? "Transplanted" : "Waiting"});
        }
        lblCount.setText(rows.size() + " patients");
    }

    /** The patient in the selected row (sort-safe), or null. */
    private Recipient selectedRecipient() {
        int viewRow = tblWaitlist.getSelectedRow();
        if (viewRow < 0) return null;
        return rows.get(tblWaitlist.convertRowIndexToModel(viewRow));
    }

    private void selectRecipient(Recipient r) {
        int modelRow = rows.indexOf(r);
        if (modelRow < 0) return;
        int viewRow = tblWaitlist.convertRowIndexToView(modelRow);
        tblWaitlist.setRowSelectionInterval(viewRow, viewRow);
    }

    private void loadSelectedIntoForm() {
        Recipient r = selectedRecipient();
        if (r == null) return;
        txtName.setText(r.getName());
        txtAge.setText(String.valueOf(r.getAge()));
        cmbBloodType.setSelectedItem(r.getBloodType());
        cmbOrgan.setSelectedItem(r.getOrganNeeded());
        spnUrgency.setValue(r.getUrgency());
    }

    private void clearForm() {
        tblWaitlist.clearSelection();
        txtName.setText("");
        txtAge.setText("");
        cmbBloodType.setSelectedIndex(0);
        cmbOrgan.setSelectedIndex(0);
        spnUrgency.setValue(3);
        txtName.requestFocusInWindow();   // cursor ready in Name for the next entry
    }

    /** Update and Remove need a selected patient; transplanted patients can't be edited. */
    private void updateButtons() {
        Recipient r = selectedRecipient();
        btnUpdate.setEnabled(r != null && !r.isTransplanted());
        btnRemove.setEnabled(r != null);
    }

    /** Checks every field, reports ALL problems at once, returns null if any. */
    private FormValues readForm() {
        List<String> errors = new ArrayList<>();

        String name = txtName.getText().trim();
        if (!Validator.isValidName(name)) {
            errors.add("Name is required and may contain only letters, spaces, ' and -.");
        }

        int age = -1;
        try {
            age = Integer.parseInt(txtAge.getText().trim());
            if (!Validator.isValidAge(age)) errors.add("Age must be between 0 and 120.");
        } catch (NumberFormatException ex) {
            errors.add("Age must be a whole number.");
        }

        if (!errors.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fix the following:\n- " + String.join("\n- ", errors),
                    "Check the form", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return new FormValues(name, age, (BloodType) cmbBloodType.getSelectedItem(),
                (OrganType) cmbOrgan.getSelectedItem(), (Integer) spnUrgency.getValue());
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblWaitlistT = new javax.swing.JLabel();
        lblWaitlist = new javax.swing.JLabel();
        btnBack = new javax.swing.JButton();
        lblWaitlistT1 = new javax.swing.JLabel();
        lblName = new javax.swing.JLabel();
        lblAge = new javax.swing.JLabel();
        lblUrgency = new javax.swing.JLabel();
        lblBloodType = new javax.swing.JLabel();
        lblOrganNeeded = new javax.swing.JLabel();
        cmbOrgan = new javax.swing.JComboBox<>();
        cmbBloodType = new javax.swing.JComboBox<>();
        txtName = new javax.swing.JTextField();
        txtAge = new javax.swing.JTextField();
        spnUrgency = new javax.swing.JSpinner();
        btnAdd = new javax.swing.JButton();
        btnUpdate = new javax.swing.JButton();
        btnRemove = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblWaitlist = new javax.swing.JTable();
        lblCount = new javax.swing.JLabel();

        setBackground(new java.awt.Color(0, 153, 153));

        lblWaitlistT.setFont(new java.awt.Font("Helvetica Neue", 0, 24)); // NOI18N
        lblWaitlistT.setText("Patients Waiting for a Transplant");

        lblWaitlist.setFont(new java.awt.Font("Helvetica Neue", 1, 36)); // NOI18N
        lblWaitlist.setText("Waitlist");

        btnBack.setText("Back");
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });

        lblWaitlistT1.setFont(new java.awt.Font("Helvetica Neue", 0, 24)); // NOI18N
        lblWaitlistT1.setText("Patient Details");

        lblName.setFont(new java.awt.Font("Helvetica Neue", 0, 18)); // NOI18N
        lblName.setText("Name");

        lblAge.setFont(new java.awt.Font("Helvetica Neue", 0, 18)); // NOI18N
        lblAge.setText("Age");

        lblUrgency.setFont(new java.awt.Font("Helvetica Neue", 0, 18)); // NOI18N
        lblUrgency.setText("Urgency (1-5)");

        lblBloodType.setFont(new java.awt.Font("Helvetica Neue", 0, 18)); // NOI18N
        lblBloodType.setText("Blood Type");

        lblOrganNeeded.setFont(new java.awt.Font("Helvetica Neue", 0, 18)); // NOI18N
        lblOrganNeeded.setText("Organ Needed");

        cmbOrgan.setModel(new javax.swing.DefaultComboBoxModel<>(OrganType.values()));

        cmbBloodType.setModel(new javax.swing.DefaultComboBoxModel<>(BloodType.values()));

        btnAdd.setText("Add Patient");
        btnAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddActionPerformed(evt);
            }
        });

        btnUpdate.setText("Update");
        btnUpdate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUpdateActionPerformed(evt);
            }
        });

        btnRemove.setText("Remove Patient");
        btnRemove.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRemoveActionPerformed(evt);
            }
        });

        btnClear.setText("Clear Form");
        btnClear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClearActionPerformed(evt);
            }
        });

        tblWaitlist.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Name", "Age", "Blood Type", "Organ Needed", "Urgency", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblWaitlist);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 725, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(btnAdd)
                            .addGap(46, 46, 46)
                            .addComponent(btnUpdate)
                            .addGap(18, 18, 18)
                            .addComponent(btnRemove)
                            .addGap(46, 46, 46)
                            .addComponent(btnClear))
                        .addComponent(lblWaitlistT1, javax.swing.GroupLayout.PREFERRED_SIZE, 386, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(lblWaitlistT, javax.swing.GroupLayout.PREFERRED_SIZE, 386, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lblCount))
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(lblUrgency)
                            .addGap(18, 18, 18)
                            .addComponent(spnUrgency, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(layout.createSequentialGroup()
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addGroup(layout.createSequentialGroup()
                                    .addComponent(lblAge, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(txtAge, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(lblOrganNeeded))
                                .addGroup(layout.createSequentialGroup()
                                    .addComponent(lblName, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(txtName, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(lblBloodType))
                                .addComponent(lblWaitlist, javax.swing.GroupLayout.PREFERRED_SIZE, 400, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(layout.createSequentialGroup()
                                    .addGap(253, 253, 253)
                                    .addComponent(btnBack))
                                .addGroup(layout.createSequentialGroup()
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(cmbBloodType, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(cmbOrgan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))))))
                .addContainerGap(223, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addComponent(lblWaitlist, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(btnBack))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblWaitlistT, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCount))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 228, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblWaitlistT1, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblName, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblBloodType, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbBloodType, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblAge, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblOrganNeeded, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbOrgan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtAge, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblUrgency, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(spnUrgency, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(32, 32, 32)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAdd)
                    .addComponent(btnUpdate)
                    .addComponent(btnRemove)
                    .addComponent(btnClear))
                .addContainerGap(15, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        // TODO add your handling code here:
        CardSequencePanel.remove(this);
        ((CardLayout) CardSequencePanel.getLayout()).next(CardSequencePanel);
    }//GEN-LAST:event_btnBackActionPerformed

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        // TODO add your handling code here:
        FormValues v = readForm();
        if (v == null) return;
        try {
            Recipient r = hospital.addToWaitlist(v.name(), v.age(), v.bloodType(), v.organ(), v.urgency());
            refreshTable();
            clearForm();
            JOptionPane.showMessageDialog(this, r.getName() + " added to the waitlist as " + r.getId() + ".");
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot add", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
        // TODO add your handling code here:
        Recipient r = selectedRecipient();
        if (r == null) return;
        FormValues v = readForm();
        if (v == null) return;
        try {
            r.setName(v.name());
            r.setAge(v.age());
            r.setBloodType(v.bloodType());
            r.setOrganNeeded(v.organ());
            r.setUrgency(v.urgency());
            refreshTable();
            selectRecipient(r);   // keep the edited patient highlighted
            JOptionPane.showMessageDialog(this, r.getName() + " updated.");
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot update", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_btnUpdateActionPerformed

    private void btnRemoveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRemoveActionPerformed
        // TODO add your handling code here:
                Recipient r = selectedRecipient();
        if (r == null) return;
        int ok = JOptionPane.showConfirmDialog(this,
                "Remove " + r.getName() + " (" + r.getId() + ") from the waitlist?",
                "Confirm removal", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        hospital.removeFromWaitlist(r);
        refreshTable();
        clearForm();
    }//GEN-LAST:event_btnRemoveActionPerformed

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        // TODO add your handling code here:
                clearForm();
    }//GEN-LAST:event_btnClearActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnRemove;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JComboBox<BloodType> cmbBloodType;
    private javax.swing.JComboBox<OrganType> cmbOrgan;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblAge;
    private javax.swing.JLabel lblBloodType;
    private javax.swing.JLabel lblCount;
    private javax.swing.JLabel lblName;
    private javax.swing.JLabel lblOrganNeeded;
    private javax.swing.JLabel lblUrgency;
    private javax.swing.JLabel lblWaitlist;
    private javax.swing.JLabel lblWaitlistT;
    private javax.swing.JLabel lblWaitlistT1;
    private javax.swing.JSpinner spnUrgency;
    private javax.swing.JTable tblWaitlist;
    private javax.swing.JTextField txtAge;
    private javax.swing.JTextField txtName;
    // End of variables declaration//GEN-END:variables
}

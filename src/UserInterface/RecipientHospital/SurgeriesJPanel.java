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
import Business.Organization.OrganizationType;
import Business.UserAccount.UserAccount;
import Business.WorkQueue.OrganOfferRequest;
import Business.WorkQueue.PatientPrepRequest;
import UserInterface.Common.WorkQueueTableJPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerDateModel;
import javax.swing.table.DefaultTableModel;

public class SurgeriesJPanel extends javax.swing.JPanel {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("MMM d, HH:mm");

    private final JPanel CardSequencePanel;
    private final UserAccount account;
    private final Organization organization;
    private final RecipientHospitalEnterprise hospital;
    private final EcoSystem system;

    /** The accepted offers behind each row of tblAccepted. */
    private List<OrganOfferRequest> rows = new ArrayList<>();
    private WorkQueueTableJPanel prepTable;

    public SurgeriesJPanel(JPanel container, UserAccount account,
            Organization organization, Enterprise enterprise, EcoSystem system) {
        this.CardSequencePanel = container;
        this.account = account;
        this.organization = organization;
        this.hospital = (RecipientHospitalEnterprise) enterprise;
        this.system = system;
        initComponents();
        setUpTables();
        refreshAccepted();
        updateScheduleControls();
    }
    private void setUpTables() {
        tblAccepted.setModel(new DefaultTableModel(
                new Object[]{"Organ", "Patient", "Blood Type", "Urgency", "Hours Left", "Surgery Prep"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
            @Override
            public Class<?> getColumnClass(int col) {
                return col == 3 ? Integer.class : col == 4 ? Double.class : Object.class;
            }
        });
        tblAccepted.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblAccepted.setAutoCreateRowSorter(true);
        tblAccepted.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) updateScheduleControls();
        });

        spnSurgeryTime.setModel(new SpinnerDateModel());
        spnSurgeryTime.setEditor(new JSpinner.DateEditor(spnSurgeryTime, "MMM d, yyyy  HH:mm"));

        prepTable = new WorkQueueTableJPanel(account.getWorkQueue(), PatientPrepRequest.class);
        prepTablePanel.add(prepTable, BorderLayout.CENTER);
    }

    private void refreshAccepted() {
        DefaultTableModel model = (DefaultTableModel) tblAccepted.getModel();
        model.setRowCount(0);
        rows = hospital.getAcceptedOffers();
        for (OrganOfferRequest offer : rows) {
            Organ organ = offer.getOrgan();
            Recipient patient = offer.getMatchedRecipient();
            Double hoursLeft = patient.isTransplanted() ? null : Math.round(organ.hoursRemaining() * 10) / 10.0;
            model.addRow(new Object[]{organ, patient.getName(), patient.getBloodType(),
                patient.getUrgency(), hoursLeft, prepStatus(patient)});
        }
    }

    private String prepStatus(Recipient patient) {
        if (patient.isTransplanted()) return "Transplanted";
        PatientPrepRequest prep = hospital.findPrepFor(patient);
        if (prep == null) return "Not scheduled";
        if (prep.isPatientReady()) return "Patient ready";
        return "Prep " + prep.getStatus().toString().toLowerCase();
    }

    private OrganOfferRequest selectedOffer() {
        int viewRow = tblAccepted.getSelectedRow();
        if (viewRow < 0) return null;
        return rows.get(tblAccepted.convertRowIndexToModel(viewRow));
    }

    private void updateScheduleControls() {
        OrganOfferRequest offer = selectedOffer();
        boolean canSchedule = offer != null
                && !offer.getMatchedRecipient().isTransplanted()
                && offer.getOrgan().isViable()
                && hospital.findPrepFor(offer.getMatchedRecipient()) == null;
        btnSchedule.setEnabled(canSchedule);
        spnSurgeryTime.setEnabled(canSchedule);

        if (canSchedule) {
            LocalDateTime suggested = offer.getOrgan().getExpiresAt().minusHours(2);
            if (suggested.isBefore(LocalDateTime.now())) suggested = LocalDateTime.now().plusMinutes(30);
            spnSurgeryTime.setValue(toDate(suggested));
            lblDeadline.setText("Organ expires " + TIME.format(offer.getOrgan().getExpiresAt())
                    + ". Surgery must start before then.");
        } else {
            lblDeadline.setText(offer == null ? "Select an accepted organ to schedule surgery."
                    : "Surgery already scheduled, organ expired, or transplant done.");
        }
    }

    private static Date toDate(LocalDateTime t) {
        return Date.from(t.atZone(ZoneId.systemDefault()).toInstant());
    }

    private static LocalDateTime toLocalDateTime(Date d) {
        return LocalDateTime.ofInstant(d.toInstant(), ZoneId.systemDefault());
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblAccepted = new javax.swing.JLabel();
        lblSurgeries = new javax.swing.JLabel();
        btnBack = new javax.swing.JButton();
        lblMyPrep = new javax.swing.JLabel();
        lblName = new javax.swing.JLabel();
        lblDeadline = new javax.swing.JLabel();
        spnSurgeryTime = new javax.swing.JSpinner();
        btnSchedule = new javax.swing.JButton();
        btnRefresh = new javax.swing.JButton();
        prepTablePanel = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblAccepted = new javax.swing.JTable();

        setBackground(new java.awt.Color(0, 153, 153));

        lblAccepted.setFont(new java.awt.Font("Helvetica Neue", 0, 24)); // NOI18N
        lblAccepted.setText("Accepted Organs");

        lblSurgeries.setFont(new java.awt.Font("Helvetica Neue", 1, 36)); // NOI18N
        lblSurgeries.setText("Surgeries");

        btnBack.setText("Back");
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });

        lblMyPrep.setFont(new java.awt.Font("Helvetica Neue", 0, 24)); // NOI18N
        lblMyPrep.setText("My Surgery Prep Request");

        lblName.setFont(new java.awt.Font("Helvetica Neue", 0, 18)); // NOI18N
        lblName.setText("Surgery Time");

        lblDeadline.setFont(new java.awt.Font("Helvetica Neue", 0, 12)); // NOI18N

        btnSchedule.setText("Schedule Surgery");
        btnSchedule.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnScheduleActionPerformed(evt);
            }
        });

        btnRefresh.setText("Refresh");
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });

        prepTablePanel.setLayout(new java.awt.BorderLayout());

        tblAccepted.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Organ", "Patient", "Blood Type", "Urgency", "Hours Left", "Surgery Prep"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblAccepted);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(130, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblMyPrep, javax.swing.GroupLayout.PREFERRED_SIZE, 386, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblAccepted, javax.swing.GroupLayout.PREFERRED_SIZE, 386, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblSurgeries, javax.swing.GroupLayout.PREFERRED_SIZE, 400, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(253, 253, 253)
                        .addComponent(btnBack))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(8, 8, 8)
                        .addComponent(lblName, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(spnSurgeryTime, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(45, 45, 45)
                        .addComponent(btnSchedule)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnRefresh))
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addComponent(lblDeadline, javax.swing.GroupLayout.PREFERRED_SIZE, 671, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 685, Short.MAX_VALUE)
                            .addComponent(prepTablePanel, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addGap(45, 45, 45))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addComponent(lblSurgeries, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(btnBack))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblAccepted, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblName, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(spnSurgeryTime, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSchedule)
                    .addComponent(btnRefresh))
                .addGap(2, 2, 2)
                .addComponent(lblDeadline, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblMyPrep, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(47, 47, 47)
                .addComponent(prepTablePanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(224, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        // TODO add your handling code here:
        CardSequencePanel.remove(this);
        ((CardLayout) CardSequencePanel.getLayout()).next(CardSequencePanel);
    }//GEN-LAST:event_btnBackActionPerformed

    private void btnScheduleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnScheduleActionPerformed
        // TODO add your handling code here:
                OrganOfferRequest offer = selectedOffer();
        if (offer == null) return;
        Organ organ = offer.getOrgan();
        Recipient patient = offer.getMatchedRecipient();
        LocalDateTime surgeryTime = toLocalDateTime((Date) spnSurgeryTime.getValue());

        if (!surgeryTime.isAfter(LocalDateTime.now())) {
            JOptionPane.showMessageDialog(this, "Surgery time must be in the future.",
                    "Check the time", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!surgeryTime.isBefore(organ.getExpiresAt())) {
            JOptionPane.showMessageDialog(this, "Surgery must start before the organ expires.",
                    "Check the time", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            PatientPrepRequest prep = new PatientPrepRequest(account, patient, surgeryTime,
                    "Prepare " + patient.getName() + " for " + organ.getType() + " transplant");
            prep.submitTo(hospital.findOrganization(OrganizationType.PATIENT_CARE));

            JOptionPane.showMessageDialog(this, "Surgery scheduled for " + patient.getName()
                    + ".\nPatient Prep request " + prep.getId() + " sent to Patient Care.");
            refreshAccepted();
            prepTable.refresh();
            updateScheduleControls();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot schedule", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_btnScheduleActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        // TODO add your handling code here:
                refreshAccepted();
        prepTable.refresh();
        updateScheduleControls();
        
    }//GEN-LAST:event_btnRefreshActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnSchedule;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblAccepted;
    private javax.swing.JLabel lblDeadline;
    private javax.swing.JLabel lblMyPrep;
    private javax.swing.JLabel lblName;
    private javax.swing.JLabel lblSurgeries;
    private javax.swing.JPanel prepTablePanel;
    private javax.swing.JSpinner spnSurgeryTime;
    private javax.swing.JTable tblAccepted;
    // End of variables declaration//GEN-END:variables
}

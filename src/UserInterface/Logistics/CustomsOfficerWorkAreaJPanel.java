/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package UserInterface.Logistics;

/**
 *
 * @author asmita
 */
import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import Business.WorkQueue.CustomsClearanceRequest;
import Business.WorkQueue.RequestStatus;
import Business.WorkQueue.WorkRequest;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import UserInterface.Common.ManageProfileJPanel;

public class CustomsOfficerWorkAreaJPanel extends JPanel {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final JPanel container;
    private final UserAccount account;
    private final Organization organization;
    private final Enterprise enterprise;
    private final EcoSystem system;

    private final JTable requestTable;
    private final DefaultTableModel tableModel;
    private final JComboBox<String> statusFilterCombo;
    private final JTextField permitField;

    public CustomsOfficerWorkAreaJPanel(JPanel container, UserAccount account,
                                        Organization organization, Enterprise enterprise, EcoSystem system) {
        this.container = container;
        this.account = account;
        this.organization = organization;
        this.enterprise = enterprise;
        this.system = system;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Top Header + Filter
        JPanel topPanel = new JPanel(new BorderLayout(10, 5));
        JLabel titleLabel = new JLabel("Customs Clearance Work Area — " + account.getEmployee().getName());
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        topPanel.add(titleLabel, BorderLayout.WEST);

        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightHeader.add(new JLabel("Filter Status:"));
        statusFilterCombo = new JComboBox<>(new String[]{"ALL", "SENT", "ASSIGNED", "PROCESSING", "COMPLETED", "REJECTED"});
        statusFilterCombo.addActionListener(e -> populateTable());
        rightHeader.add(statusFilterCombo);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> populateTable());
        rightHeader.add(refreshBtn);

        JButton profileBtn = new JButton("My Profile");
        profileBtn.addActionListener(e -> openProfile());
        rightHeader.add(profileBtn);

        topPanel.add(rightHeader, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // Center Table
        String[] cols = {"Request ID", "Transport ID", "Organ", "Route", "Sender", "Assigned To", "Status", "Permit #", "Requested At"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        requestTable = new JTable(tableModel);
        requestTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        requestTable.setAutoCreateRowSorter(true);
        add(new JScrollPane(requestTable), BorderLayout.CENTER);

        // Bottom Action Controls
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        actionPanel.setBorder(BorderFactory.createTitledBorder("Customs Inspection & Clearance Actions"));

        JButton assignBtn = new JButton("Assign to Me");
        assignBtn.addActionListener(e -> handleAssign());
        actionPanel.add(assignBtn);

        JButton processBtn = new JButton("Start Inspection");
        processBtn.addActionListener(e -> handleStartProcessing());
        actionPanel.add(processBtn);

        actionPanel.add(new JLabel("Permit #:"));
        permitField = new JTextField(14);
        actionPanel.add(permitField);

        JButton approveBtn = new JButton("Approve Clearance");
        approveBtn.addActionListener(e -> handleApprove());
        actionPanel.add(approveBtn);

        JButton rejectBtn = new JButton("Reject");
        rejectBtn.addActionListener(e -> handleReject());
        actionPanel.add(rejectBtn);

        add(actionPanel, BorderLayout.SOUTH);

        populateTable();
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

    private void openProfile() {
        ManageProfileJPanel page = new ManageProfileJPanel(container, account);
        container.add("ManageProfile", page);
        ((CardLayout) container.getLayout()).next(container);
    }
    
}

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
import Business.Organization.OrganizationType;
import Business.UserAccount.UserAccount;
import Business.WorkQueue.CustomsClearanceRequest;
import Business.WorkQueue.DeliveryConfirmationRequest;
import Business.WorkQueue.RequestStatus;
import Business.WorkQueue.TransportRequest;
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
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import UserInterface.Common.ManageProfileJPanel;

public class CourierWorkAreaJPanel extends JPanel {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final JPanel container;
    private final UserAccount account;
    private final Organization organization;
    private final Enterprise enterprise;
    private final EcoSystem system;

    private final JTable transportTable;
    private final DefaultTableModel tableModel;
    private final JComboBox<String> statusFilterCombo;

    public CourierWorkAreaJPanel(JPanel container, UserAccount account,
                                 Organization organization, Enterprise enterprise, EcoSystem system) {
        this.container = container;
        this.account = account;
        this.organization = organization;
        this.enterprise = enterprise;
        this.system = system;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Top Header
        JPanel topPanel = new JPanel(new BorderLayout(10, 5));
        JLabel titleLabel = new JLabel("Medical Courier Work Area — " + account.getEmployee().getName());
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
        String[] cols = {"Request ID", "Organ", "Pickup", "Dropoff", "Hrs Left", "Picked Up", "Customs Status", "Transport Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        transportTable = new JTable(tableModel);
        transportTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        transportTable.setAutoCreateRowSorter(true);
        add(new JScrollPane(transportTable), BorderLayout.CENTER);

        // Bottom Action Buttons
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        actionPanel.setBorder(BorderFactory.createTitledBorder("Shipment & Cross-Border Actions"));

        JButton assignBtn = new JButton("Assign to Me");
        assignBtn.addActionListener(e -> handleAssign());
        actionPanel.add(assignBtn);

        JButton pickupBtn = new JButton("Start & Mark Picked Up");
        pickupBtn.addActionListener(e -> handlePickup());
        actionPanel.add(pickupBtn);

        JButton customsBtn = new JButton("Request Customs Clearance");
        customsBtn.addActionListener(e -> handleRequestCustoms());
        actionPanel.add(customsBtn);

        JButton deliverBtn = new JButton("Confirm Delivery to Hospital");
        deliverBtn.addActionListener(e -> handleConfirmDelivery());
        actionPanel.add(deliverBtn);

        add(actionPanel, BorderLayout.SOUTH);

        populateTable();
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

    private void openProfile() {
        ManageProfileJPanel page = new ManageProfileJPanel(container, account);
        container.add("ManageProfile", page);
        ((CardLayout) container.getLayout()).next(container);
    }
}
    


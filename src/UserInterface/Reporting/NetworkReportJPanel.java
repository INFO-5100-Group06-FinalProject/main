/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package UserInterface.Reporting;

/**
 *
 * @author asmita
 */

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Network.Network;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import Business.WorkQueue.DeliveryConfirmationRequest;
import Business.WorkQueue.RequestStatus;
import Business.WorkQueue.WorkRequest;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

public class NetworkReportJPanel extends JPanel {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final JPanel container;
    private final EcoSystem system;

    private final JLabel totalReqVal = new JLabel("0", SwingConstants.CENTER);
    private final JLabel crossEntVal = new JLabel("0", SwingConstants.CENTER);
    private final JLabel avgTimeVal = new JLabel("N/A", SwingConstants.CENTER);
    private final JLabel onTimeVal = new JLabel("N/A", SwingConstants.CENTER);

    private final DefaultTableModel statusModel;
    private final DefaultTableModel enterpriseModel;
    private final DefaultTableModel deliveryModel;

    public NetworkReportJPanel(JPanel container, EcoSystem system) {
        this.container = container;
        this.system = system;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Network & System Performance Report");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        headerPanel.add(title, BorderLayout.WEST);

        JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton refreshBtn = new JButton("Refresh Metrics");
        refreshBtn.addActionListener(e -> refreshReport());
        btnGroup.add(refreshBtn);

        JButton backBtn = new JButton("Back");
        backBtn.addActionListener(e -> goBack());
        btnGroup.add(backBtn);
        headerPanel.add(btnGroup, BorderLayout.EAST);

        // KPI Summary Cards
        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 12, 0));
        kpiGrid.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
        kpiGrid.add(buildKpiCard("Total Unique Requests", totalReqVal));
        kpiGrid.add(buildKpiCard("Cross-Enterprise Requests", crossEntVal));
        kpiGrid.add(buildKpiCard("Avg Resolution Time", avgTimeVal));
        kpiGrid.add(buildKpiCard("On-Time Organ Delivery", onTimeVal));

        JPanel northWrapper = new JPanel(new BorderLayout());
        northWrapper.add(headerPanel, BorderLayout.NORTH);
        northWrapper.add(kpiGrid, BorderLayout.CENTER);
        add(northWrapper, BorderLayout.NORTH);

        // Tabbed Sortable Tables
        JTabbedPane tabs = new JTabbedPane();

        statusModel = createReadOnlyModel(new String[]{"Status", "Request Count", "Share (%)"});
        JTable statusTable = createSortableTable(statusModel);
        tabs.addTab("Requests by Status", new JScrollPane(statusTable));

        enterpriseModel = createReadOnlyModel(new String[]{
            "Enterprise", "Country", "Organizations", "Accounts", "Requests Involved", "Completed", "Cross-Enterprise"
        });
        JTable enterpriseTable = createSortableTable(enterpriseModel);
        tabs.addTab("Enterprise Breakdown", new JScrollPane(enterpriseTable));

        deliveryModel = createReadOnlyModel(new String[]{
            "Delivery ID", "Organ", "Condition", "Delivered At", "Organ Deadline", "Within Time Limit?"
        });
        JTable deliveryTable = createSortableTable(deliveryModel);
        tabs.addTab("Organ Delivery Timeliness", new JScrollPane(deliveryTable));

        add(tabs, BorderLayout.CENTER);

        refreshReport();
    }

    private JPanel buildKpiCard(String labelText, JLabel valueLabel) {
        JPanel card = new JPanel(new BorderLayout(4, 4));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        JLabel title = new JLabel(labelText, SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.PLAIN, 12));
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        card.add(title, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private DefaultTableModel createReadOnlyModel(String[] cols) {
        return new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable createSortableTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setAutoCreateRowSorter(true);
        return table;
    }

    public final void refreshReport() {
        List<WorkRequest> uniqueRequests = collectAllUniqueRequests();
        int total = uniqueRequests.size();

        Map<RequestStatus, Integer> byStatus = new EnumMap<>(RequestStatus.class);
        for (RequestStatus rs : RequestStatus.values()) {
            byStatus.put(rs, 0);
        }

        int crossEnterpriseCount = 0;
        long totalMinutes = 0;
        int resolvedWithTimestamps = 0;
        int totalDeliveries = 0;
        int onTimeDeliveries = 0;

        deliveryModel.setRowCount(0);

        for (WorkRequest wr : uniqueRequests) {
            if (wr.getStatus() != null) {
                byStatus.put(wr.getStatus(), byStatus.get(wr.getStatus()) + 1);
            }
            if (wr.isCrossEnterprise()) {
                crossEnterpriseCount++;
            }
            if (wr.getRequestDate() != null && wr.getResolveDate() != null) {
                long mins = Math.max(0, Duration.between(wr.getRequestDate(), wr.getResolveDate()).toMinutes());
                totalMinutes += mins;
                resolvedWithTimestamps++;
            }
            if (wr instanceof DeliveryConfirmationRequest dcr) {
                totalDeliveries++;
                boolean timely = dcr.deliveredWithinTimeLimit();
                if (timely) onTimeDeliveries++;

                deliveryModel.addRow(new Object[]{
                    dcr.getId(),
                    dcr.getTransport().getOrgan().getType(),
                    dcr.getOrganCondition(),
                    dcr.getDeliveredAt() != null ? dcr.getDeliveredAt().format(FMT) : "-",
                    dcr.getTransport().getDeadline() != null ? dcr.getTransport().getDeadline().format(FMT) : "-",
                    timely ? "YES (On Time)" : "NO (Expired)"
                });
            }
        }

        totalReqVal.setText(String.valueOf(total));
        crossEntVal.setText(String.valueOf(crossEnterpriseCount));

        if (resolvedWithTimestamps > 0) {
            double avgMins = (double) totalMinutes / resolvedWithTimestamps;
            avgTimeVal.setText(String.format("%.1f mins", avgMins));
        } else {
            avgTimeVal.setText("0.0 mins");
        }

        if (totalDeliveries > 0) {
            double pct = (onTimeDeliveries * 100.0) / totalDeliveries;
            onTimeVal.setText(String.format("%.0f%% (%d/%d)", pct, onTimeDeliveries, totalDeliveries));
        } else {
            onTimeVal.setText("No deliveries yet");
        }

        // Populate Status Table
        statusModel.setRowCount(0);
        for (RequestStatus rs : RequestStatus.values()) {
            int count = byStatus.get(rs);
            String pct = total > 0 ? String.format("%.1f%%", (count * 100.0) / total) : "0.0%";
            statusModel.addRow(new Object[]{rs.name(), count, pct});
        }

        // Populate Enterprise Table
        enterpriseModel.setRowCount(0);
        if (system != null) {
            for (Network net : system.getNetworks()) {
                for (Enterprise ent : net.getEnterpriseDirectory().getEnterprises()) {
                    int orgCount = ent.getOrganizationDirectory().getOrganizations().size();
                    int accountCount = countAccounts(ent);
                    int involved = 0;
                    int completed = 0;
                    int crossEnt = 0;

                    for (WorkRequest wr : uniqueRequests) {
                        boolean isSenderEnt = wr.getSender() != null && wr.getSender().getEnterprise() == ent;
                        boolean isDestEnt = wr.getDestination() != null && wr.getDestination().getEnterprise() == ent;
                        if (isSenderEnt || isDestEnt) {
                            involved++;
                            if (wr.getStatus() == RequestStatus.COMPLETED) completed++;
                            if (wr.isCrossEnterprise()) crossEnt++;
                        }
                    }

                    enterpriseModel.addRow(new Object[]{
                        ent.getName(),
                        ent.getCountry(),
                        orgCount,
                        accountCount,
                        involved,
                        completed,
                        crossEnt
                    });
                }
            }
        }
    }

    private int countAccounts(Enterprise ent) {
        int count = ent.getUserAccountDirectory().getUserAccounts().size();
        for (Organization org : ent.getOrganizationDirectory().getOrganizations()) {
            count += org.getUserAccountDirectory().getUserAccounts().size();
        }
        return count;
    }

    private List<WorkRequest> collectAllUniqueRequests() {
        Map<String, WorkRequest> byId = new LinkedHashMap<>();
        if (system == null) return new ArrayList<>();

        addQueueRequests(byId, system.getWorkQueue().getWorkRequests());
        for (Network net : system.getNetworks()) {
            for (Enterprise ent : net.getEnterpriseDirectory().getEnterprises()) {
                addQueueRequests(byId, ent.getWorkQueue().getWorkRequests());
                for (UserAccount ua : ent.getUserAccountDirectory().getUserAccounts()) {
                    addQueueRequests(byId, ua.getWorkQueue().getWorkRequests());
                }
                for (Organization org : ent.getOrganizationDirectory().getOrganizations()) {
                    addQueueRequests(byId, org.getWorkQueue().getWorkRequests());
                    for (UserAccount ua : org.getUserAccountDirectory().getUserAccounts()) {
                        addQueueRequests(byId, ua.getWorkQueue().getWorkRequests());
                    }
                }
            }
        }
        return new ArrayList<>(byId.values());
    }

    private void addQueueRequests(Map<String, WorkRequest> map, List<WorkRequest> list) {
        if (list == null) return;
        for (WorkRequest wr : list) {
            if (wr != null && wr.getId() != null) {
                map.putIfAbsent(wr.getId(), wr);
            }
        }
    }

    private void goBack() {
        if (container != null && container.getLayout() instanceof CardLayout cl) {
            container.remove(this);
            cl.previous(container);
        }
    }
}

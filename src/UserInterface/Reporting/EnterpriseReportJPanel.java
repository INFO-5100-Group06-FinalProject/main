/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package UserInterface.Reporting;

/**
 *
 * @author asmita
 */
import Business.Enterprise.Enterprise;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import Business.WorkQueue.RequestStatus;
import Business.WorkQueue.WorkRequest;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class EnterpriseReportJPanel extends JPanel {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final JPanel container;
    private final Enterprise enterprise;
    private final DefaultTableModel orgSummaryModel;
    private final DefaultTableModel requestLogModel;

    public EnterpriseReportJPanel(JPanel container, Enterprise enterprise) {
        this.container = container;
        this.enterprise = enterprise;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel topPanel = new JPanel(new BorderLayout());
        String entName = enterprise != null ? enterprise.getName() + " (" + enterprise.getCountry() + ")" : "Enterprise";
        JLabel title = new JLabel("Enterprise Activity Report — " + entName);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        topPanel.add(title, BorderLayout.WEST);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> populateReport());
        buttons.add(refreshBtn);

        JButton backBtn = new JButton("Back");
        backBtn.addActionListener(e -> goBack());
        buttons.add(backBtn);
        topPanel.add(buttons, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        orgSummaryModel = new DefaultTableModel(
            new String[]{"Organization", "Staff Accounts", "Queue Total", "Open (Sent/Assigned/Proc)", "Completed", "Rejected/Cancelled"}, 0
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable orgTable = new JTable(orgSummaryModel);
        orgTable.setAutoCreateRowSorter(true);

        requestLogModel = new DefaultTableModel(
            new String[]{"Request ID", "Type", "Sender", "Destination", "Cross-Enterprise", "Status", "Requested At"}, 0
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable reqTable = new JTable(requestLogModel);
        reqTable.setAutoCreateRowSorter(true);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(orgTable), new JScrollPane(reqTable));
        split.setResizeWeight(0.35);
        add(split, BorderLayout.CENTER);

        populateReport();
    }

    public final void populateReport() {
        orgSummaryModel.setRowCount(0);
        requestLogModel.setRowCount(0);
        if (enterprise == null) return;

        Map<String, WorkRequest> enterpriseRequests = new LinkedHashMap<>();

        for (Organization org : enterprise.getOrganizationDirectory().getOrganizations()) {
            int staff = org.getUserAccountDirectory().getUserAccounts().size();
            List<WorkRequest> q = org.getWorkQueue().getWorkRequests();
            int open = 0, completed = 0, closedOther = 0;

            for (WorkRequest wr : q) {
                enterpriseRequests.putIfAbsent(wr.getId(), wr);
                if (wr.getStatus() == RequestStatus.COMPLETED) {
                    completed++;
                } else if (wr.getStatus() == RequestStatus.REJECTED || wr.getStatus() == RequestStatus.CANCELLED) {
                    closedOther++;
                } else {
                    open++;
                }
            }

            orgSummaryModel.addRow(new Object[]{
                org.getName(), staff, q.size(), open, completed, closedOther
            });
        }

        for (WorkRequest wr : new ArrayList<>(enterpriseRequests.values())) {
            requestLogModel.addRow(new Object[]{
                wr.getId(),
                wr.getRequestType(),
                wr.getSender() != null ? wr.getSender().getUsername() : "-",
                wr.getDestination() != null ? wr.getDestination().getName() : "-",
                wr.isCrossEnterprise() ? "Yes" : "No",
                wr.getStatus(),
                wr.getRequestDate() != null ? wr.getRequestDate().format(FMT) : "-"
            });
        }
    }

    private void goBack() {
        if (container != null && container.getLayout() instanceof CardLayout cl) {
            container.remove(this);
            cl.previous(container);
        }
    }
    
}

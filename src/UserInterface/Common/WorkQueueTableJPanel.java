package UserInterface.Common;

import Business.WorkQueue.DeliveryConfirmationRequest;
import Business.WorkQueue.OrganOfferRequest;
import Business.WorkQueue.RequestStatus;
import Business.WorkQueue.TransportRequest;
import Business.WorkQueue.WorkQueue;
import Business.WorkQueue.WorkRequest;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * The shared request table every work area drops in.
 *
 *   WorkQueueTableJPanel t = new WorkQueueTableJPanel(org.getWorkQueue(), OrganOfferRequest.class);
 *   t.addSelectionListener(this::updateButtons);
 *   WorkRequest selected = t.getSelectedRequest();   // null when nothing is picked
 *   t.refresh();                                     // after any status change
 *
 * Pass WorkRequest.class as the type to show every kind of request.
 */
public class WorkQueueTableJPanel extends JPanel {

    private static final String ALL = "All statuses";
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("MMM d HH:mm");

    private final WorkQueue queue;
    private final Class<? extends WorkRequest> typeFilter;
    private final RequestTableModel model = new RequestTableModel();
    private final JTable table = new JTable(model);
    private final JComboBox<Object> statusFilter = new JComboBox<>();
    private final JLabel countLabel = new JLabel();

    public WorkQueueTableJPanel(WorkQueue queue, Class<? extends WorkRequest> typeFilter) {
        if (queue == null) throw new IllegalArgumentException("A work queue is required.");
        this.queue = queue;
        this.typeFilter = typeFilter == null ? WorkRequest.class : typeFilter;
        buildLayout();
        refresh();
    }

    private void buildLayout() {
        setLayout(new BorderLayout(0, 6));

        statusFilter.addItem(ALL);
        for (RequestStatus s : RequestStatus.values()) statusFilter.addItem(s);
        statusFilter.addActionListener(e -> refresh());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.add(new JLabel("Show:"));
        top.add(statusFilter);
        top.add(countLabel);
        add(top, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        table.setRowHeight(24);
        table.setDefaultRenderer(LocalDateTime.class, new DateRenderer());
        table.getColumnModel().getColumn(RequestTableModel.HOURS_LEFT).setCellRenderer(new HoursLeftRenderer());
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    /** Reloads rows from the queue. Call after any change to a request. */
    public final void refresh() {
        WorkRequest keep = getSelectedRequest();
        Object picked = statusFilter.getSelectedItem();

        List<WorkRequest> rows = new ArrayList<>();
        for (WorkRequest r : queue.getWorkRequests()) {
            if (!typeFilter.isInstance(r)) continue;
            if (picked instanceof RequestStatus && r.getStatus() != picked) continue;
            rows.add(r);
        }
        model.setRows(rows);
        countLabel.setText(rows.size() + (rows.size() == 1 ? " request" : " requests"));

        if (keep != null) selectRequest(keep);
    }

    /** The request in the selected row, or null when no row is selected. */
    public WorkRequest getSelectedRequest() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) return null;
        // The table may be sorted, so translate the on-screen row to the model's row.
        return model.getRow(table.convertRowIndexToModel(viewRow));
    }

    public void selectRequest(WorkRequest request) {
        int modelRow = model.indexOf(request);
        if (modelRow < 0) return;
        int viewRow = table.convertRowIndexToView(modelRow);
        table.getSelectionModel().setSelectionInterval(viewRow, viewRow);
    }

    /** Runs the callback whenever the selected row changes, e.g. to enable buttons. */
    public void addSelectionListener(Runnable callback) {
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) callback.run();
        });
    }

    public JTable getTable() { return table; }

    // ------------------------------------------------------------ table model

    private static class RequestTableModel extends AbstractTableModel {

        static final int HOURS_LEFT = 7;
        private static final String[] COLUMNS =
                {"ID", "Type", "From", "From Enterprise", "Status", "Assigned To", "Sent", "Hours Left"};
        private static final Class<?>[] TYPES =
                {String.class, String.class, String.class, String.class, String.class, String.class,
                 LocalDateTime.class, Double.class};

        private List<WorkRequest> rows = new ArrayList<>();

        void setRows(List<WorkRequest> rows) {
            this.rows = rows;
            fireTableDataChanged();
        }

        WorkRequest getRow(int i) { return rows.get(i); }
        int indexOf(WorkRequest r) { return rows.indexOf(r); }

        @Override public int getRowCount() { return rows.size(); }
        @Override public int getColumnCount() { return COLUMNS.length; }
        @Override public String getColumnName(int c) { return COLUMNS[c]; }
        @Override public Class<?> getColumnClass(int c) { return TYPES[c]; }
        @Override public boolean isCellEditable(int r, int c) { return false; }

        @Override
        public Object getValueAt(int rowIndex, int col) {
            WorkRequest r = rows.get(rowIndex);
            switch (col) {
                case 0: return r.getId();
                case 1: return r.getRequestType();
                case 2: return r.getSender().getEmployee().getName();
                case 3: return r.getSender().getEnterprise() == null ? "System" : r.getSender().getEnterprise().getName();
                case 4: return r.getStatus() == null ? "" : r.getStatus().toString();
                case 5: return r.getReceiver() == null ? "" : r.getReceiver().getEmployee().getName();
                case 6: return r.getRequestDate();
                case 7: return hoursLeft(r);
                default: return null;
            }
        }

        /** Only requests that carry an organ have a clock; the rest show blank. */
        private static Double hoursLeft(WorkRequest r) {
            if (r.getStatus() == null || !r.getStatus().isOpen()) return null;
            if (r instanceof TransportRequest) return ((TransportRequest) r).hoursRemaining();
            if (r instanceof OrganOfferRequest) return ((OrganOfferRequest) r).getOrgan().hoursRemaining();
            if (r instanceof DeliveryConfirmationRequest) {
                return ((DeliveryConfirmationRequest) r).getTransport().hoursRemaining();
            }
            return null;
        }
    }

    // ------------------------------------------------------------ renderers

    private static class DateRenderer extends DefaultTableCellRenderer {
        @Override
        protected void setValue(Object value) {
            setText(value instanceof LocalDateTime ? TIME.format((LocalDateTime) value) : "");
        }
    }

    /** Shows "5.5 h"; amber under 4 hours, red under 1 hour or when expired. */
    private static class HoursLeftRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, value, selected, focus, row, col);
            setHorizontalAlignment(RIGHT);
            if (!(value instanceof Double)) {
                setText("");
                return this;
            }
            double h = (Double) value;
            setText(h <= 0 ? "Expired" : String.format("%.1f h", h));
            if (!selected) setForeground(h < 1 ? new Color(0xB3261E) : h < 4 ? new Color(0x9A6700) : t.getForeground());
            return this;
        }
    }
}
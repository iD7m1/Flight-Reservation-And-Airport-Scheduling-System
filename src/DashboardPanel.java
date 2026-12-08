import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class DashboardPanel extends JPanel {
    private final JComboBox<ComboItem> cbOrigin = new JComboBox<>();
    private final JComboBox<ComboItem> cbDest = new JComboBox<>();
    private final JComboBox<String> cbStatus = new JComboBox<>(
            new String[]{"ALL", "Scheduled", "Boarding", "Departed", "Landed", "Delayed", "Cancelled"});
    private final DefaultTableModel flightModel;

    private final JTextField txtItinerarySearch = new JTextField(25);
    private final DefaultTableModel itineraryModel;

    public DashboardPanel() {
        setLayout(new GridLayout(2, 1, 10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // --- TOP: Flight Schedule Board (Multi-table JOIN) ---
        JPanel flightPanel = new JPanel(new BorderLayout(6, 6));
        flightPanel.setBorder(new TitledBorder("Live Flight Schedule Lookup (JOIN: Flight, Airline, Airport, Gate, Terminal, Aircraft)"));

        JPanel flightFilters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        flightFilters.add(new JLabel("Origin:"));
        flightFilters.add(cbOrigin);
        flightFilters.add(new JLabel("Destination:"));
        flightFilters.add(cbDest);
        flightFilters.add(new JLabel("Status:"));
        flightFilters.add(cbStatus);
        JButton btnSearchFlights = new JButton("Filter Flights");
        JButton btnRefreshAll = new JButton("Refresh Dashboard");
        flightFilters.add(btnSearchFlights);
        flightFilters.add(btnRefreshAll);
        flightPanel.add(flightFilters, BorderLayout.NORTH);

        flightModel = new DefaultTableModel(
                new String[]{"Flight #", "Airline", "From", "To", "Terminal / Gate", "Aircraft", "Departure", "Arrival", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable flightTable = new JTable(flightModel);
        flightTable.setRowHeight(24);
        flightTable.setAutoCreateRowSorter(true);
        flightPanel.add(new JScrollPane(flightTable), BorderLayout.CENTER);
        add(flightPanel);

        // --- BOTTOM: Passenger Itinerary & Boarding Lookup (Multi-table JOIN) ---
        JPanel itinPanel = new JPanel(new BorderLayout(6, 6));
        itinPanel.setBorder(new TitledBorder("Passenger Ticket, Payment & Boarding Pass Lookup (JOIN: Passenger, Booking, PaymentReceipt, Ticket, Flight, BoardingPass)"));

        JPanel itinFilters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        itinFilters.add(new JLabel("Search Name / Passport / Booking / Flight:"));
        itinFilters.add(txtItinerarySearch);
        JButton btnSearchItin = new JButton("Search Itineraries");
        JButton btnClearItin = new JButton("Show All");
        itinFilters.add(btnSearchItin);
        itinFilters.add(btnClearItin);
        itinPanel.add(itinFilters, BorderLayout.NORTH);

        itineraryModel = new DefaultTableModel(
                new String[]{"Ticket #", "Booking Ref", "Booking Status", "Payment Method", "Passenger", "Passport", "Flight", "Route", "Seat / Class", "Boarding Pass", "Boarding Gate"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable itinTable = new JTable(itineraryModel);
        itinTable.setRowHeight(24);
        itinTable.setAutoCreateRowSorter(true);
        itinPanel.add(new JScrollPane(itinTable), BorderLayout.CENTER);
        add(itinPanel);

        // Listeners
        btnSearchFlights.addActionListener(e -> loadFlights());
        btnRefreshAll.addActionListener(e -> refreshAll());
        btnSearchItin.addActionListener(e -> loadItineraries(txtItinerarySearch.getText().trim()));
        txtItinerarySearch.addActionListener(e -> loadItineraries(txtItinerarySearch.getText().trim()));
        btnClearItin.addActionListener(e -> {
            txtItinerarySearch.setText("");
            loadItineraries("");
        });
    }

    public void refreshAll() {
        if (!loadAirportFilters()) return;
        if (!loadFlights()) return;
        loadItineraries(txtItinerarySearch.getText().trim());
    }

    private boolean loadAirportFilters() {
        cbOrigin.removeAllItems();
        cbDest.removeAllItems();
        cbOrigin.addItem(new ComboItem("ALL", "All Airports"));
        cbDest.addItem(new ComboItem("ALL", "All Airports"));

        String sql = "SELECT airport_code, CONCAT(airport_code, ' - ', city) FROM airport ORDER BY airport_code";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                ComboItem item = new ComboItem(rs.getString(1), rs.getString(2));
                cbOrigin.addItem(item);
                cbDest.addItem(new ComboItem(rs.getString(1), rs.getString(2)));
            }
            return true;
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, DBConnection.formatError(ex), "Database Connection Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private boolean loadFlights() {
        flightModel.setRowCount(0);
        ComboItem origin = (ComboItem) cbOrigin.getSelectedItem();
        ComboItem dest = (ComboItem) cbDest.getSelectedItem();
        String status = (String) cbStatus.getSelectedItem();

        StringBuilder sql = new StringBuilder(
                "SELECT f.flight_number, al.airline_name, " +
                "CONCAT(f.departure_airport, ' (', a1.city, ')'), " +
                "CONCAT(f.arrival_airport, ' (', a2.city, ')'), " +
                "COALESCE(CONCAT(t.terminal_name, ' - Gate ', g.gate_number), 'Unassigned'), " +
                "CONCAT(ac.tail_number, ' (', ac.model, ')'), " +
                "f.scheduled_departure, f.scheduled_arrival, f.flight_status " +
                "FROM flight f " +
                "JOIN airline al ON f.airline_code = al.airline_code " +
                "JOIN airport a1 ON f.departure_airport = a1.airport_code " +
                "JOIN airport a2 ON f.arrival_airport = a2.airport_code " +
                "JOIN aircraft ac ON f.aircraft_tail_number = ac.tail_number " +
                "LEFT JOIN gate g ON f.assigned_gate_id = g.gate_id " +
                "LEFT JOIN terminal t ON g.terminal_id = t.terminal_id " +
                "WHERE 1=1 "
        );

        boolean filterOrigin = origin != null && !"ALL".equals(origin.getValue());
        boolean filterDest = dest != null && !"ALL".equals(dest.getValue());
        boolean filterStatus = status != null && !"ALL".equals(status);

        if (filterOrigin) sql.append("AND f.departure_airport = ? ");
        if (filterDest) sql.append("AND f.arrival_airport = ? ");
        if (filterStatus) sql.append("AND f.flight_status = ? ");
        sql.append("ORDER BY f.scheduled_departure");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            int idx = 1;
            if (filterOrigin) stmt.setString(idx++, origin.getValue());
            if (filterDest) stmt.setString(idx++, dest.getValue());
            if (filterStatus) stmt.setString(idx++, status);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    flightModel.addRow(new Object[]{
                            rs.getString(1), rs.getString(2), rs.getString(3),
                            rs.getString(4), rs.getString(5), rs.getString(6),
                            rs.getString(7), rs.getString(8), rs.getString(9)
                    });
                }
            }
            return true;
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, DBConnection.formatError(ex), "Database Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private boolean loadItineraries(String query) {
        itineraryModel.setRowCount(0);
        String sql =
                "SELECT tk.ticket_id, b.booking_reference, b.booking_status, " +
                "COALESCE(pr.payment_method, 'Unpaid'), " +
                "CONCAT(p.first_name, ' ', p.last_name), p.passport_number, " +
                "f.flight_number, CONCAT(f.departure_airport, ' -> ', f.arrival_airport), " +
                "CONCAT(tk.seat_number, ' (', tk.cabin_class, ')'), " +
                "COALESCE(bp.barcode_data, 'Not Checked In'), " +
                "COALESCE(CONCAT('Gate ', g.gate_number), '-') " +
                "FROM ticket tk " +
                "JOIN booking b ON tk.booking_reference = b.booking_reference " +
                "JOIN passenger p ON tk.passenger_id = p.passenger_id " +
                "JOIN flight f ON tk.flight_number = f.flight_number " +
                "LEFT JOIN paymentreceipt pr ON b.booking_reference = pr.booking_reference " +
                "LEFT JOIN boardingpass bp ON tk.ticket_id = bp.ticket_id " +
                "LEFT JOIN gate g ON bp.boarding_gate_id = g.gate_id " +
                "WHERE CONCAT(p.first_name, ' ', p.last_name) LIKE ? " +
                "   OR p.passport_number LIKE ? " +
                "   OR b.booking_reference LIKE ? " +
                "   OR f.flight_number LIKE ? " +
                "ORDER BY tk.ticket_id";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            String p = "%" + query + "%";
            stmt.setString(1, p);
            stmt.setString(2, p);
            stmt.setString(3, p);
            stmt.setString(4, p);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    itineraryModel.addRow(new Object[]{
                            rs.getString(1), rs.getString(2), rs.getString(3),
                            rs.getString(4), rs.getString(5), rs.getString(6),
                            rs.getString(7), rs.getString(8), rs.getString(9),
                            rs.getString(10), rs.getString(11)
                    });
                }
            }
            return true;
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, DBConnection.formatError(ex), "Database Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
}
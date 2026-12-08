import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Arrays;
import java.util.Map;

public class MainApp extends JFrame {

    public MainApp() {
        setTitle("Flight Reservation & Airport Scheduling System - CSC 380 (Group 19)");
        setSize(1280, 760);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane(JTabbedPane.TOP, JTabbedPane.SCROLL_TAB_LAYOUT);

        // 0. Dashboard (JOIN Queries)
        DashboardPanel dashboard = new DashboardPanel();
        tabs.addTab("Dashboard & Search", dashboard);

        // 1. Airport
        tabs.addTab("Airports", new CrudTablePanel("airport", Arrays.asList(
                new CrudTablePanel.FieldDef("airport_code", "Airport Code (3 chars)", CrudTablePanel.FieldType.TEXT, true, false, false, null, null, null),
                new CrudTablePanel.FieldDef("name", "Airport Name", CrudTablePanel.FieldType.TEXT, false, false, false, null, null, null),
                new CrudTablePanel.FieldDef("city", "City", CrudTablePanel.FieldType.TEXT, false, false, false, null, null, null),
                new CrudTablePanel.FieldDef("country", "Country", CrudTablePanel.FieldType.TEXT, false, false, false, null, null, null),
                new CrudTablePanel.FieldDef("timezone", "Timezone", CrudTablePanel.FieldType.TEXT, false, false, false, null, null, "Asia/Riyadh")
        ), null));

        // 2. Terminal
        tabs.addTab("Terminals", new CrudTablePanel("terminal", Arrays.asList(
                new CrudTablePanel.FieldDef("terminal_id", "Terminal ID", CrudTablePanel.FieldType.INT, true, true, false, null, null, null),
                new CrudTablePanel.FieldDef("airport_code", "Airport (FK)", CrudTablePanel.FieldType.FK_STRING, false, false, false, null,
                        "SELECT airport_code, CONCAT(airport_code, ' - ', city, ' (', name, ')') FROM airport ORDER BY airport_code", null),
                new CrudTablePanel.FieldDef("terminal_name", "Terminal Name", CrudTablePanel.FieldType.TEXT, false, false, false, null, null, null)
        ), null));

        // 3. Gate
        tabs.addTab("Gates", new CrudTablePanel("gate", Arrays.asList(
                new CrudTablePanel.FieldDef("gate_id", "Gate ID", CrudTablePanel.FieldType.INT, true, true, false, null, null, null),
                new CrudTablePanel.FieldDef("terminal_id", "Terminal (FK)", CrudTablePanel.FieldType.FK_INT, false, false, false, null,
                        "SELECT terminal_id, CONCAT('#', terminal_id, ' - ', airport_code, ' ', terminal_name) FROM terminal ORDER BY airport_code, terminal_id", null),
                new CrudTablePanel.FieldDef("gate_number", "Gate Number", CrudTablePanel.FieldType.TEXT, false, false, false, null, null, null),
                new CrudTablePanel.FieldDef("gate_status", "Gate Status", CrudTablePanel.FieldType.ENUM, false, false, false,
                        new String[]{"Available", "Occupied", "Maintenance"}, null, null)
        ), null));

        // 4. Airline
        tabs.addTab("Airlines", new CrudTablePanel("airline", Arrays.asList(
                new CrudTablePanel.FieldDef("airline_code", "Airline Code (2 chars)", CrudTablePanel.FieldType.TEXT, true, false, false, null, null, null),
                new CrudTablePanel.FieldDef("airline_name", "Airline Name", CrudTablePanel.FieldType.TEXT, false, false, false, null, null, null),
                new CrudTablePanel.FieldDef("country_origin", "Country of Origin", CrudTablePanel.FieldType.TEXT, false, false, false, null, null, null)
        ), null));

        // 5. Aircraft
        tabs.addTab("Aircraft", new CrudTablePanel("aircraft", Arrays.asList(
                new CrudTablePanel.FieldDef("tail_number", "Tail Number", CrudTablePanel.FieldType.TEXT, true, false, false, null, null, null),
                new CrudTablePanel.FieldDef("airline_code", "Airline (FK)", CrudTablePanel.FieldType.FK_STRING, false, false, false, null,
                        "SELECT airline_code, CONCAT(airline_code, ' - ', airline_name) FROM airline ORDER BY airline_code", null),
                new CrudTablePanel.FieldDef("model", "Aircraft Model", CrudTablePanel.FieldType.TEXT, false, false, false, null, null, null),
                new CrudTablePanel.FieldDef("total_capacity", "Total Capacity", CrudTablePanel.FieldType.INT, false, false, false, null, null, null),
                new CrudTablePanel.FieldDef("manufacture_year", "Manufacture Year", CrudTablePanel.FieldType.INT, false, false, false, null, null, "2024")
        ), (Map<String, String> vals) -> {
            String capStr = vals.get("total_capacity");
            if (capStr != null) {
                try {
                    if (Integer.parseInt(capStr) <= 0) {
                        return "Total Capacity must be greater than 0.";
                    }
                } catch (NumberFormatException e) {
                    return "Total Capacity must be a valid integer.";
                }
            }
            String yearStr = vals.get("manufacture_year");
            if (yearStr != null) {
                try {
                    int year = Integer.parseInt(yearStr);
                    if (year < 1970 || year > 2026) {
                        return "Manufacture Year must be between 1970 and 2026.";
                    }
                } catch (NumberFormatException e) {
                    return "Manufacture Year must be a valid integer.";
                }
            }
            return null;
        }));

        // 6. Flight
        tabs.addTab("Flights", new CrudTablePanel("flight", Arrays.asList(
                new CrudTablePanel.FieldDef("flight_number", "Flight Number", CrudTablePanel.FieldType.TEXT, true, false, false, null, null, null),
                new CrudTablePanel.FieldDef("airline_code", "Airline (FK)", CrudTablePanel.FieldType.FK_STRING, false, false, false, null,
                        "SELECT airline_code, CONCAT(airline_code, ' - ', airline_name) FROM airline ORDER BY airline_code", null),
                new CrudTablePanel.FieldDef("departure_airport", "Departure Airport (FK)", CrudTablePanel.FieldType.FK_STRING, false, false, false, null,
                        "SELECT airport_code, CONCAT(airport_code, ' - ', city) FROM airport ORDER BY airport_code", null),
                new CrudTablePanel.FieldDef("arrival_airport", "Arrival Airport (FK)", CrudTablePanel.FieldType.FK_STRING, false, false, false, null,
                        "SELECT airport_code, CONCAT(airport_code, ' - ', city) FROM airport ORDER BY airport_code", null),
                new CrudTablePanel.FieldDef("assigned_gate_id", "Assigned Gate (FK)", CrudTablePanel.FieldType.FK_INT, false, false, true, null,
                        "SELECT g.gate_id, CONCAT('Gate ', g.gate_number, ' (', t.airport_code, ' - ', t.terminal_name, ')') FROM gate g JOIN terminal t ON g.terminal_id = t.terminal_id ORDER BY t.airport_code, g.gate_number", null),
                new CrudTablePanel.FieldDef("aircraft_tail_number", "Aircraft (FK)", CrudTablePanel.FieldType.FK_STRING, false, false, false, null,
                        "SELECT tail_number, CONCAT(tail_number, ' (', airline_code, ' - ', model, ')') FROM aircraft ORDER BY tail_number", null),
                new CrudTablePanel.FieldDef("scheduled_departure", "Departure (YYYY-MM-DD HH:MM:SS)", CrudTablePanel.FieldType.DATETIME, false, false, false, null, null, "2026-12-12 10:00:00"),
                new CrudTablePanel.FieldDef("scheduled_arrival", "Arrival (YYYY-MM-DD HH:MM:SS)", CrudTablePanel.FieldType.DATETIME, false, false, false, null, null, "2026-12-12 12:30:00"),
                new CrudTablePanel.FieldDef("flight_status", "Flight Status", CrudTablePanel.FieldType.ENUM, false, false, false,
                        new String[]{"Scheduled", "Boarding", "Departed", "Landed", "Delayed", "Cancelled"}, null, null)
        ), (Map<String, String> vals) -> {
            String dep = vals.get("departure_airport");
            String arr = vals.get("arrival_airport");
            if (dep != null && dep.equals(arr)) {
                return "Departure Airport and Arrival Airport must be different.";
            }
            String depTime = vals.get("scheduled_departure");
            String arrTime = vals.get("scheduled_arrival");
            if (depTime != null && arrTime != null) {
                try {
                    Timestamp depTs = Timestamp.valueOf(depTime);
                    Timestamp arrTs = Timestamp.valueOf(arrTime);
                    if (!arrTs.after(depTs)) {
                        return "Scheduled Arrival must be later than Scheduled Departure.";
                    }
                } catch (IllegalArgumentException e) {
                    return "Invalid date/time format. Use YYYY-MM-DD HH:MM:SS (e.g. 2026-12-12 10:00:00).";
                }
            }
            return null;
        }));

        // 7. Passenger
        tabs.addTab("Passengers", new CrudTablePanel("passenger", Arrays.asList(
                new CrudTablePanel.FieldDef("passenger_id", "Passenger ID", CrudTablePanel.FieldType.INT, true, true, false, null, null, null),
                new CrudTablePanel.FieldDef("first_name", "First Name", CrudTablePanel.FieldType.TEXT, false, false, false, null, null, null),
                new CrudTablePanel.FieldDef("last_name", "Last Name", CrudTablePanel.FieldType.TEXT, false, false, false, null, null, null),
                new CrudTablePanel.FieldDef("passport_number", "Passport Number", CrudTablePanel.FieldType.TEXT, false, false, false, null, null, null),
                new CrudTablePanel.FieldDef("email", "Email", CrudTablePanel.FieldType.TEXT, false, false, false, null, null, null),
                new CrudTablePanel.FieldDef("phone_number", "Phone Number", CrudTablePanel.FieldType.TEXT, false, false, false, null, null, "+9665")
        ), null));

        // 8. Booking
        tabs.addTab("Bookings", new CrudTablePanel("booking", Arrays.asList(
                new CrudTablePanel.FieldDef("booking_reference", "Booking Ref (6 chars)", CrudTablePanel.FieldType.TEXT, true, false, false, null, null, null),
                new CrudTablePanel.FieldDef("booking_date", "Booking Date (YYYY-MM-DD HH:MM:SS)", CrudTablePanel.FieldType.DATETIME, false, false, false, null, null, "2026-12-09 12:00:00"),
                new CrudTablePanel.FieldDef("total_amount", "Total Amount", CrudTablePanel.FieldType.DECIMAL, false, false, false, null, null, "500.00"),
                new CrudTablePanel.FieldDef("booking_status", "Booking Status", CrudTablePanel.FieldType.ENUM, false, false, false,
                        new String[]{"Confirmed", "Pending", "Cancelled"}, null, null)
        ), (Map<String, String> vals) -> validateNonNegativeAmount(vals.get("total_amount"), "Total Amount")));

        // 9. PaymentReceipt (1:1 with Booking)
        tabs.addTab("Payment Receipts (1:1)", new CrudTablePanel("paymentreceipt", Arrays.asList(
                new CrudTablePanel.FieldDef("receipt_id", "Receipt ID", CrudTablePanel.FieldType.INT, true, true, false, null, null, null),
                new CrudTablePanel.FieldDef("booking_reference", "Booking Ref (1:1 FK)", CrudTablePanel.FieldType.FK_STRING, false, false, false, null,
                        "SELECT booking_reference, CONCAT(booking_reference, ' (', booking_status, ' - ', total_amount, ')') FROM booking ORDER BY booking_reference", null),
                new CrudTablePanel.FieldDef("transaction_code", "Transaction Code", CrudTablePanel.FieldType.TEXT, false, false, false, null, null, "TXN-2026-"),
                new CrudTablePanel.FieldDef("payment_method", "Payment Method", CrudTablePanel.FieldType.ENUM, false, false, false,
                        new String[]{"Credit Card", "Debit Card", "Mada", "Apple Pay"}, null, null),
                new CrudTablePanel.FieldDef("payment_date", "Payment Date (YYYY-MM-DD HH:MM:SS)", CrudTablePanel.FieldType.DATETIME, false, false, false, null, null, "2026-12-09 12:05:00"),
                new CrudTablePanel.FieldDef("amount_paid", "Amount Paid", CrudTablePanel.FieldType.DECIMAL, false, false, false, null, null, "480.00")
        ), (Map<String, String> vals) -> validateNonNegativeAmount(vals.get("amount_paid"), "Amount Paid")));

        // 10. Ticket (M:N between Passenger & Flight)
        tabs.addTab("Tickets (M:N)", new CrudTablePanel("ticket", Arrays.asList(
                new CrudTablePanel.FieldDef("ticket_id", "Ticket ID", CrudTablePanel.FieldType.INT, true, true, false, null, null, null),
                new CrudTablePanel.FieldDef("booking_reference", "Booking Ref (FK)", CrudTablePanel.FieldType.FK_STRING, false, false, false, null,
                        "SELECT booking_reference, CONCAT(booking_reference, ' (', booking_status, ')') FROM booking ORDER BY booking_reference", null),
                new CrudTablePanel.FieldDef("passenger_id", "Passenger (FK)", CrudTablePanel.FieldType.FK_INT, false, false, false, null,
                        "SELECT passenger_id, CONCAT('#', passenger_id, ' - ', first_name, ' ', last_name, ' (', passport_number, ')') FROM passenger ORDER BY passenger_id", null),
                new CrudTablePanel.FieldDef("flight_number", "Flight (FK)", CrudTablePanel.FieldType.FK_STRING, false, false, false, null,
                        "SELECT flight_number, CONCAT(flight_number, ' (', departure_airport, ' -> ', arrival_airport, ')') FROM flight ORDER BY flight_number", null),
                new CrudTablePanel.FieldDef("seat_number", "Seat Number", CrudTablePanel.FieldType.TEXT, false, false, false, null, null, "14A"),
                new CrudTablePanel.FieldDef("cabin_class", "Cabin Class", CrudTablePanel.FieldType.ENUM, false, false, false,
                        new String[]{"Economy", "Business", "First"}, null, null),
                new CrudTablePanel.FieldDef("fare_price", "Fare Price", CrudTablePanel.FieldType.DECIMAL, false, false, false, null, null, "550.00")
        ), (Map<String, String> vals) -> validateNonNegativeAmount(vals.get("fare_price"), "Fare Price")));

        // 11. BoardingPass (1:1 with Ticket)
        tabs.addTab("Boarding Passes (1:1)", new CrudTablePanel("boardingpass", Arrays.asList(
                new CrudTablePanel.FieldDef("boarding_pass_id", "Boarding Pass ID", CrudTablePanel.FieldType.INT, true, true, false, null, null, null),
                new CrudTablePanel.FieldDef("ticket_id", "Ticket (1:1 FK)", CrudTablePanel.FieldType.FK_INT, false, false, false, null,
                        "SELECT t.ticket_id, CONCAT('Ticket #', t.ticket_id, ' - ', p.first_name, ' ', p.last_name, ' [', t.flight_number, ' Seat ', t.seat_number, ']') FROM ticket t JOIN passenger p ON t.passenger_id = p.passenger_id ORDER BY t.ticket_id", null),
                new CrudTablePanel.FieldDef("boarding_gate_id", "Boarding Gate (FK)", CrudTablePanel.FieldType.FK_INT, false, false, false, null,
                        "SELECT g.gate_id, CONCAT('Gate ', g.gate_number, ' (', t.airport_code, ' - ', t.terminal_name, ')') FROM gate g JOIN terminal t ON g.terminal_id = t.terminal_id ORDER BY t.airport_code, g.gate_number", null),
                new CrudTablePanel.FieldDef("boarding_time", "Boarding Time (YYYY-MM-DD HH:MM:SS)", CrudTablePanel.FieldType.DATETIME, false, false, false, null, null, "2026-12-10 17:30:00"),
                new CrudTablePanel.FieldDef("sequence_number", "Sequence Number", CrudTablePanel.FieldType.INT, false, false, false, null, null, "105"),
                new CrudTablePanel.FieldDef("barcode_data", "Barcode Data", CrudTablePanel.FieldType.TEXT, false, false, false, null, null, "BP-F3108-8F-005")
        ), (Map<String, String> vals) -> {
            String seqStr = vals.get("sequence_number");
            if (seqStr != null) {
                try {
                    if (Integer.parseInt(seqStr) <= 0) {
                        return "Sequence Number must be greater than 0.";
                    }
                } catch (NumberFormatException e) {
                    return "Sequence Number must be a valid integer.";
                }
            }
            return null;
        }));

        // Auto-refresh active tab's data and FK ComboBoxes whenever tabs are switched
        tabs.addChangeListener(e -> {
            Component selected = tabs.getSelectedComponent();
            if (selected instanceof CrudTablePanel) {
                ((CrudTablePanel) selected).refreshAll();
            } else if (selected instanceof DashboardPanel) {
                ((DashboardPanel) selected).refreshAll();
            }
        });

        add(tabs, BorderLayout.CENTER);
        dashboard.refreshAll();
    }

    private static String validateNonNegativeAmount(String val, String fieldLabel) {
        if (val == null) return null;
        try {
            if (new BigDecimal(val).compareTo(BigDecimal.ZERO) < 0) {
                return fieldLabel + " cannot be negative.";
            }
        } catch (NumberFormatException e) {
            return fieldLabel + " must be a valid decimal number.";
        }
        return null;
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            while (true) {
                try {
                    DBConnection.testConnection();
                    break;
                } catch (java.sql.SQLException ex) {
                    Object[] options = {"Retry Connection", "Exit"};
                    int choice = JOptionPane.showOptionDialog(
                            null,
                            DBConnection.formatError(ex),
                            "Database Connection Error",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.ERROR_MESSAGE,
                            null,
                            options,
                            options[0]
                    );
                    if (choice != JOptionPane.YES_OPTION) {
                        System.exit(1);
                    }
                }
            }
            MainApp app = new MainApp();
            app.setVisible(true);
        });
    }
}
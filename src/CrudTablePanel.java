import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
import java.util.List;

public class CrudTablePanel extends JPanel {

    @FunctionalInterface
    public interface RowValidator {
        String validate(Map<String, String> values);
    }

    public enum FieldType {
        TEXT, INT, DECIMAL, DATETIME, ENUM, FK_STRING, FK_INT
    }

    public static class FieldDef {
        public final String column;
        public final String label;
        public final FieldType type;
        public final boolean isPk;
        public final boolean autoIncrement;
        public final boolean nullable;
        public final String[] enumOptions;
        public final String fkQuery;
        public final String defaultValue;

        public FieldDef(String column, String label, FieldType type,
                        boolean isPk, boolean autoIncrement, boolean nullable,
                        String[] enumOptions, String fkQuery, String defaultValue) {
            this.column = column;
            this.label = label;
            this.type = type;
            this.isPk = isPk;
            this.autoIncrement = autoIncrement;
            this.nullable = nullable;
            this.enumOptions = enumOptions;
            this.fkQuery = fkQuery;
            this.defaultValue = defaultValue;
        }
    }

    private final String tableName;
    private final List<FieldDef> fields;
    private final RowValidator validator;
    private final int pkIndex;

    private final List<JComponent> inputComponents = new ArrayList<>();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField searchField;


    public CrudTablePanel(String tableName, List<FieldDef> fields, RowValidator validator) {
        this.tableName = tableName;
        this.fields = fields;
        this.validator = validator;

        int foundPk = 0;
        for (int i = 0; i < fields.size(); i++) {
            if (fields.get(i).isPk) {
                foundPk = i;
                break;
            }
        }
        this.pkIndex = foundPk;

        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // --- TOP: Search Bar ---
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        searchPanel.add(new JLabel("Search " + tableName + ":"));
        searchField = new JTextField(28);
        JButton btnSearch = new JButton("Search");
        JButton btnReset = new JButton("Show All / Refresh");
        searchPanel.add(searchField);
        searchPanel.add(btnSearch);
        searchPanel.add(btnReset);
        add(searchPanel, BorderLayout.NORTH);

        // --- LEFT: Form Panel ---
        JPanel formContainer = new JPanel(new BorderLayout());
        formContainer.setBorder(new TitledBorder("Record Details (" + tableName + ")"));
        formContainer.setPreferredSize(new Dimension(380, 0));

        JPanel formGrid = new JPanel(new GridBagLayout());
        formGrid.setBorder(new EmptyBorder(8, 8, 8, 8));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        for (int i = 0; i < fields.size(); i++) {
            FieldDef f = fields.get(i);
            gbc.gridx = 0;
            gbc.gridy = i;
            gbc.weightx = 0.0;
            JLabel lbl = new JLabel(f.label + (f.nullable ? " (Optional):" : ":"));
            formGrid.add(lbl, gbc);

            gbc.gridx = 1;
            gbc.weightx = 1.0;
            JComponent comp = createInputComponent(f);
            inputComponents.add(comp);
            formGrid.add(comp, gbc);
        }

        gbc.gridx = 0;
        gbc.gridy = fields.size();
        gbc.weighty = 1.0;
        formGrid.add(new JPanel(), gbc);

        JScrollPane formScroll = new JScrollPane(formGrid);
        formScroll.setBorder(null);
        formContainer.add(formScroll, BorderLayout.CENTER);

        // Action Buttons
        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        btnPanel.setBorder(new EmptyBorder(8, 8, 8, 8));
        JButton btnInsert = new JButton("Insert");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear Form");
        btnPanel.add(btnInsert);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);
        formContainer.add(btnPanel, BorderLayout.SOUTH);

        add(formContainer, BorderLayout.WEST);

        // --- CENTER: Results JTable ---
        String[] headers = fields.stream().map(f -> f.label).toArray(String[]::new);
        tableModel = new DefaultTableModel(headers, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(24);
        table.getTableHeader().setReorderingAllowed(false);

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(new TitledBorder("Database Records (Click a row to Edit or Delete)"));
        add(tableScroll, BorderLayout.CENTER);

        // --- Event Listeners ---
        btnSearch.addActionListener(e -> loadTableData(searchField.getText().trim()));
        searchField.addActionListener(e -> loadTableData(searchField.getText().trim()));
        btnReset.addActionListener(e -> {
            searchField.setText("");
            refreshAll();
        });
        btnInsert.addActionListener(e -> handleInsert());
        btnUpdate.addActionListener(e -> handleUpdate());
        btnDelete.addActionListener(e -> handleDelete());
        btnClear.addActionListener(e -> clearForm());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int modelRow = table.convertRowIndexToModel(table.getSelectedRow());
                populateFormFromRow(modelRow);
            }
        });
    }

    private JComponent createInputComponent(FieldDef f) {
        if (f.type == FieldType.ENUM) {
            return new JComboBox<>(f.enumOptions);
        } else if (f.type == FieldType.FK_STRING || f.type == FieldType.FK_INT) {
            return new JComboBox<ComboItem>();
        } else {
            JTextField tf = new JTextField(16);
            if (f.autoIncrement) {
                tf.setEditable(false);
                tf.setBackground(new Color(235, 235, 235));
                tf.setText("(Auto)");
            } else if (f.defaultValue != null) {
                tf.setText(f.defaultValue);
            }
            return tf;
        }
    }

    public void refreshAll() {
        loadForeignKeyCombos();
        loadTableData(searchField.getText().trim());
    }

    @SuppressWarnings("unchecked")
    private void loadForeignKeyCombos() {
        try (Connection conn = DBConnection.getConnection()) {
            for (int i = 0; i < fields.size(); i++) {
                FieldDef f = fields.get(i);
                if (f.type == FieldType.FK_STRING || f.type == FieldType.FK_INT) {
                    JComboBox<ComboItem> cb = (JComboBox<ComboItem>) inputComponents.get(i);
                    String previouslySelected = null;
                    if (cb.getSelectedItem() instanceof ComboItem) {
                        previouslySelected = ((ComboItem) cb.getSelectedItem()).getValue();
                    }

                    cb.removeAllItems();
                    if (f.nullable) {
                        cb.addItem(new ComboItem(null, "-- None (Unassigned) --"));
                    }

                    try (Statement stmt = conn.createStatement();
                         ResultSet rs = stmt.executeQuery(f.fkQuery)) {
                        while (rs.next()) {
                            cb.addItem(new ComboItem(rs.getString(1), rs.getString(2)));
                        }
                    }

                    if (previouslySelected != null) {
                        selectComboByValue(cb, previouslySelected);
                    }
                }
            }
        } catch (SQLException ex) {
            showError("Failed to load dropdown options: " + ex.getMessage());
        }
    }

    private void loadTableData(String searchTerm) {
        if (table.getSelectedRow() >= 0) clearForm();
        tableModel.setRowCount(0);
        StringBuilder sql = new StringBuilder("SELECT ");
        for (int i = 0; i < fields.size(); i++) {
            if (i > 0) sql.append(", ");
            sql.append("`").append(fields.get(i).column).append("`");
        }
        sql.append(" FROM `").append(tableName).append("`");

        boolean hasSearch = searchTerm != null && !searchTerm.isEmpty();
        if (hasSearch) {
            sql.append(" WHERE ");
            for (int i = 0; i < fields.size(); i++) {
                if (i > 0) sql.append(" OR ");
                sql.append("CAST(`").append(fields.get(i).column).append("` AS CHAR) LIKE ?");
            }
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            if (hasSearch) {
                String pattern = "%" + searchTerm + "%";
                for (int i = 0; i < fields.size(); i++) {
                    stmt.setString(i + 1, pattern);
                }
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Object[] row = new Object[fields.size()];
                    for (int i = 0; i < fields.size(); i++) {
                        row[i] = rs.getString(i + 1);
                    }
                    tableModel.addRow(row);
                }
            }
        } catch (SQLException ex) {
            showError("Failed to load records: " + ex.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void populateFormFromRow(int modelRow) {
        for (int i = 0; i < fields.size(); i++) {
            FieldDef f = fields.get(i);
            Object valObj = tableModel.getValueAt(modelRow, i);
            String val = valObj == null ? null : valObj.toString();

            JComponent comp = inputComponents.get(i);
            if (f.type == FieldType.ENUM) {
                ((JComboBox<String>) comp).setSelectedItem(val);
            } else if (f.type == FieldType.FK_STRING || f.type == FieldType.FK_INT) {
                selectComboByValue((JComboBox<ComboItem>) comp, val);
            } else {
                ((JTextField) comp).setText(val == null ? "" : val);
            }
        }
    }

    private void selectComboByValue(JComboBox<ComboItem> cb, String targetValue) {
        for (int j = 0; j < cb.getItemCount(); j++) {
            ComboItem item = cb.getItemAt(j);
            if (Objects.equals(item.getValue(), targetValue)) {
                cb.setSelectedIndex(j);
                return;
            }
        }
    }

    @SuppressWarnings("unchecked")
    private String getFieldValue(int index) {
        FieldDef f = fields.get(index);
        JComponent comp = inputComponents.get(index);
        if (f.type == FieldType.ENUM) {
            Object sel = ((JComboBox<String>) comp).getSelectedItem();
            return sel == null ? null : sel.toString();
        } else if (f.type == FieldType.FK_STRING || f.type == FieldType.FK_INT) {
            ComboItem sel = (ComboItem) ((JComboBox<ComboItem>) comp).getSelectedItem();
            return sel == null ? null : sel.getValue();
        } else {
            String txt = ((JTextField) comp).getText().trim();
            return txt.isEmpty() ? null : txt;
        }
    }

    private Map<String, String> collectFormValues() {
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < fields.size(); i++) {
            map.put(fields.get(i).column, getFieldValue(i));
        }
        return map;
    }

    private void bindParameter(PreparedStatement stmt, int paramIdx, FieldDef f, String val) throws SQLException {
        if (val == null || val.isEmpty()) {
            if (!f.nullable) {
                throw new IllegalArgumentException("Field '" + f.label + "' is required.");
            }
            if (f.type == FieldType.INT || f.type == FieldType.FK_INT) {
                stmt.setNull(paramIdx, Types.INTEGER);
            } else if (f.type == FieldType.DECIMAL) {
                stmt.setNull(paramIdx, Types.DECIMAL);
            } else {
                stmt.setNull(paramIdx, Types.VARCHAR);
            }
            return;
        }

        switch (f.type) {
            case INT:
            case FK_INT:
                stmt.setInt(paramIdx, Integer.parseInt(val));
                break;
            case DECIMAL:
                stmt.setBigDecimal(paramIdx, new BigDecimal(val));
                break;
            default:
                stmt.setString(paramIdx, val);
                break;
        }
    }

    private void handleInsert() {
        if (validator != null) {
            String err = validator.validate(collectFormValues());
            if (err != null) {
                showError(err);
                return;
            }
        }

        List<Integer> insertIndexes = new ArrayList<>();
        for (int i = 0; i < fields.size(); i++) {
            if (!fields.get(i).autoIncrement) {
                insertIndexes.add(i);
            }
        }

        StringBuilder sql = new StringBuilder("INSERT INTO `").append(tableName).append("` (");
        StringBuilder placeholders = new StringBuilder();
        for (int i = 0; i < insertIndexes.size(); i++) {
            if (i > 0) {
                sql.append(", ");
                placeholders.append(", ");
            }
            sql.append("`").append(fields.get(insertIndexes.get(i)).column).append("`");
            placeholders.append("?");
        }
        sql.append(") VALUES (").append(placeholders).append(")");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < insertIndexes.size(); i++) {
                int idx = insertIndexes.get(i);
                bindParameter(stmt, i + 1, fields.get(idx), getFieldValue(idx));
            }

            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Record inserted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refreshAll();
        } catch (IllegalArgumentException ex) {
            showError("Input Error: " + ex.getMessage());
        } catch (SQLException ex) {
            showError("Database Constraint / SQL Error:\n" + ex.getMessage());
        }
    }

    private String selectedPrimaryKey() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        return tableModel.getValueAt(table.convertRowIndexToModel(row), pkIndex).toString();
    }

    private void handleUpdate() {
        String selectedOriginalPk = selectedPrimaryKey();
        if (selectedOriginalPk == null) {
            showError("Select a row from the table first to update it.");
            return;
        }
        if (validator != null) {
            String err = validator.validate(collectFormValues());
            if (err != null) {
                showError(err);
                return;
            }
        }

        List<Integer> updateIndexes = new ArrayList<>();
        for (int i = 0; i < fields.size(); i++) {
            if (!fields.get(i).autoIncrement) {
                updateIndexes.add(i);
            }
        }

        FieldDef pkField = fields.get(pkIndex);
        StringBuilder sql = new StringBuilder("UPDATE `").append(tableName).append("` SET ");
        for (int i = 0; i < updateIndexes.size(); i++) {
            if (i > 0) sql.append(", ");
            sql.append("`").append(fields.get(updateIndexes.get(i)).column).append("` = ?");
        }
        sql.append(" WHERE `").append(pkField.column).append("` = ?");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < updateIndexes.size(); i++) {
                int idx = updateIndexes.get(i);
                bindParameter(stmt, i + 1, fields.get(idx), getFieldValue(idx));
            }
            bindParameter(stmt, updateIndexes.size() + 1, pkField, selectedOriginalPk);

            int affected = stmt.executeUpdate();
            if (affected > 0) {
                JOptionPane.showMessageDialog(this, "Record updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                refreshAll();
            } else {
                showError("No record was updated.");
            }
        } catch (IllegalArgumentException ex) {
            showError("Input Error: " + ex.getMessage());
        } catch (SQLException ex) {
            showError("Database Constraint / SQL Error:\n" + ex.getMessage());
        }
    }

    private void handleDelete() {
        String selectedOriginalPk = selectedPrimaryKey();
        if (selectedOriginalPk == null) {
            showError("Select a row from the table first to delete it.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete selected record from '" + tableName + "' (ID: " + selectedOriginalPk + ")?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) return;

        FieldDef pkField = fields.get(pkIndex);
        String sql = "DELETE FROM `" + tableName + "` WHERE `" + pkField.column + "` = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            bindParameter(stmt, 1, pkField, selectedOriginalPk);
            int affected = stmt.executeUpdate();
            if (affected > 0) {
                JOptionPane.showMessageDialog(this, "Record deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                refreshAll();
            }
        } catch (SQLException ex) {
            showError("Cannot delete record (Foreign Key constraint or SQL error):\n" + ex.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public void clearForm() {
        table.clearSelection();
        for (int i = 0; i < fields.size(); i++) {
            FieldDef f = fields.get(i);
            JComponent comp = inputComponents.get(i);
            if (f.type == FieldType.ENUM || f.type == FieldType.FK_STRING || f.type == FieldType.FK_INT) {
                JComboBox<?> cb = (JComboBox<?>) comp;
                if (cb.getItemCount() > 0) cb.setSelectedIndex(0);
            } else {
                JTextField tf = (JTextField) comp;
                if (f.autoIncrement) {
                    tf.setText("(Auto)");
                } else {
                    tf.setText(f.defaultValue != null ? f.defaultValue : "");
                }
            }
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}

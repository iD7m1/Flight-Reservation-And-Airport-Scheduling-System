import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ResetDatabase {

    private static final String[] TABLES_IN_ORDER = {
            "boardingpass",
            "ticket",
            "paymentreceipt",
            "booking",
            "passenger",
            "flight",
            "aircraft",
            "airline",
            "gate",
            "terminal",
            "airport"
    };

    private static final String[] DISPLAY_ORDER = {
            "airport", "terminal", "gate", "airline", "aircraft",
            "flight", "passenger", "booking", "paymentreceipt", "ticket", "boardingpass"
    };

    public static void main(String[] args) {
        Path seedPath = Paths.get("seed_data.sql");
        if (!Files.exists(seedPath)) {
            System.err.println("[ERROR] seed_data.sql not found in: " + seedPath.toAbsolutePath());
            System.exit(1);
        }

        List<String> statements;
        try {
            String sqlContent = Files.readString(seedPath, StandardCharsets.UTF_8);
            statements = parseSqlStatements(sqlContent);
        } catch (IOException e) {
            System.err.println("[ERROR] Failed to read seed_data.sql: " + e.getMessage());
            System.exit(1);
            return;
        }

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            System.out.println("[1/3] Clearing all 11 tables and resetting AUTO_INCREMENT counters...");
            stmt.execute("SET FOREIGN_KEY_CHECKS = 0");
            try {
                for (String table : TABLES_IN_ORDER) {
                    stmt.execute("TRUNCATE TABLE `" + table + "`");
                }
            } finally {
                stmt.execute("SET FOREIGN_KEY_CHECKS = 1");
            }

            System.out.println("[2/3] Re-inserting sample data from seed_data.sql...");
            int executed = 0;
            for (String sql : statements) {
                stmt.execute(sql);
                executed++;
            }

            System.out.println("[3/3] Reset complete! Executed " + executed + " SQL statements.");
            System.out.println("\nCurrent row counts in mydb:");
            for (String table : DISPLAY_ORDER) {
                try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM `" + table + "`")) {
                    rs.next();
                    System.out.printf("  - %-16s : %d rows%n", table, rs.getInt(1));
                }
            }
            System.out.println("\nDatabase is clean and ready for demo!");

        } catch (SQLException ex) {
            System.err.println("\n[ERROR] Database reset failed:");
            System.err.println(DBConnection.formatError(ex));
            System.exit(1);
        }
    }

    private static List<String> parseSqlStatements(String content) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inSingleQuote = false;
        boolean inLineComment = false;

        for (int i = 0; i < content.length(); i++) {
            char c = content.charAt(i);
            char next = (i + 1 < content.length()) ? content.charAt(i + 1) : '\0';

            if (inLineComment) {
                if (c == '\n') {
                    inLineComment = false;
                    current.append(c);
                }
                continue;
            }

            if (!inSingleQuote && c == '-' && next == '-') {
                inLineComment = true;
                i++;
                continue;
            }

            if (c == '\'') {
                if (inSingleQuote && next == '\'') {
                    current.append("''");
                    i++;
                    continue;
                }
                inSingleQuote = !inSingleQuote;
                current.append(c);
                continue;
            }

            if (!inSingleQuote && c == ';') {
                String trimmed = current.toString().trim();
                if (!trimmed.isEmpty()) {
                    result.add(trimmed);
                }
                current.setLength(0);
            } else {
                current.append(c);
            }
        }

        String tail = current.toString().trim();
        if (!tail.isEmpty()) {
            result.add(tail);
        }
        return result;
    }
}

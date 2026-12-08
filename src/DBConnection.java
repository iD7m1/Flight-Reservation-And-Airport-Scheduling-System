import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String HOST = "127.0.0.1";
    private static final String PORT = "3306";
    private static final String DATABASE = "mydb";
    private static final String URL =
            "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE
                    + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&connectTimeout=3000";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL JDBC Driver not found. Check your lib/ folder.", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void testConnection() throws SQLException {
        try (Connection ignored = getConnection()) {
            // Connection verified
        }
    }

    public static String formatError(SQLException ex) {
        if (ex == null) return "Unknown database error.";

        int code = ex.getErrorCode();
        String state = ex.getSQLState() != null ? ex.getSQLState() : "";
        String msg = ex.getMessage() != null ? ex.getMessage() : "";
        String cls = ex.getClass().getSimpleName();

        boolean isConnectionError =
                state.startsWith("08")
                        || cls.contains("Communications")
                        || msg.contains("Communications link failure")
                        || msg.contains("Connection refused")
                        || msg.contains("connect timed out");

        if (isConnectionError) {
            return "Cannot connect to MySQL server at " + HOST + ":" + PORT + ".\n"
                    + "Please make sure XAMPP Control Panel is open and MySQL is running on port " + PORT + ".";
        }

        switch (code) {
            case 1049:
                return "Database '" + DATABASE + "' was not found on MySQL (" + HOST + ":" + PORT + ").\n"
                        + "Open flight_schema.mwb in MySQL Workbench and run Forward Engineer (Target MySQL Version: 5.7).";
            case 1044:
            case 1045:
                return "Access denied for MySQL user '" + USER + "'.\n"
                        + "Please check the username and password in src/DBConnection.java.";
            case 1146:
                return "A required table is missing in database '" + DATABASE + "'.\n"
                        + "Re-run Forward Engineer on flight_schema.mwb and verify the database schema.\n\n"
                        + "Details: " + msg;
            case 1062:
                return "Duplicate value violates a UNIQUE or 1:1 constraint:\n" + msg;
            case 1451:
                return "Cannot delete or modify this record because other records still reference it (Foreign Key RESTRICT):\n" + msg;
            case 1452:
                return "Referenced parent record does not exist (Foreign Key constraint):\n" + msg;
            default:
                return "Database Error" + (code != 0 ? " (Code " + code + ")" : "") + ":\n" + msg;
        }
    }
}

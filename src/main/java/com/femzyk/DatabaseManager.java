package com.femzyk;

import java.io.File;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DatabaseManager — SQLite persistence layer.
 *
 * The database file (employees.db) is stored in the user's home directory
 * under a hidden folder: ~/.femzyk/employees.db
 * This means the data survives app restarts, OS reboots, and JAR updates.
 *
 * Operations: CREATE TABLE, INSERT, SELECT, UPDATE, DELETE
 *
 * Author: Olufemi Keripe (femzyk)
 * CS 1102 Unit 8
 */
public class DatabaseManager {

    // Store DB in user home so it persists across runs
    private static final String DB_DIR  = System.getProperty("user.home") + File.separator + ".femzyk";
    private static final String DB_PATH = DB_DIR + File.separator + "employees.db";
    private static final String DB_URL  = "jdbc:sqlite:" + DB_PATH;

    // Singleton connection
    private static DatabaseManager instance;
    private Connection connection;

    // Private constructor — use getInstance()
    private DatabaseManager() {
        try {
            // Ensure the directory exists
            File dir = new File(DB_DIR);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // Open/create the SQLite database file
            connection = DriverManager.getConnection(DB_URL);
            createTableIfNotExists();
            seedDataIfEmpty();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize SQLite database: " + e.getMessage(), e);
        }
    }

    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    // Return the database file path (shown in UI status bar)
    public static String getDbPath() {
        return DB_PATH;
    }

    // ─────────────────────────────────────────────
    // CREATE TABLE
    // ─────────────────────────────────────────────
    private void createTableIfNotExists() throws SQLException {
        String sql =
                "CREATE TABLE IF NOT EXISTS employees (" +
                "    id         INTEGER PRIMARY KEY AUTOINCREMENT," +
                "    name       TEXT    NOT NULL," +
                "    age        INTEGER NOT NULL," +
                "    department TEXT    NOT NULL," +
                "    salary     REAL    NOT NULL" +
                ")";
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
        }
    }

    // ─────────────────────────────────────────────
    // SEED DEFAULT DATA (only if table is empty)
    // ─────────────────────────────────────────────
    private void seedDataIfEmpty() throws SQLException {
        String countSql = "SELECT COUNT(*) FROM employees";
        try (Statement stmt = connection.createStatement();
             ResultSet rs   = stmt.executeQuery(countSql)) {
            if (rs.next() && rs.getInt(1) == 0) {
                List<Employee> defaults = List.of(
                    new Employee("Alice Johnson",   34, "Engineering",   85000.00),
                    new Employee("Bob Martinez",    28, "Marketing",     62000.00),
                    new Employee("Carol Williams",  45, "Engineering",   97000.00),
                    new Employee("David Lee",       31, "HR",            54000.00),
                    new Employee("Eva Brown",       26, "Finance",       71000.00),
                    new Employee("Frank Davis",     38, "Engineering",   91000.00),
                    new Employee("Grace Wilson",    52, "Management",   110000.00),
                    new Employee("Henry Thompson",  29, "Marketing",     58000.00),
                    new Employee("Irene Garcia",    41, "Finance",       83000.00),
                    new Employee("James Anderson",  33, "HR",            60000.00)
                );
                for (Employee e : defaults) {
                    insertEmployee(e);
                }
            }
        }
    }

    // ─────────────────────────────────────────────
    // READ ALL
    // ─────────────────────────────────────────────
    public List<Employee> getAllEmployees() {
        List<Employee> list = new ArrayList<>();
        String sql = "SELECT id, name, age, department, salary FROM employees ORDER BY id";
        try (Statement stmt = connection.createStatement();
             ResultSet rs   = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Employee(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getInt("age"),
                    rs.getString("department"),
                    rs.getDouble("salary")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error reading employees: " + e.getMessage());
        }
        return list;
    }

    // ─────────────────────────────────────────────
    // INSERT
    // ─────────────────────────────────────────────
    public int insertEmployee(Employee emp) {
        String sql = "INSERT INTO employees (name, age, department, salary) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, emp.getName());
            ps.setInt(2,    emp.getAge());
            ps.setString(3, emp.getDepartment());
            ps.setDouble(4, emp.getSalary());
            ps.executeUpdate();

            // Return the auto-generated ID
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error inserting employee: " + e.getMessage());
        }
        return -1;
    }

    // ─────────────────────────────────────────────
    // UPDATE
    // ─────────────────────────────────────────────
    public boolean updateEmployee(Employee emp) {
        String sql = "UPDATE employees SET name=?, age=?, department=?, salary=? WHERE id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, emp.getName());
            ps.setInt(2,    emp.getAge());
            ps.setString(3, emp.getDepartment());
            ps.setDouble(4, emp.getSalary());
            ps.setInt(5,    emp.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating employee: " + e.getMessage());
            return false;
        }
    }

    // ─────────────────────────────────────────────
    // DELETE
    // ─────────────────────────────────────────────
    public boolean deleteEmployee(int id) {
        String sql = "DELETE FROM employees WHERE id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting employee: " + e.getMessage());
            return false;
        }
    }

    // ─────────────────────────────────────────────
    // CLOSE (called on app exit)
    // ─────────────────────────────────────────────
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Error closing DB: " + e.getMessage());
        }
    }
}

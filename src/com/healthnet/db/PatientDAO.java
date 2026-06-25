package com.healthnet.db;

import com.healthnet.model.Patient;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles all reads/writes of Patient rows in the "patients" table.
 */
public class PatientDAO {

    public static void createTableIfNotExists() {
        String sql = "CREATE TABLE IF NOT EXISTS patients (" +
                "patient_id INTEGER PRIMARY KEY," +
                "name VARCHAR(100) NOT NULL," +
                "age INTEGER," +
                "condition VARCHAR(100)," +
                "admission_date VARCHAR(20)" +
                ")";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement()) {
            st.execute(sql);
        } catch (SQLException e) {
            System.out.println("\033[31m[DB ERROR] createTableIfNotExists(patients): " + e.getMessage() + "\033[0m");
        }
    }

    public static void insert(Patient p) {
        String sql = "INSERT INTO patients (patient_id, name, age, condition, admission_date) " +
                "VALUES (?, ?, ?, ?, ?) " +
                "ON CONFLICT (patient_id) DO UPDATE SET " +
                "name = EXCLUDED.name, age = EXCLUDED.age, " +
                "condition = EXCLUDED.condition, admission_date = EXCLUDED.admission_date";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, p.getPatientId());
            ps.setString(2, p.getName());
            ps.setInt(3, p.getAge());
            ps.setString(4, p.getCondition());
            ps.setString(5, p.getAdmissionDate());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("\033[31m[DB ERROR] insert(patient): " + e.getMessage() + "\033[0m");
        }
    }

    public static List<Patient> findAll() {
        List<Patient> result = new ArrayList<>();
        String sql = "SELECT patient_id, name, age, condition, admission_date FROM patients ORDER BY patient_id";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                result.add(new Patient(
                        rs.getInt("patient_id"),
                        rs.getString("name"),
                        rs.getInt("age"),
                        rs.getString("condition"),
                        rs.getString("admission_date")
                ));
            }
        } catch (SQLException e) {
            System.out.println("\033[31m[DB ERROR] findAll(patients): " + e.getMessage() + "\033[0m");
        }
        return result;
    }

    public static void deleteById(int patientId) {
        String sql = "DELETE FROM patients WHERE patient_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("\033[31m[DB ERROR] deleteById(patients): " + e.getMessage() + "\033[0m");
        }
    }
}

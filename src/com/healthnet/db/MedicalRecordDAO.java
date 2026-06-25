package com.healthnet.db;

import com.healthnet.model.MedicalRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles all reads/writes of MedicalRecord rows in the "medical_records" table.
 */
public class MedicalRecordDAO {

    public static void createTableIfNotExists() {
        String sql = "CREATE TABLE IF NOT EXISTS medical_records (" +
                "record_id INTEGER PRIMARY KEY," +
                "patient_id INTEGER NOT NULL," +
                "diagnosis VARCHAR(150)," +
                "treatment VARCHAR(150)," +
                "cost NUMERIC(10,2)," +
                "record_date VARCHAR(20)" +
                ")";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement()) {
            st.execute(sql);
        } catch (SQLException e) {
            System.out.println("\033[31m[DB ERROR] createTableIfNotExists(medical_records): " + e.getMessage() + "\033[0m");
        }
    }

    public static void insert(MedicalRecord r) {
        String sql = "INSERT INTO medical_records (record_id, patient_id, diagnosis, treatment, cost, record_date) " +
                "VALUES (?, ?, ?, ?, ?, ?) " +
                "ON CONFLICT (record_id) DO UPDATE SET " +
                "patient_id = EXCLUDED.patient_id, diagnosis = EXCLUDED.diagnosis, " +
                "treatment = EXCLUDED.treatment, cost = EXCLUDED.cost, record_date = EXCLUDED.record_date";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, r.getRecordId());
            ps.setInt(2, r.getPatientId());
            ps.setString(3, r.getDiagnosis());
            ps.setString(4, r.getTreatment());
            ps.setDouble(5, r.getCost());
            ps.setString(6, r.getDate());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("\033[31m[DB ERROR] insert(medical_record): " + e.getMessage() + "\033[0m");
        }
    }

    public static List<MedicalRecord> findAll() {
        List<MedicalRecord> result = new ArrayList<>();
        String sql = "SELECT record_id, patient_id, diagnosis, treatment, cost, record_date FROM medical_records ORDER BY record_id";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                result.add(new MedicalRecord(
                        rs.getInt("record_id"),
                        rs.getInt("patient_id"),
                        rs.getString("diagnosis"),
                        rs.getString("treatment"),
                        rs.getDouble("cost"),
                        rs.getString("record_date")
                ));
            }
        } catch (SQLException e) {
            System.out.println("\033[31m[DB ERROR] findAll(medical_records): " + e.getMessage() + "\033[0m");
        }
        return result;
    }
}

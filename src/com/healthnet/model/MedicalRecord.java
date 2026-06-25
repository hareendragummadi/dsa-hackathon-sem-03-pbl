package com.healthnet.model;

public class MedicalRecord {
    private int recordId;
    private int patientId;
    private String diagnosis;
    private String treatment;
    private double cost;
    private String date; // yyyy-mm-dd

    public MedicalRecord(int recordId, int patientId, String diagnosis, String treatment, double cost, String date) {
        this.recordId = recordId;
        this.patientId = patientId;
        this.diagnosis = diagnosis;
        this.treatment = treatment;
        this.cost = cost;
        this.date = date;
    }

    public int getRecordId() { return recordId; }
    public int getPatientId() { return patientId; }
    public String getDiagnosis() { return diagnosis; }
    public String getTreatment() { return treatment; }
    public double getCost() { return cost; }
    public String getDate() { return date; }

    public String toJson() {
        return String.format(
            "{\"recordId\":%d,\"patientId\":%d,\"diagnosis\":\"%s\",\"treatment\":\"%s\",\"cost\":%.2f,\"date\":\"%s\"}",
            recordId, patientId, escapeJson(diagnosis), escapeJson(treatment), cost, date
        );
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}

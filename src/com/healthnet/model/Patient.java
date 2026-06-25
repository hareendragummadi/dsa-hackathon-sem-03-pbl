package com.healthnet.model;

public class Patient {
    private int patientId;
    private String name;
    private int age;
    private String condition;
    private String admissionDate; // yyyy-mm-dd

    public Patient(int patientId, String name, int age, String condition, String admissionDate) {
        this.patientId = patientId;
        this.name = name;
        this.age = age;
        this.condition = condition;
        this.admissionDate = admissionDate;
    }

    public int getPatientId() { return patientId; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getCondition() { return condition; }
    public String getAdmissionDate() { return admissionDate; }

    public String toJson() {
        return String.format(
            "{\"patientId\":%d,\"name\":\"%s\",\"age\":%d,\"condition\":\"%s\",\"admissionDate\":\"%s\"}",
            patientId, escapeJson(name), age, escapeJson(condition), admissionDate
        );
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}

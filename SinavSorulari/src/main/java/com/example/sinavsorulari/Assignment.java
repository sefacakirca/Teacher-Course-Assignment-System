package com.example.sinavsorulari;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
public class Assignment {
    private String assignmentId;
    private String teacherId;
    private String courseCode;
    private String assignedDate;
    private String status;   // "Active", "Completed", "Cancelled"
    private String notes;

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public Assignment(String assignmentId, String teacherId,
                      String courseCode, String notes) {
        this.assignmentId = assignmentId;
        this.teacherId    = teacherId;
        this.courseCode   = courseCode;
        this.assignedDate = LocalDate.now().format(FMT);
        this.status       = "Active";
        this.notes        = notes;
    }

    // Getters
    public String getAssignmentId() { return assignmentId; }
    public String getTeacherId()    { return teacherId; }
    public String getCourseCode()   { return courseCode; }
    public String getAssignedDate() { return assignedDate; }
    public String getStatus()       { return status; }
    public String getNotes()        { return notes; }

    // Setters
    public void setStatus(String status) { this.status = status; }
    public void setNotes(String notes)   { this.notes  = notes; }

    @Override
    public String toString() {
        return assignmentId + " | " + teacherId
                + " -> " + courseCode + " [" + status + "]";
    }
}

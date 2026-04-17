package com.example.sinavsorulari;

public class Course {
    private String courseCode;
    private String courseName;
    private String department;
    private int    credits;
    private int    weeklyHours;
    private String semester;
    private String courseType;        // "Compulsory" or "Elective"
    private boolean isAssigned;
    private String  assignedTeacherId;

    public Course(String courseCode, String courseName, String department,
                  int credits, int weeklyHours, String semester, String courseType) {
        this.courseCode        = courseCode;
        this.courseName        = courseName;
        this.department        = department;
        this.credits           = credits;
        this.weeklyHours       = weeklyHours;
        this.semester          = semester;
        this.courseType        = courseType;
        this.isAssigned        = false;
        this.assignedTeacherId = null;
    }

    // Getters
    public String  getCourseCode()          { return courseCode; }
    public String  getCourseName()          { return courseName; }
    public String  getDepartment()          { return department; }
    public int     getCredits()             { return credits; }
    public int     getWeeklyHours()         { return weeklyHours; }
    public String  getSemester()            { return semester; }
    public String  getCourseType()          { return courseType; }
    public boolean isAssigned()             { return isAssigned; }
    public String  getAssignedTeacherId()   { return assignedTeacherId; }

    // Setters
    public void setCourseCode(String kod)   { this.courseCode   = kod; }
    public void setCourseName(String isim)   { this.courseName   = isim; }
    public void setDepartment(String dep)   { this.department   = dep; }
    public void setCredits(int kredi)         { this.credits      = kredi; }
    public void setWeeklyHours(int saat)     { this.weeklyHours  = saat; }
    public void setSemester(String donem)     { this.semester     = donem; }
    public void setCourseType(String tur)   { this.courseType   = tur; }

    public void assign(String teacherId) {
        this.isAssigned        = true;
        this.assignedTeacherId = teacherId;
    }

    public void unassign() {
        this.isAssigned        = false;
        this.assignedTeacherId = null;
    }

    @Override
    public String toString() {
        return courseCode + " - " + courseName
                + " (" + credits + " cr, " + weeklyHours + "h/wk)";
    }
}

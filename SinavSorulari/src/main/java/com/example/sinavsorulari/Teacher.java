package com.example.sinavsorulari;
import java.util.ArrayList;
public class Teacher extends User{
    private String  teacherId;
    private String  department;
    private String  title;
    private int     maxCourseLoad;
    private boolean isActive;
    private ArrayList<Course> assignedCourses;

    public Teacher(String teacherId, String username, String password,
                   String fullName, String email, String department,
                   String title, int maxCourseLoad) {
        super(username, password, fullName, email);
        this.teacherId       = teacherId;
        this.department      = department;
        this.title           = title;
        this.maxCourseLoad   = maxCourseLoad;
        this.isActive        = true;
        this.assignedCourses = new ArrayList<>();
    }

    // Getters
    public String  getTeacherId()     { return teacherId; }
    public String  getDepartment()    { return department; }
    public String  getTitle()         { return title; }
    public int     getMaxCourseLoad() { return maxCourseLoad; }
    public boolean isActive()         { return isActive; }
    public ArrayList<Course> getAssignedCourses() { return assignedCourses; }

    // Setters
    public void setTeacherId(String v)     { this.teacherId     = v; }
    public void setDepartment(String v)    { this.department    = v; }
    public void setTitle(String v)         { this.title         = v; }
    public void setMaxCourseLoad(int v)    { this.maxCourseLoad = v; }
    public void setActive(boolean v)       { this.isActive      = v; }

    // Business Logic

    /** RULE 3: Teacher cannot exceed max course load. */
    public boolean canAcceptMoreCourses() {
        return assignedCourses.size() < maxCourseLoad;
    }

    /** RULE 4: Prevents duplicate course. */
    public boolean addCourse(Course course) {
        for (Course c : assignedCourses)
            if (c.getCourseCode().equalsIgnoreCase(course.getCourseCode()))
                return false;
        if (!canAcceptMoreCourses()) return false;
        assignedCourses.add(course);
        return true;
    }

    public boolean removeCourse(String courseCode) {
        return assignedCourses.removeIf(
                c -> c.getCourseCode().equalsIgnoreCase(courseCode));
    }

    /** Mathematical operation 1: Total weekly hours. */
    public int getTotalWeeklyHours() {
        int total = 0;
        for (Course c : assignedCourses) total += c.getWeeklyHours();
        return total;
    }

    /** Mathematical operation 2: Average credit of assigned courses. */
    public double getAverageCourseCredit() {
        if (assignedCourses.isEmpty()) return 0.0;
        int sum = 0;
        for (Course c : assignedCourses) sum += c.getCredits();
        return (double) sum / assignedCourses.size();
    }

    @Override
    public String toString() {
        return title + " " + getFullName()
                + " [" + teacherId + "] - " + department;
    }
}

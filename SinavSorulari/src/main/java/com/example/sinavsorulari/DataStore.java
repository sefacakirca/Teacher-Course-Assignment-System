package com.example.sinavsorulari;
import java.util.ArrayList;
public class DataStore {
    private static DataStore instance;

    private ArrayList<Teacher>    teachers    = new ArrayList<>();
    private ArrayList<Course>     courses     = new ArrayList<>();
    private ArrayList<Assignment> assignments = new ArrayList<>();
    private ArrayList<User>       users       = new ArrayList<>();

    private User loggedInUser      = null;
    private int  assignmentCounter = 1000;

    // ── Singleton ──────────────────────────────────────────────
    private DataStore() { sampleData(); }

    public static DataStore getInstance() {
        if (instance == null) instance = new DataStore();
        return instance;
    }

    // ── Sample Data ────────────────────────────────────────────
    private void sampleData() {
        users.add(new Admin("admin", "admin123",
                "System Administrator", "admin@university.edu", "ADMIN-001"));

        Teacher t1 = new Teacher("T001","jsmith",  "pass123","John Smith",
                "jsmith@uni.edu",  "Computer Science","Prof.",     3);
        Teacher t2 = new Teacher("T002","mjohnson","pass123","Mary Johnson",
                "mjohnson@uni.edu","Mathematics",     "Assoc. Prof.",4);
        Teacher t3 = new Teacher("T003","rbrown",  "pass123","Robert Brown",
                "rbrown@uni.edu",  "Computer Science","Dr.",       3);
        Teacher t4 = new Teacher("T004","lwilson", "pass123","Linda Wilson",
                "lwilson@uni.edu", "Physics",         "Prof.",     2);
        Teacher t5 = new Teacher("T005","dlee",    "pass123","David Lee",
                "dlee@uni.edu",    "Mathematics",     "Dr.",       4);

        teachers.add(t1); teachers.add(t2); teachers.add(t3);
        teachers.add(t4); teachers.add(t5);

        courses.add(new Course("CS101","Introduction to Programming",
                "Computer Science",3,3,"2024-2025 Spring","Compulsory"));
        courses.add(new Course("CS201","Data Structures",
                "Computer Science",4,4,"2024-2025 Spring","Compulsory"));
        courses.add(new Course("CS301","Algorithms",
                "Computer Science",3,3,"2024-2025 Spring","Compulsory"));
        courses.add(new Course("CS401","Operating Systems",
                "Computer Science",4,4,"2024-2025 Spring","Compulsory"));
        courses.add(new Course("CS302","Software Engineering",
                "Computer Science",3,3,"2024-2025 Spring","Elective"));
        courses.add(new Course("MATH101","Calculus I",
                "Mathematics",3,3,"2024-2025 Spring","Compulsory"));
        courses.add(new Course("MATH201","Linear Algebra",
                "Mathematics",3,3,"2024-2025 Spring","Compulsory"));
        courses.add(new Course("MATH301","Probability & Statistics",
                "Mathematics",3,3,"2024-2025 Spring","Elective"));
        courses.add(new Course("PHY101","Physics I",
                "Physics",4,4,"2024-2025 Spring","Compulsory"));
        courses.add(new Course("PHY201","Electromagnetism",
                "Physics",3,3,"2024-2025 Spring","Compulsory"));
        courses.add(new Course("CS501","Machine Learning",
                "Computer Science",3,3,"2024-2025 Spring","Elective"));
        courses.add(new Course("CS502","Database Systems",
                "Computer Science",3,3,"2024-2025 Spring","Compulsory"));

        assignCourse(t1, getCourseByCode("CS101"), "Initial seed");
        assignCourse(t1, getCourseByCode("CS201"), "Initial seed");
        assignCourse(t2, getCourseByCode("MATH101"), "Initial seed");
        assignCourse(t3, getCourseByCode("CS301"), "Initial seed");
    }

    // ── Session ────────────────────────────────────────────────
    public User getLoggedInUser()          { return loggedInUser; }
    public void setLoggedInUser(User user) { loggedInUser = user; }

    // ── Authentication ─────────────────────────────────────────
    public User authenticate(String username, String password) {
        for (User u : users)
            if (u.getUsername().equals(username) && u.getPassword().equals(password))
                return u;
        for (Teacher t : teachers)
            if (t.getUsername().equals(username) && t.getPassword().equals(password))
                return t;
        return null;
    }

    // ── Teachers ───────────────────────────────────────────────
    public ArrayList<Teacher> getTeachers() { return teachers; }

    public Teacher getTeacherById(String id) {
        for (Teacher t : teachers)
            if (t.getTeacherId().equals(id)) return t;
        return null;
    }

    public boolean addTeacher(Teacher t) {
        for (Teacher ex : teachers)
            if (ex.getTeacherId().equalsIgnoreCase(t.getTeacherId())) return false;
        teachers.add(t);
        return true;
    }

    public boolean deleteTeacher(String teacherId) {
        Teacher t = getTeacherById(teacherId);
        if (t == null) return false;
        for (Course c : t.getAssignedCourses()) c.unassign();
        assignments.removeIf(a -> a.getTeacherId().equals(teacherId));
        teachers.remove(t);
        return true;
    }

    // ── Courses ────────────────────────────────────────────────
    public ArrayList<Course> getCourses() { return courses; }

    public Course getCourseByCode(String code) {
        for (Course c : courses)
            if (c.getCourseCode().equalsIgnoreCase(code)) return c;
        return null;
    }

    public boolean addCourse(Course c) {
        for (Course ex : courses)
            if (ex.getCourseCode().equalsIgnoreCase(c.getCourseCode())) return false;
        courses.add(c);
        return true;
    }

    public boolean deleteCourse(String courseCode) {
        Course c = getCourseByCode(courseCode);
        if (c == null) return false;
        if (c.isAssigned()) {
            Teacher t = getTeacherById(c.getAssignedTeacherId());
            if (t != null) t.removeCourse(courseCode);
        }
        assignments.removeIf(a -> a.getCourseCode().equals(courseCode));
        courses.remove(c);
        return true;
    }

    // ── Assignments ────────────────────────────────────────────
    public ArrayList<Assignment> getAssignments() { return assignments; }

    /**
     * Core assignment logic enforcing all 5 business rules.
     * Returns "SUCCESS:ID" or "ERROR: message".
     */
    public String assignCourse(Teacher teacher, Course course, String notes) {
        if (teacher == null || course == null)
            return "ERROR: Invalid teacher or course.";
        // RULE 1
        if (!teacher.isActive())
            return "ERROR: Teacher is not active.";
        // RULE 2
        if (course.isAssigned())
            return "ERROR: Course '" + course.getCourseCode()
                    + "' is already assigned to another teacher.";
        // RULE 3 + RULE 4 handled inside addCourse()
        if (!teacher.canAcceptMoreCourses())
            return "ERROR: Teacher has reached maximum course load ("
                    + teacher.getMaxCourseLoad() + ").";

        boolean added = teacher.addCourse(course);
        if (!added)
            return "ERROR: Teacher already has this course assigned.";

        course.assign(teacher.getTeacherId());
        String id = "ASGN-" + (++assignmentCounter);
        assignments.add(new Assignment(id, teacher.getTeacherId(),
                course.getCourseCode(), notes));
        return "SUCCESS:" + id;
    }

    public boolean unassignCourse(String courseCode) {
        Course c = getCourseByCode(courseCode);
        if (c == null || !c.isAssigned()) return false;
        Teacher t = getTeacherById(c.getAssignedTeacherId());
        if (t != null) t.removeCourse(courseCode);
        c.unassign();
        assignments.removeIf(a ->
                a.getCourseCode().equals(courseCode) && a.getStatus().equals("Active"));
        return true;
    }

    // ── Statistics (Mathematical Operations) ──────────────────
    public double getAverageCoursesPerTeacher() {
        if (teachers.isEmpty()) return 0;
        int total = 0;
        for (Teacher t : teachers) total += t.getAssignedCourses().size();
        return (double) total / teachers.size();
    }

    public int getTotalAssignedCourses() {
        int count = 0;
        for (Course c : courses) if (c.isAssigned()) count++;
        return count;
    }

    public int getTotalUnassignedCourses() {
        return courses.size() - getTotalAssignedCourses();
    }

    public double getAverageCourseCredit() {
        if (courses.isEmpty()) return 0;
        int sum = 0;
        for (Course c : courses) sum += c.getCredits();
        return (double) sum / courses.size();
    }
}

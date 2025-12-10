import java.util.Scanner;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;

class Person {
    String id;
    String name;
    String role; 
    String department;
    String entryTime;
    boolean late;

    Person(String id, String name, String role, String department, String entryTime) {
        this.id = id;
        this.name = name;
        this.role = role;
        this.department = department;
        this.entryTime = entryTime;
        this.late = false;
    }

    boolean validateID() {
        if (role == null) return false;
        if (role.equalsIgnoreCase("Student")) return id != null && id.matches("ST\\d{6}");
        if (role.equalsIgnoreCase("Staff")) return id != null && id.matches("SF\\d{5}");
        if (role.equalsIgnoreCase("Visitor")) return id != null && !id.trim().isEmpty();
        return false;
    }

    void displayInfo() {
        System.out.println(id + " | " + name + " | " + role + " | " + (department==null?"-":department) + " | " + (entryTime==null?"-":entryTime) + (late?" | LATE":""));
    }
}

class Student extends Person {
    int age;
    int semester;
    double[] marks;
    double cgpa;
    char grade;

    int[] attendance = new int[30];
    int attendanceCount = 0;
    int lateCount = 0;

    Student(String id, String name, int age, String dept, int sem, double[] marks) {
        super(id, name, "Student", dept, "-");
        this.age = age;
        this.semester = sem;
        this.marks = marks == null ? new double[0] : marks.clone();
        computeCGPA();
        computeGrade();
    }

    void computeCGPA() {
        if (marks.length == 0) { cgpa = 0.0; return; }
        double sum = 0;
        for (double m : marks) sum += m;
        double avg = sum / marks.length; 
        cgpa = Math.round((avg / 25.0) * 100.0) / 100.0; 
        }

    void computeGrade() {
        if (cgpa >= 3.7) grade = 'A';
        else if (cgpa >= 3.0) grade = 'B';
        else if (cgpa >= 2.0) grade = 'C';
        else if (cgpa >= 1.0) grade = 'D';
        else grade = 'F';
    }

    void markAttendance() {
        if (attendanceCount < 30) {
            attendance[attendanceCount++] = 1;
        }
    }

    void markLate() {
        lateCount++;
    }

    @Override
    void displayInfo() {
        System.out.println(id + " | " + name + " | " + department + " | Sem:" + semester + " | CGPA:" + String.format("%.2f",cgpa) + " | Grade:" + grade + " | LateCount:" + lateCount);
    }
}

class Staff extends Person {
    String shift;

    Staff(String id, String name, String dept, String shift) {
        super(id, name, "Staff", dept, "-");
        this.shift = shift;
    }

    @Override
    void displayInfo() {
        System.out.println(id + " | " + name + " | Dept:" + department + " | Shift:" + shift + " | Entry:" + (entryTime==null?"-":entryTime) + (late?" | LATE":""));
    }
}

public class studentrecord {
    static Scanner sc = new Scanner(System.in);

    static Student[] students = new Student[200];
    static int studentCount = 0;

    static Person[] logs = new Person[300];
    static int logCount = 0;

    public static void main(String[] args) {
        while (true) {
            showMenu();
            int choice = readInt("Choose option: ");
            switch (choice) {
                case 1: enterCampus(); break;
                case 2: addNewStudent(); break;
                case 3: viewAllStudents(); break;
                case 4: viewCampusLog(); break;
                case 5: viewLateEntries(); break;
                case 6: departmentSummary(); break;
                case 7: searchStudentByID(); break;
                case 8: top3CGPA(); break;
                case 9: System.out.println("Exiting..."); return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    static void showMenu() {
        System.out.println("\n--- Campus Management Menu ---");
        System.out.println("1. Enter Campus");
        System.out.println("2. Add New Student");
        System.out.println("3. View All Students");
        System.out.println("4. View Campus Entry Log");
        System.out.println("5. View Late Entries");
        System.out.println("6. Department-Wise Summary");
        System.out.println("7. Search Student by ID");
        System.out.println("8. Top 3 Students by CGPA");
        System.out.println("9. Exit");
    }

    // Part 1
    static void enterCampus() {
        int attempts = 0;
        while (true) {
            System.out.print("ID: "); String id = sc.nextLine().trim();
            System.out.print("Name: "); String name = sc.nextLine().trim();
            System.out.print("Role (Student/Staff/Visitor): "); String role = sc.nextLine().trim();
            String dept = null;
            if (role.equalsIgnoreCase("Student") || role.equalsIgnoreCase("Staff")) {
                System.out.print("Department: "); dept = sc.nextLine().trim();
            }
            System.out.print("Entry Time (HH:MM): "); String time = sc.nextLine().trim();

        
            if (!role.equalsIgnoreCase("Student") && !role.equalsIgnoreCase("Staff") && !role.equalsIgnoreCase("Visitor")) {
                System.out.println("Access Denied: Unknown Role");
                return;
            }

            
            if (isEmpty(name) || hasDigits(name) || repeatedChars(name)) {
                System.out.println("Invalid name.");
                attempts++;
                if (attempts >= 3) { System.out.println("Entry temporarily locked. Try again later."); return; }
                continue;
            }

            
            Person p = new Person(id, name, role, dept, time);

            if (!p.validateID()) {
                attempts++;
                System.out.println("Invalid ID format.");
                if (attempts >= 3) { System.out.println("Entry temporarily locked. Try again later."); return; }
                continue;
            }

            
            if (!validateTimeFormat(time)) {
                System.out.println("Invalid time format.");
                return;
            }

            if (role.equalsIgnoreCase("Visitor")) {
                if (compareTime(time, "10:00") < 0) {
                    System.out.println("Visitors allowed only after 10:00. Access Denied.");
                    return;
                }
            }

            boolean isLate = false;
            if (role.equalsIgnoreCase("Student") && compareTime(time, "09:30") > 0) isLate = true;
            if (role.equalsIgnoreCase("Staff") && compareTime(time, "08:45") > 0) isLate = true;

            p.late = isLate;
            logs[logCount++] = p;

            
            if (role.equalsIgnoreCase("Student")) {
                Student s = findStudentByID(id);
                if (s != null) {
                    s.entryTime = time;
                    s.markAttendance();
                    if (isLate) s.markLate();
                } else {
                    System.out.println("Student not found in records. Consider adding them (option 2).");
                }
            }

            System.out.println("Entry logged.");
            return;
        }
    }

    // Part 2
    static void addNewStudent() {
        System.out.print("Student ID (ST######): "); String id = sc.nextLine().trim();
        System.out.print("Name: "); String name = sc.nextLine().trim();
        if (isEmpty(name) || hasDigits(name) || repeatedChars(name)) { System.out.println("Invalid name."); return; }
        int age = readInt("Age: ");
        System.out.print("Department: "); String dept = sc.nextLine().trim();
        int sem = readInt("Semester: ");

        int mcount;
        while (true) {
            mcount = readInt("Number of subjects (3-5): ");
            if (mcount >= 3 && mcount <= 5) break;
            System.out.println("Enter between 3 and 5.");
        }
        double[] marks = new double[mcount];
        for (int i = 0; i < mcount; i++) marks[i] = readDouble("Mark for subject " + (i+1) + ": ");

        Student s = new Student(id, name, Integer.valueOf(age), dept, sem, marks);
        students[studentCount++] = s;
        System.out.println("Student added. CGPA: " + String.format("%.2f", s.cgpa) + " Grade: " + s.grade);
    }

    static void viewAllStudents() {
        if (studentCount == 0) { System.out.println("No students."); return; }
        for (int i = 0; i < studentCount; i++) students[i].displayInfo();
    }

    // Part 4
    static void viewCampusLog() {
        if (logCount == 0) { System.out.println("No logs."); return; }
        for (int i = 0; i < logCount; i++) logs[i].displayInfo();
    }

    static void viewLateEntries() {
        boolean any = false;
        for (int i = 0; i < logCount; i++) {
            if (logs[i].late) { logs[i].displayInfo(); any = true; }
        }
        if (!any) System.out.println("No late entries.");
    }

    static void searchStudentByID() {
        System.out.print("Enter Student ID: "); String id = sc.nextLine().trim();
        Student s = findStudentByID(id);
        if (s == null) System.out.println("Student not found.");
        else s.displayInfo();
    }

    static Student findStudentByID(String id) {
        for (int i = 0; i < studentCount; i++) if (students[i].id.equalsIgnoreCase(id)) return students[i];
        return null;
    }

    static void departmentSummary() {
        if (studentCount == 0) { System.out.println("No students."); return; }
        Map<String, Integer> map = new HashMap<>();
        for (int i = 0; i < studentCount; i++) {
            String d = students[i].department == null ? "Unknown" : students[i].department.trim();
            String key = d.toLowerCase();
            map.put(key, map.getOrDefault(key, 0) + 1);
        }
        for (String k : map.keySet()) System.out.println(k + " : " + map.get(k));
    }

    static void top3CGPA() {
        if (studentCount == 0) { System.out.println("No students."); return; }
        List<Student> list = new ArrayList<>();
        for (int i = 0; i < studentCount; i++) list.add(students[i]);
        list.sort((a,b) -> Double.compare(b.cgpa, a.cgpa));
        int limit = Math.min(3, list.size());
        for (int i = 0; i < limit; i++) list.get(i).displayInfo();
    }

    // Part 5
    static boolean hasDigits(String s) { if (s == null) return false; for (char c : s.toCharArray()) if (Character.isDigit(c)) return true; return false; }
    static boolean isEmpty(String s) { return s == null || s.trim().isEmpty(); }
    static boolean repeatedChars(String s) { if (s == null) return false; s = s.trim(); if (s.length() < 3) return false; char c = s.charAt(0); for (char x : s.toCharArray()) if (x != c) return false; return true; }

    
    static boolean validateTimeFormat(String t) {
        if (t == null) return false;
        if (!t.matches("\\d{1,2}:\\d{2}")) return false;
        String[] p = t.split(":");
        try {
            int hh = Integer.parseInt(p[0]);
            int mm = Integer.parseInt(p[1]);
            return hh >= 0 && hh <= 23 && mm >= 0 && mm <= 59;
        } catch (Exception e) { return false; }
    }

    static int compareTime(String t1, String t2) {
        String[] a = t1.split(":"); String[] b = t2.split(":");
        int h1 = Integer.parseInt(a[0]); int m1 = Integer.parseInt(a[1]);
        int h2 = Integer.parseInt(b[0]); int m2 = Integer.parseInt(b[1]);
        if (h1 != h2) return h1 - h2; return m1 - m2;
    }

    
    static int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String line = sc.nextLine().trim();
                return Integer.parseInt(line);
            } catch (Exception e) { System.out.println("Invalid integer. Try again."); }
        }
    }

    static double readDouble(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String line = sc.nextLine().trim();
                return Double.parseDouble(line);
            } catch (Exception e) { System.out.println("Invalid number. Try again."); }
        }
    }
}

package com.codegnan.app.progran;

import java.util.*;
import java.sql.*;

public class MainProgram1 {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        // DATABASE CONNECTION DETAILS
        String url = "jdbc:mysql://localhost:3306/campus_placement";
        String username = "root";
        String password = "Shahanaz_1234";

        Connection con = null;

        try {

            con = DriverManager.getConnection(url, username, password);
            System.out.println("Database connected successfully!");

            boolean running = true;

            // ============== MAIN MENU ==============

            while (running) {

                System.out.println("\n==================================");
                System.out.println(" CAMPUS PLACEMENT MANAGEMENT SYSTEM");
                System.out.println("==================================");

                System.out.println("1. Register student");
                System.out.println("2. Admin menu");
                System.out.println("3. Student menu");
                System.out.println("0. Exit");

                System.out.print("Enter your choice: ");

                int choice;

                try {
                    choice = Integer.parseInt(sc.nextLine().trim());
                } catch (NumberFormatException e) {
                    System.out.println("Enter a valid number!");
                    continue;
                }

                switch (choice) {

                    // ============== 1. STUDENT REGISTRATION ==============

                    case 1:

                        System.out.println("\n========== STUDENT REGISTRATION ==========");

                        System.out.print("Enter student name: ");
                        String studentName = sc.nextLine().trim();

                        System.out.print("Enter department: ");
                        String department = sc.nextLine().trim();

                        if (studentName.isEmpty() || department.isEmpty()) {
                            System.out.println("Name and department cannot be empty!");
                            break;
                        }

                        int[] marks = new int[6];
                        double average = 0;
                        boolean validMarks = true;

                        System.out.println("Enter six semester marks (0-100):");

                        for (int i = 0; i < 6; i++) {

                            System.out.print("Semester " + (i + 1) + ": ");

                            try {
                                marks[i] = Integer.parseInt(sc.nextLine().trim());

                                if (marks[i] < 0 || marks[i] > 100) {
                                    System.out.println("Marks must be between 0 and 100!");
                                    validMarks = false;
                                    break;
                                }

                                average += marks[i];

                            } catch (NumberFormatException e) {
                                System.out.println("Invalid marks! Enter an integer.");
                                validMarks = false;
                                break;
                            }
                        }

                        if (!validMarks) {
                            System.out.println("Registration cancelled.");
                            break;
                        }

                        average = average / 6;

                        System.out.print("Enter skills separated by commas: ");
                        String skillInput = sc.nextLine();

                        Set<String> skills = new HashSet<>();

                        for (String skill : skillInput.split(",")) {
                            if (!skill.trim().isEmpty()) {
                                skills.add(skill.trim().toUpperCase(Locale.ROOT));
                            }
                        }

                        boolean oldAutoCommit = con.getAutoCommit();

                        try {

                            con.setAutoCommit(false);

                            int generatedStudentId;

                            String studentSql =
                                "INSERT INTO students(student_name, department) VALUES (?, ?)";

                            try (PreparedStatement ps = con.prepareStatement(
                                    studentSql, Statement.RETURN_GENERATED_KEYS)) {

                                ps.setString(1, studentName);
                                ps.setString(2, department);

                                ps.executeUpdate();

                                try (ResultSet keys = ps.getGeneratedKeys()) {

                                    if (!keys.next()) {
                                        throw new SQLException("Student ID not generated!");
                                    }

                                    generatedStudentId = keys.getInt(1);
                                }
                            }

                            // INSERT SIX SEMESTER MARKS

                            String marksSql =
                                "INSERT INTO student_semester_marks " +
                                "(student_id, semester_no, percentage) VALUES (?, ?, ?)";

                            try (PreparedStatement ps = con.prepareStatement(marksSql)) {

                                for (int i = 0; i < 6; i++) {

                                    ps.setInt(1, generatedStudentId);
                                    ps.setInt(2, i + 1);
                                    ps.setInt(3, marks[i]);

                                    ps.addBatch();
                                }

                                ps.executeBatch();
                            }

                            // INSERT UNIQUE SKILLS

                            String skillSql =
                                "INSERT INTO student_skills(student_id, skill_name) VALUES (?, ?)";

                            try (PreparedStatement ps = con.prepareStatement(skillSql)) {

                                for (String skill : skills) {

                                    ps.setInt(1, generatedStudentId);
                                    ps.setString(2, skill);

                                    ps.addBatch();
                                }

                                if (!skills.isEmpty()) {
                                    ps.executeBatch();
                                }
                            }

                            con.commit();

                            System.out.println("\nStudent registered successfully!");
                            System.out.println("Generated Student ID: " + generatedStudentId);
                            System.out.printf("Average Percentage: %.2f%%\n", average);
                            System.out.println("Skills: " + skills);

                        } catch (SQLException e) {

                            con.rollback();
                            System.out.println("Registration failed: " + e.getMessage());

                        } finally {

                            con.setAutoCommit(oldAutoCommit);
                        }

                        break;

                    // ============== 2. ADMIN MENU ==============

                    case 2:

                        boolean adminRunning = true;

                        while (adminRunning) {

                            System.out.println("\n========== ADMIN MENU ==========");
                            System.out.println("1. View all students");
                            System.out.println("2. Add a job");
                            System.out.println("3. View all jobs");
                            System.out.println("4. View all applications");
                            System.out.println("5. Update application status");
                            System.out.println("6. View reports");
                            System.out.println("0. Back to main menu");

                            System.out.print("Enter your choice: ");

                            int adminChoice;

                            try {
                                adminChoice = Integer.parseInt(sc.nextLine().trim());
                            } catch (NumberFormatException e) {
                                System.out.println("Enter a valid number!");
                                continue;
                            }

                            switch (adminChoice) {

                                // VIEW ALL STUDENTS

                                case 1:

                                    System.out.println("\n========== ALL STUDENTS ==========");

                                    String viewStudents =
                                        "SELECT student_id, student_name, department FROM students ORDER BY student_id";

                                    try (PreparedStatement ps = con.prepareStatement(viewStudents);
                                         ResultSet rs = ps.executeQuery()) {

                                        boolean found = false;

                                        while (rs.next()) {

                                            found = true;

                                            System.out.println("\nStudent ID: " + rs.getInt("student_id"));
                                            System.out.println("Name: " + rs.getString("student_name"));
                                            System.out.println("Department: " + rs.getString("department"));
                                        }

                                        if (!found) {
                                            System.out.println("No students found.");
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                    }

                                    break;

                                // ADD A JOB

                                case 2:

                                    System.out.println("\n========== ADD A JOB ==========");

                                    System.out.print("Enter company name: ");
                                    String company = sc.nextLine().trim();

                                    System.out.print("Enter job title: ");
                                    String jobTitle = sc.nextLine().trim();

                                    if (company.isEmpty() || jobTitle.isEmpty()) {
                                        System.out.println("Company and job title cannot be empty!");
                                        break;
                                    }

                                    double minimum;

                                    try {

                                        System.out.print("Enter minimum percentage: ");
                                        minimum = Double.parseDouble(sc.nextLine().trim());

                                        if (minimum < 0 || minimum > 100) {
                                            System.out.println("Percentage must be between 0 and 100!");
                                            break;
                                        }

                                    } catch (NumberFormatException e) {
                                        System.out.println("Invalid percentage!");
                                        break;
                                    }

                                    String addJob =
                                        "INSERT INTO jobs(company_name, job_title, min_percentage) VALUES (?, ?, ?)";

                                    try (PreparedStatement ps = con.prepareStatement(
                                            addJob, Statement.RETURN_GENERATED_KEYS)) {

                                        ps.setString(1, company);
                                        ps.setString(2, jobTitle);
                                        ps.setDouble(3, minimum);

                                        ps.executeUpdate();

                                        try (ResultSet keys = ps.getGeneratedKeys()) {

                                            if (keys.next()) {
                                                System.out.println("Job added successfully!");
                                                System.out.println("Generated Job ID: " + keys.getInt(1));
                                            } else {
                                                System.out.println("Job inserted, but generated ID was unavailable.");
                                            }
                                        }

                                    } catch (SQLException e) {
                                        System.out.println("Unable to add job: " + e.getMessage());
                                    }

                                    break;

                                // VIEW ALL JOBS

                                case 3:

                                    System.out.println("\n========== ALL JOBS ==========");

                                    String viewJobs =
                                        "SELECT * FROM jobs ORDER BY job_id";

                                    try (PreparedStatement ps = con.prepareStatement(viewJobs);
                                         ResultSet rs = ps.executeQuery()) {

                                        boolean found = false;

                                        while (rs.next()) {

                                            found = true;

                                            System.out.println("\nJob ID: " + rs.getInt("job_id"));
                                            System.out.println("Company: " + rs.getString("company_name"));
                                            System.out.println("Title: " + rs.getString("job_title"));
                                            System.out.printf("Minimum Percentage: %.2f%%\n",
                                                rs.getDouble("min_percentage"));
                                        }

                                        if (!found) {
                                            System.out.println("No jobs found.");
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                    }

                                    break;

                                // VIEW ALL APPLICATIONS

                                case 4:

                                    System.out.println("\n========== ALL APPLICATIONS ==========");

                                    String viewApplications =
                                        "SELECT a.application_id, a.student_id, s.student_name, " +
                                        "a.job_id, j.company_name, j.job_title, a.application_status " +
                                        "FROM job_applications a " +
                                        "JOIN students s ON a.student_id = s.student_id " +
                                        "JOIN jobs j ON a.job_id = j.job_id " +
                                        "ORDER BY a.application_id";

                                    try (PreparedStatement ps = con.prepareStatement(viewApplications);
                                         ResultSet rs = ps.executeQuery()) {

                                        boolean found = false;

                                        while (rs.next()) {

                                            found = true;

                                            System.out.println("\nApplication ID: " + rs.getInt("application_id"));
                                            System.out.println("Student ID: " + rs.getInt("student_id"));
                                            System.out.println("Student Name: " + rs.getString("student_name"));
                                            System.out.println("Job ID: " + rs.getInt("job_id"));
                                            System.out.println("Company: " + rs.getString("company_name"));
                                            System.out.println("Job: " + rs.getString("job_title"));
                                            System.out.println("Status: " + rs.getString("application_status"));
                                        }

                                        if (!found) {
                                            System.out.println("No applications found.");
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                    }

                                    break;

                                // UPDATE APPLICATION STATUS

                                case 5:

                                    System.out.println("\n========== UPDATE APPLICATION STATUS ==========");

                                    int applicationId;

                                    try {
                                        System.out.print("Enter application ID: ");
                                        applicationId = Integer.parseInt(sc.nextLine().trim());

                                        if (applicationId <= 0) {
                                            System.out.println("Invalid application ID!");
                                            break;
                                        }

                                    } catch (NumberFormatException e) {
                                        System.out.println("Invalid application ID!");
                                        break;
                                    }

                                    System.out.println("1. SELECTED");
                                    System.out.println("2. REJECTED");

                                    System.out.print("Enter your decision: ");

                                    int decision;

                                    try {
                                        decision = Integer.parseInt(sc.nextLine().trim());
                                    } catch (NumberFormatException e) {
                                        System.out.println("Invalid decision!");
                                        break;
                                    }

                                    String newStatus;

                                    if (decision == 1) {
                                        newStatus = "SELECTED";
                                    } else if (decision == 2) {
                                        newStatus = "REJECTED";
                                    } else {
                                        System.out.println("Invalid decision!");
                                        break;
                                    }

                                    String updateStatus =
                                        "UPDATE job_applications SET application_status = ? " +
                                        "WHERE application_id = ? AND application_status = 'PENDING'";

                                    try (PreparedStatement ps = con.prepareStatement(updateStatus)) {

                                        ps.setString(1, newStatus);
                                        ps.setInt(2, applicationId);

                                        int rows = ps.executeUpdate();

                                        if (rows == 1) {
                                            System.out.println("Application status updated to " + newStatus);
                                        } else {
                                            System.out.println("Application not found or already decided.");
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                    }

                                    break;

                                // VIEW REPORTS

                                case 6:

                                    System.out.println("\n========== PLACEMENT REPORTS ==========");

                                    String reportSql =
                                        "SELECT (SELECT COUNT(*) FROM students) AS total_students, " +
                                        "(SELECT COUNT(*) FROM jobs) AS total_jobs, " +
                                        "(SELECT COUNT(*) FROM job_applications) AS total_applications";

                                    try (PreparedStatement ps = con.prepareStatement(reportSql);
                                         ResultSet rs = ps.executeQuery()) {

                                        if (rs.next()) {

                                            System.out.println("Total Students: " + rs.getInt("total_students"));
                                            System.out.println("Total Jobs: " + rs.getInt("total_jobs"));
                                            System.out.println("Total Applications: " + rs.getInt("total_applications"));
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                    }

                                    int pending = 0;
                                    int selected = 0;
                                    int rejected = 0;

                                    String statusSql =
                                        "SELECT application_status, COUNT(*) AS application_count " +
                                        "FROM job_applications GROUP BY application_status";

                                    try (PreparedStatement ps = con.prepareStatement(statusSql);
                                         ResultSet rs = ps.executeQuery()) {

                                        while (rs.next()) {

                                            String status = rs.getString("application_status");
                                            int count = rs.getInt("application_count");

                                            if ("PENDING".equals(status)) {
                                                pending = count;
                                            } else if ("SELECTED".equals(status)) {
                                                selected = count;
                                            } else if ("REJECTED".equals(status)) {
                                                rejected = count;
                                            }
                                        }

                                        System.out.println("\nPENDING: " + pending);
                                        System.out.println("SELECTED: " + selected);
                                        System.out.println("REJECTED: " + rejected);

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                    }

                                    break;

                                case 0:
                                    adminRunning = false;
                                    System.out.println("Returning to main menu...");
                                    break;

                                default:
                                    System.out.println("Invalid admin choice!");
                            }
                        }

                        break;

                    // ============== 3. STUDENT MENU ==============

                    case 3:

                        int studentId;

                        try {

                            System.out.print("Enter your student ID: ");
                            studentId = Integer.parseInt(sc.nextLine().trim());

                            if (studentId <= 0) {
                                System.out.println("Invalid student ID!");
                                break;
                            }

                        } catch (NumberFormatException e) {
                            System.out.println("Student ID must be a number.");
                            break;
                        }

                        // VERIFY STUDENT ID

                        String checkStudent =
                            "SELECT student_name FROM students WHERE student_id = ?";

                        boolean studentExists = false;

                        try (PreparedStatement ps = con.prepareStatement(checkStudent)) {

                            ps.setInt(1, studentId);

                            try (ResultSet rs = ps.executeQuery()) {

                                if (rs.next()) {
                                    studentExists = true;
                                    System.out.println("Welcome, " + rs.getString("student_name"));
                                }
                            }

                        } catch (SQLException e) {
                            System.out.println(e.getMessage());
                        }

                        if (!studentExists) {
                            System.out.println("Student not found!");
                            break;
                        }

                        boolean studentRunning = true;

                        while (studentRunning) {

                            System.out.println("\n========== STUDENT MENU ==========");
                            System.out.println("1. View my profile");
                            System.out.println("2. View jobs");
                            System.out.println("3. Apply for a job");
                            System.out.println("4. View my applications");
                            System.out.println("0. Back to main menu");

                            System.out.print("Enter your choice: ");

                            int studentChoice;

                            try {
                                studentChoice = Integer.parseInt(sc.nextLine().trim());
                            } catch (NumberFormatException e) {
                                System.out.println("Enter a valid number!");
                                continue;
                            }

                            switch (studentChoice) {

                                // VIEW MY PROFILE

                                case 1:

                                    System.out.println("\n========== MY PROFILE ==========");

                                    String profileSql =
                                        "SELECT * FROM students WHERE student_id = ?";

                                    try (PreparedStatement ps = con.prepareStatement(profileSql)) {

                                        ps.setInt(1, studentId);

                                        try (ResultSet rs = ps.executeQuery()) {

                                            if (rs.next()) {

                                                System.out.println("Student ID: " + rs.getInt("student_id"));
                                                System.out.println("Name: " + rs.getString("student_name"));
                                                System.out.println("Department: " + rs.getString("department"));
                                            }
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                    }

                                    // DISPLAY MARKS

                                    String marksQuery =
                                        "SELECT semester_no, percentage FROM student_semester_marks " +
                                        "WHERE student_id = ? ORDER BY semester_no";

                                    double total = 0;
                                    int markCount = 0;

                                    try (PreparedStatement ps = con.prepareStatement(marksQuery)) {

                                        ps.setInt(1, studentId);

                                        try (ResultSet rs = ps.executeQuery()) {

                                            System.out.println("\nSemester Marks:");

                                            while (rs.next()) {

                                                System.out.println("Semester " +
                                                    rs.getInt("semester_no") + ": " +
                                                    rs.getInt("percentage"));

                                                total += rs.getDouble("percentage");
                                                markCount++;
                                            }
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                    }

                                    if (markCount == 6) {
                                        System.out.printf("Average: %.2f%%\n", total / 6);
                                    } else {
                                        System.out.println("Six semester marks are not available.");
                                    }

                                    // DISPLAY SKILLS

                                    String skillsQuery =
                                        "SELECT skill_name FROM student_skills WHERE student_id = ?";

                                    try (PreparedStatement ps = con.prepareStatement(skillsQuery)) {

                                        ps.setInt(1, studentId);

                                        try (ResultSet rs = ps.executeQuery()) {

                                            System.out.println("\nSkills:");

                                            boolean found = false;

                                            while (rs.next()) {
                                                found = true;
                                                System.out.println(rs.getString("skill_name"));
                                            }

                                            if (!found) {
                                                System.out.println("No skills found.");
                                            }
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                    }

                                    break;

                                // VIEW JOBS

                                case 2:

                                    System.out.println("\n========== AVAILABLE JOBS ==========");

                                    String jobsQuery =
                                        "SELECT * FROM jobs ORDER BY job_id";

                                    try (PreparedStatement ps = con.prepareStatement(jobsQuery);
                                         ResultSet rs = ps.executeQuery()) {

                                        boolean found = false;

                                        while (rs.next()) {

                                            found = true;

                                            System.out.println("\nJob ID: " + rs.getInt("job_id"));
                                            System.out.println("Company: " + rs.getString("company_name"));
                                            System.out.println("Title: " + rs.getString("job_title"));
                                            System.out.printf("Minimum Percentage: %.2f%%\n",
                                                rs.getDouble("min_percentage"));
                                        }

                                        if (!found) {
                                            System.out.println("No jobs available.");
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                    }

                                    break;

                                // APPLY FOR A JOB

                                case 3:

                                    System.out.println("\n========== APPLY FOR A JOB ==========");

                                    int jobId;

                                    try {

                                        System.out.print("Enter job ID: ");
                                        jobId = Integer.parseInt(sc.nextLine().trim());

                                        if (jobId <= 0) {
                                            System.out.println("Invalid job ID!");
                                            break;
                                        }

                                    } catch (NumberFormatException e) {
                                        System.out.println("Invalid job ID!");
                                        break;
                                    }

                                    // GET STUDENT AVERAGE

                                    double studentAverage = 0;
                                    int savedMarks = 0;

                                    String averageSql =
                                        "SELECT AVG(percentage) AS avg_marks, COUNT(*) AS mark_count " +
                                        "FROM student_semester_marks WHERE student_id = ?";

                                    try (PreparedStatement ps = con.prepareStatement(averageSql)) {

                                        ps.setInt(1, studentId);

                                        try (ResultSet rs = ps.executeQuery()) {

                                            if (rs.next()) {
                                                studentAverage = rs.getDouble("avg_marks");
                                                savedMarks = rs.getInt("mark_count");
                                            }
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                        break;
                                    }

                                    if (savedMarks != 6) {
                                        System.out.println("Exactly six semester marks are required.");
                                        break;
                                    }

                                    // CHECK JOB AND MINIMUM PERCENTAGE

                                    double jobMinimum;
                                    boolean jobExists = false;

                                    String jobCheck =
                                        "SELECT min_percentage FROM jobs WHERE job_id = ?";

                                    try (PreparedStatement ps = con.prepareStatement(jobCheck)) {

                                        ps.setInt(1, jobId);

                                        try (ResultSet rs = ps.executeQuery()) {

                                            if (rs.next()) {
                                                jobExists = true;
                                                jobMinimum = rs.getDouble("min_percentage");
                                            } else {
                                                jobMinimum = 0;
                                            }
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                        break;
                                    }

                                    if (!jobExists) {
                                        System.out.println("Job not found!");
                                        break;
                                    }

                                    if (studentAverage < jobMinimum) {
                                        System.out.printf("Not eligible! Your average: %.2f%%, Required: %.2f%%\n",
                                            studentAverage, jobMinimum);
                                        break;
                                    }

                                    // INSERT APPLICATION

                                    String applySql =
                                        "INSERT INTO job_applications " +
                                        "(student_id, job_id, application_status) " +
                                        "VALUES (?, ?, 'PENDING')";

                                    try (PreparedStatement ps = con.prepareStatement(applySql)) {

                                        ps.setInt(1, studentId);
                                        ps.setInt(2, jobId);

                                        ps.executeUpdate();

                                        System.out.println("Application submitted successfully!");
                                        System.out.println("Application Status: PENDING");

                                    } catch (SQLException e) {

                                        if ("23000".equals(e.getSQLState())) {
                                            System.out.println("You have already applied for this job!");
                                        } else {
                                            System.out.println("Application failed: " + e.getMessage());
                                        }
                                    }

                                    break;

                                // VIEW MY APPLICATIONS

                                case 4:

                                    System.out.println("\n========== MY APPLICATIONS ==========");

                                    String myApplications =
                                        "SELECT a.application_id, j.job_title, j.company_name, " +
                                        "a.application_status " +
                                        "FROM job_applications a " +
                                        "JOIN jobs j ON a.job_id = j.job_id " +
                                        "WHERE a.student_id = ? " +
                                        "ORDER BY a.application_id";

                                    try (PreparedStatement ps = con.prepareStatement(myApplications)) {

                                        ps.setInt(1, studentId);

                                        try (ResultSet rs = ps.executeQuery()) {

                                            boolean found = false;

                                            while (rs.next()) {

                                                found = true;

                                                System.out.println("\nApplication ID: " +
                                                    rs.getInt("application_id"));

                                                System.out.println("Company: " +
                                                    rs.getString("company_name"));

                                                System.out.println("Job: " +
                                                    rs.getString("job_title"));

                                                System.out.println("Status: " +
                                                    rs.getString("application_status"));
                                            }

                                            if (!found) {
                                                System.out.println("No applications found.");
                                            }
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                    }

                                    break;

                                case 0:
                                    studentRunning = false;
                                    System.out.println("Returning to main menu...");
                                    break;

                                default:
                                    System.out.println("Invalid student choice!");
                            }
                        }

                        break;

                    // EXIT

                    case 0:

                        running = false;

                        System.out.println("\nThank you for using Campus Placement Management System!");

                        break;

                    default:
                        System.out.println("Invalid main menu choice!");
                }
            }

        } catch (SQLException e) {

            System.out.println("Database connection error!");
            System.out.println("Reason: " + e.getMessage());

        } finally {

            try {
                if (con != null) {
                    con.close();
                }
            } catch (SQLException e) {
                System.out.println("Error closing database connection: " + e.getMessage());
            }

            sc.close();
        }
    }
}
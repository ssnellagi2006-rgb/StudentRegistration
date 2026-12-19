
package studentregistration;

import java.sql.*;

public class StudentBackend {

    public static String registerStudent(
            String name, String usn,
            String department, String semester) {

        name = name.trim();
        usn = usn.trim().toUpperCase();

        // Check empty fields
        if (name.isEmpty() || usn.isEmpty()
                || department.equals("Select Department")
                || semester.equals("Select Semester")) {

            return "All fields are required!";
        }

        // Validate student name
        if (!name.matches("[a-zA-Z ]+")
                || name.length() > 100) {

            return "Enter a valid student name!";
        }

        // Validate 12-character USN
        if (!usn.matches("[0-9]{2}ET[A-Z]{2}[0-9]{6}")) {

            return "Invalid USN! Example: 25ETCS002259";
        }

        // Department Code Validation
        String deptCode;

        switch (department) {

            case "CSE":
                deptCode = "CS";
                break;

            case "AIML":
                deptCode = "AI";
                break;

            case "EC":
                deptCode = "EC";
                break;

            case "EEE":
                deptCode = "EE";
                break;

            case "Mechanical":
                deptCode = "ME";
                break;

            case "Civil":
                deptCode = "CV";
                break;

            case "ISE":
                deptCode = "IS";
                break;

            case "Data Science":
                deptCode = "DS";
                break;

            case "Cyber Security":
                deptCode = "CY";
                break;

            case "Information Technology":
                deptCode = "IT";
                break;

            case "Aerospace":
                deptCode = "AE";
                break;

            case "Biotechnology":
                deptCode = "BT";
                break;

            case "Chemical":
                deptCode = "CH";
                break;

            case "Mechatronics":
                deptCode = "MC";
                break;

            case "Robotics":
                deptCode = "RO";
                break;

            default:
                return "Invalid department!";
        }

        // Match USN with selected department
        String usnDeptCode = usn.substring(4, 6);

        if (!usnDeptCode.equals(deptCode)) {

            return "USN does not match selected department!"
                    + "\nExpected department code: " + deptCode;
        }

        // Validate semester
        if (!semester.matches("[1-8]")) {

            return "Semester must be between 1 and 8!";
        }

        // Insert student into MySQL database
        String sql = "INSERT INTO students "
                + "(name, usn, department, semester) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, usn);
            ps.setString(3, department);
            ps.setInt(4, Integer.parseInt(semester));

            ps.executeUpdate();

            return "Student Registered Successfully!";

        } catch (SQLIntegrityConstraintViolationException e) {

            if (e.getErrorCode() == 1062) {
                return "USN already registered!";
            }

            return "Invalid database record!";

        } catch (SQLException e) {

            return "Database Error: " + e.getMessage();
        }
    }
}



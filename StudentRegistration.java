
package studentregistration;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class StudentRegistration extends JFrame {

    JTextField nameField, usnField;
    JComboBox<String> deptBox, semBox;

    JButton registerButton, searchButton;
    JButton viewButton, clearButton;

    private final File file = new File("students.csv");

    private final Map<String, String> departments =
            new LinkedHashMap<>();

    // ==========================================
    // FRONTEND - JAVA SWING AND AWT
    // ==========================================

    public StudentRegistration() {

        departments.put("CSE", "CS");
        departments.put("AIML", "AI");
        departments.put("EC", "EC");
        departments.put("EEE", "EE");
        departments.put("Mechanical", "ME");
        departments.put("Civil", "CV");
        departments.put("ISE", "IS");
        departments.put("Data Science", "DS");
        departments.put("Cyber Security", "CY");
        departments.put("Information Technology", "IT");
        departments.put("Aerospace", "AE");
        departments.put("Biotechnology", "BT");
        departments.put("Chemical", "CH");
        departments.put("Mechatronics", "MC");
        departments.put("Robotics", "RO");

        setTitle("Student Registration System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        getContentPane().setBackground(
                new Color(240, 244, 250));

        // Heading

        JLabel heading = new JLabel(
                "Student Registration System",
                SwingConstants.CENTER);

        heading.setFont(
                new Font("Arial", Font.BOLD, 26));

        heading.setForeground(
                new Color(25, 45, 80));

        heading.setBorder(
                BorderFactory.createEmptyBorder(
                        25, 10, 15, 10));

        add(heading, BorderLayout.NORTH);

        // Registration Form

        JPanel form = new JPanel(
                new GridLayout(4, 2, 15, 20));

        form.setOpaque(false);

        form.setBorder(
                BorderFactory.createEmptyBorder(
                        20, 35, 20, 35));

        nameField = new JTextField(20);
        usnField = new JTextField(20);

        deptBox = new JComboBox<>();
        deptBox.addItem("Select Department");

        for (String department : departments.keySet()) {
            deptBox.addItem(department);
        }

        semBox = new JComboBox<>(new String[]{
            "Select Semester",
            "1", "2", "3", "4",
            "5", "6", "7", "8"
        });

        form.add(createLabel("Student Name:"));
        form.add(nameField);

        form.add(createLabel("USN:"));
        form.add(usnField);

        form.add(createLabel("Department:"));
        form.add(deptBox);

        form.add(createLabel("Semester:"));
        form.add(semBox);

        add(form, BorderLayout.CENTER);

        // ==========================================
        // COLOURED BUTTONS
        // ==========================================

        registerButton = createButton(
                "Register", new Color(22, 163, 74));

        searchButton = createButton(
                "Search by USN", new Color(37, 99, 235));

        viewButton = createButton(
                "View Students", new Color(147, 51, 234));

        clearButton = createButton(
                "Clear", new Color(234, 88, 12));

        JPanel buttons = new JPanel(
                new GridLayout(2, 2, 15, 15));

        buttons.setOpaque(false);

        buttons.setBorder(
                BorderFactory.createEmptyBorder(
                        15, 35, 30, 35));

        buttons.add(registerButton);
        buttons.add(searchButton);
        buttons.add(viewButton);
        buttons.add(clearButton);

        add(buttons, BorderLayout.SOUTH);

        // Button Actions

        registerButton.addActionListener(
                e -> registerStudent());

        searchButton.addActionListener(
                e -> searchStudent());

        viewButton.addActionListener(
                e -> viewStudents());

        clearButton.addActionListener(
                e -> clearFields());

        setSize(680, 470);
        setMinimumSize(new Dimension(600, 420));
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // Create Labels

    private JLabel createLabel(String text) {

        JLabel label = new JLabel(text);

        label.setFont(
                new Font("Arial", Font.BOLD, 15));

        return label;
    }

    // ==========================================
    // BUTTON DESIGN AND HOVER ANIMATION
    // ==========================================

    private JButton createButton(
            String text, Color color) {

        JButton button = new JButton(text) {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 =
                        (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(getBackground());

                g2.fillRoundRect(
                        0, 0,
                        getWidth(), getHeight(),
                        15, 15);

                g2.dispose();

                super.paintComponent(g);
            }
        };

        button.setBackground(color);
        button.setForeground(Color.WHITE);

        button.setFont(
                new Font("Arial", Font.BOLD, 15));

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);

        button.setPreferredSize(
                new Dimension(180, 45));

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        // Hover Effect

        button.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(color.darker());
                button.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(color);
                button.repaint();
            }
        });

        return button;
    }

    // ==========================================
    // BACKEND - VALIDATION
    // ==========================================

    private String validateStudent(
            String name, String usn,
            String department, String semester) {

        if (name.isEmpty() || usn.isEmpty()
                || !departments.containsKey(department)
                || semester.equals("Select Semester")) {

            return "All fields are required!";
        }

        if (!name.matches("[a-zA-Z ]+")
                || name.length() > 100) {

            return "Enter a valid student name!";
        }

        if (!usn.matches(
                "[0-9]{2}ET[A-Z]{2}[0-9]{6}")) {

            return "Invalid USN!\nExample: 25ETCS002259";
        }

        String expectedCode =
                departments.get(department);

        if (!usn.substring(4, 6)
                .equals(expectedCode)) {

            return """
                   USN does not match department!
                   Expected code: """ + expectedCode;
        }

        if (!semester.matches("[1-8]")) {

            return "Semester must be between 1 and 8!";
        }

        return null;
    }

    // ==========================================
    // READ ALL STUDENT RECORDS
    // ==========================================

    private java.util.List<String[]> readStudents()
            throws IOException {

        java.util.List<String[]> records =
                new ArrayList<>();

        if (!file.exists()) {
            return records;
        }

        java.util.List<String> lines =
                Files.readAllLines(
                        file.toPath(),
                        StandardCharsets.UTF_8);

        for (String line : lines) {

            String[] data = line.split(",", -1);

            if (data.length != 4) {
                throw new IOException(
                        "Invalid record in students.csv");
            }

            records.add(data);
        }

        return records;
    }

    // ==========================================
    // SAVE STUDENT RECORDS
    // ==========================================

    private void saveStudents(
            java.util.List<String[]> records)
            throws IOException {

        java.util.List<String> lines =
                new ArrayList<>();

        for (String[] student : records) {

            lines.add(String.join(",", student));
        }

        Path target = file.toPath().toAbsolutePath();

        Path temp = Files.createTempFile(
                target.getParent(), "students-", ".tmp");

        try {

            Files.write(
                    temp, lines, StandardCharsets.UTF_8);

            try {

                Files.move(temp, target,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);

            } catch (AtomicMoveNotSupportedException e) {

                Files.move(temp, target,
                        StandardCopyOption.REPLACE_EXISTING);
            }

        } finally {

            Files.deleteIfExists(temp);
        }
    }

    // ==========================================
    // REGISTER STUDENT
    // ==========================================

    private void registerStudent() {

        String name = nameField.getText().trim();

        String usn = usnField.getText()
                .trim().toUpperCase(Locale.ROOT);

        String department =
                deptBox.getSelectedItem().toString();

        String semester =
                semBox.getSelectedItem().toString();

        String error = validateStudent(
                name, usn, department, semester);

        if (error != null) {

            showError(this, error);
            return;
        }

        try {

            java.util.List<String[]> records =
                    readStudents();

            for (String[] student : records) {

                if (student[1].equalsIgnoreCase(usn)) {

                    showError(this,
                            "USN already registered!");

                    return;
                }
            }

            records.add(new String[]{
                name, usn, department, semester
            });

            saveStudents(records);

            showSuccess(this,
                    "Student Registered Successfully!"
                    + "\n\nName: " + name
                    + "\nUSN: " + usn
                    + "\nDepartment: " + department
                    + "\nSemester: " + semester);

            clearFields();

        } catch (IOException e) {

            showError(this,
                    "Unable to save student details!"
                    + "\n" + e.getMessage());
        }
    }

    // ==========================================
    // SEARCH STUDENT BY USN
    // ==========================================

    private void searchStudent() {

        String searchUSN =
                JOptionPane.showInputDialog(
                        this,
                        "Enter Student USN:",
                        usnField.getText().trim());

        if (searchUSN == null) {
            return;
        }

        searchUSN = searchUSN.trim()
                .toUpperCase(Locale.ROOT);

        if (!searchUSN.matches(
                "[0-9]{2}ET[A-Z]{2}[0-9]{6}")) {

            showError(this, "Enter a valid USN!");
            return;
        }

        try {

            for (String[] student : readStudents()) {

                if (student[1]
                        .equalsIgnoreCase(searchUSN)) {

                    nameField.setText(student[0]);
                    usnField.setText(student[1]);

                    deptBox.setSelectedItem(student[2]);
                    semBox.setSelectedItem(student[3]);

                    showSuccess(this,
                            "Student Found Successfully!"
                            + "\n\nName: " + student[0]
                            + "\nUSN: " + student[1]
                            + "\nDepartment: " + student[2]
                            + "\nSemester: " + student[3]);

                    return;
                }
            }

            showError(this,
                    "Student not found!"
                    + "\nUSN: " + searchUSN);

        } catch (IOException e) {

            showError(this,
                    "Unable to retrieve student details!");
        }
    }

    // ==========================================
    // VIEW ALL STUDENTS
    // ==========================================

    private void viewStudents() {

        DefaultTableModel model =
                new DefaultTableModel(
                        new String[]{
                            "Student Name",
                            "USN",
                            "Department",
                            "Semester"
                        }, 0) {

            @Override
            public boolean isCellEditable(
                    int row, int column) {

                return false;
            }
        };

        try {

            refreshTable(model);

        } catch (IOException e) {

            showError(this,
                    "Unable to read student records!");

            return;
        }

        if (model.getRowCount() == 0) {

            showError(this,
                    "No students registered yet!");

            return;
        }

        JDialog dialog = new JDialog(
                this, "Registered Students", true);

        dialog.setLayout(new BorderLayout(10, 10));

        dialog.setDefaultCloseOperation(
                JDialog.DISPOSE_ON_CLOSE);

        JLabel heading = new JLabel(
                "Registered Students",
                SwingConstants.CENTER);

        heading.setFont(
                new Font("Arial", Font.BOLD, 24));

        heading.setBorder(
                BorderFactory.createEmptyBorder(
                        15, 10, 10, 10));

        dialog.add(heading, BorderLayout.NORTH);

        JTable table = new JTable(model);

        table.setRowHeight(30);
        table.setFont(new Font("Arial", Font.PLAIN, 14));

        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        table.setAutoCreateRowSorter(true);

        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 14));

        table.getTableHeader().setBackground(
                new Color(35, 55, 85));

        table.getTableHeader().setForeground(
                Color.WHITE);

        JScrollPane scrollPane =
                new JScrollPane(table);

        dialog.add(scrollPane, BorderLayout.CENTER);

        // Edit, Delete and Close Buttons

        JButton editButton = createButton(
                "Edit Student",
                new Color(8, 145, 178));

        JButton deleteButton = createButton(
                "Delete Student",
                new Color(220, 38, 38));

        JButton closeButton = createButton(
                "Close",
                new Color(100, 116, 139));

        JPanel buttonPanel = new JPanel(
                new GridLayout(1, 3, 15, 10));

        buttonPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 20, 20, 20));

        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(closeButton);

        dialog.add(buttonPanel, BorderLayout.SOUTH);

        // Edit Action

        editButton.addActionListener(e -> {

            int selectedRow = table.getSelectedRow();

            if (selectedRow == -1) {

                showError(dialog,
                        "Please select a student to edit!");

                return;
            }

            int row = table.convertRowIndexToModel(
                    selectedRow);

            String oldUSN =
                    model.getValueAt(row, 1).toString();

            editStudent(dialog, oldUSN, model);
        });

        // Delete Action

        deleteButton.addActionListener(e -> {

            int selectedRow = table.getSelectedRow();

            if (selectedRow == -1) {

                showError(dialog,
                        "Please select a student to delete!");

                return;
            }

            int row = table.convertRowIndexToModel(
                    selectedRow);

            String usn =
                    model.getValueAt(row, 1).toString();

            deleteStudent(dialog, usn, model);
        });

        closeButton.addActionListener(
                e -> dialog.dispose());

        dialog.setSize(850, 450);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // Refresh Student Table

    private void refreshTable(DefaultTableModel model)
            throws IOException {

        java.util.List<String[]> records =
                readStudents();

        model.setRowCount(0);

        for (String[] student : records) {

            model.addRow(student);
        }
    }

    // ==========================================
    // EDIT STUDENT DETAILS
    // ==========================================

    private void editStudent(
            Component parent,
            String oldUSN,
            DefaultTableModel model) {

        try {

            java.util.List<String[]> records =
                    readStudents();

            int index = -1;

            for (int i = 0; i < records.size(); i++) {

                if (records.get(i)[1]
                        .equalsIgnoreCase(oldUSN)) {

                    index = i;
                    break;
                }
            }

            if (index == -1) {

                showError(parent, "Student not found!");
                return;
            }

            String[] student = records.get(index);

            JTextField editName =
                    new JTextField(student[0]);

            JTextField editUSN =
                    new JTextField(student[1]);

            JComboBox<String> editDept =
                    new JComboBox<>(
                            departments.keySet()
                                    .toArray(new String[0]));

            editDept.setSelectedItem(student[2]);

            JComboBox<String> editSem =
                    new JComboBox<>(new String[]{
                        "1", "2", "3", "4",
                        "5", "6", "7", "8"
                    });

            editSem.setSelectedItem(student[3]);

            JPanel panel = new JPanel(
                    new GridLayout(4, 2, 10, 15));

            panel.setPreferredSize(
                    new Dimension(420, 180));

            panel.add(new JLabel("Student Name:"));
            panel.add(editName);

            panel.add(new JLabel("USN:"));
            panel.add(editUSN);

            panel.add(new JLabel("Department:"));
            panel.add(editDept);

            panel.add(new JLabel("Semester:"));
            panel.add(editSem);

            while (true) {

                int result =
                        JOptionPane.showConfirmDialog(
                                parent,
                                panel,
                                "Edit Student Details",
                                JOptionPane.OK_CANCEL_OPTION,
                                JOptionPane.PLAIN_MESSAGE);

                if (result != JOptionPane.OK_OPTION) {
                    return;
                }

                String name = editName.getText().trim();

                String newUSN = editUSN.getText()
                        .trim().toUpperCase(Locale.ROOT);

                String department =
                        editDept.getSelectedItem().toString();

                String semester =
                        editSem.getSelectedItem().toString();

                String error = validateStudent(
                        name, newUSN,
                        department, semester);

                if (error != null) {

                    showError(parent, error);
                    continue;
                }

                // Check Duplicate USN

                boolean duplicate = false;

                for (int i = 0; i < records.size(); i++) {

                    if (i != index
                            && records.get(i)[1]
                                    .equalsIgnoreCase(newUSN)) {

                        duplicate = true;
                        break;
                    }
                }

                if (duplicate) {

                    showError(parent,
                            "This USN is already registered!");

                    continue;
                }

                // Update Student Record

                records.set(index, new String[]{
                    name, newUSN, department, semester
                });

                saveStudents(records);

                refreshTable(model);

                clearFields();

                showSuccess(parent,
                        "Student Details Updated Successfully!");

                return;
            }

        } catch (IOException e) {

            showError(parent,
                    "Unable to update student details!"
                    + "\n" + e.getMessage());
        }
    }

    // ==========================================
    // DELETE STUDENT DETAILS
    // ==========================================

    private void deleteStudent(
            Component parent,
            String usn,
            DefaultTableModel model) {

        int confirm =
                JOptionPane.showConfirmDialog(
                        parent,
                        "Are you sure you want to delete"
                        + " this student?"
                        + "\n\nUSN: " + usn
                        + "\n\nThis action cannot be undone.",
                        "Confirm Delete",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            java.util.List<String[]> records =
                    readStudents();

            boolean removed = records.removeIf(
                    student ->
                            student[1].equalsIgnoreCase(usn));

            if (!removed) {

                showError(parent, "Student not found!");
                return;
            }

            saveStudents(records);

            refreshTable(model);

            clearFields();

            showSuccess(parent,
                    "Student Deleted Successfully!");

        } catch (IOException e) {

            showError(parent,
                    "Unable to delete student!"
                    + "\n" + e.getMessage());
        }
    }

    // ==========================================
    // ANIMATED RED ERROR SYMBOL
    // ==========================================

    private class AnimatedErrorIcon extends JPanel {

        private double scale = 1.0;
        private int frame = 0;

        AnimatedErrorIcon() {

            setPreferredSize(new Dimension(90, 90));
            setOpaque(false);
        }

        public void animate() {

            frame++;

            scale = 0.85
                    + 0.15 * Math.sin(frame * 0.20);

            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 =
                    (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            int size = (int) (76 * scale);

            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;

            // Red Circle

            g2.setColor(new Color(220, 38, 38));
            g2.fillOval(x, y, size, size);

            // White Exclamation Symbol

            g2.setColor(Color.WHITE);

            g2.setFont(new Font(
                    "Arial", Font.BOLD,
                    (int) (size * 0.80)));

            FontMetrics fm = g2.getFontMetrics();

            String symbol = "!";

            int textX =
                    (getWidth() - fm.stringWidth(symbol)) / 2;

            int textY =
                    (getHeight() - fm.getHeight()) / 2
                    + fm.getAscent();

            g2.drawString(symbol, textX, textY);

            g2.dispose();
        }
    }

    // ==========================================
    // DISPLAY ANIMATED ERROR DIALOG
    // ==========================================

    private void showError(
            Component parent, String message) {

        Window owner =
                SwingUtilities.getWindowAncestor(parent);

        if (parent instanceof Window) {
            owner = (Window) parent;
        }

        JDialog errorDialog = new JDialog(
                owner,
                "Error",
                Dialog.ModalityType.APPLICATION_MODAL);

        errorDialog.setDefaultCloseOperation(
                JDialog.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(
                new BorderLayout(15, 15));

        mainPanel.setBackground(Color.WHITE);

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        20, 20, 20, 20));

        AnimatedErrorIcon errorIcon =
                new AnimatedErrorIcon();

        mainPanel.add(errorIcon, BorderLayout.WEST);

        JPanel textPanel = new JPanel(
                new BorderLayout(5, 10));

        textPanel.setOpaque(false);

        JLabel title = new JLabel("Error!");

        title.setFont(
                new Font("Arial", Font.BOLD, 24));

        title.setForeground(
                new Color(220, 38, 38));

        JTextArea errorText = new JTextArea(message);

        errorText.setFont(
                new Font("Arial", Font.PLAIN, 14));

        errorText.setEditable(false);
        errorText.setFocusable(false);
        errorText.setLineWrap(true);
        errorText.setWrapStyleWord(true);
        errorText.setOpaque(false);
        errorText.setColumns(24);

        textPanel.add(title, BorderLayout.NORTH);
        textPanel.add(errorText, BorderLayout.CENTER);

        mainPanel.add(textPanel, BorderLayout.CENTER);

        JButton okButton = createButton(
                "OK", new Color(220, 38, 38));

        JPanel bottomPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT));

        bottomPanel.setOpaque(false);
        bottomPanel.add(okButton);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        errorDialog.add(mainPanel);

        // Animation Timer

        javax.swing.Timer timer =
                new javax.swing.Timer(
                        40, e -> errorIcon.animate());

        okButton.addActionListener(e -> {

            timer.stop();
            errorDialog.dispose();
        });

        errorDialog.addWindowListener(
                new WindowAdapter() {

            @Override
            public void windowClosed(WindowEvent e) {

                timer.stop();
            }
        });

        errorDialog.getRootPane()
                .setDefaultButton(okButton);

        errorDialog.pack();

        errorDialog.setSize(
                Math.max(460, errorDialog.getWidth()),
                Math.max(230, errorDialog.getHeight()));

        errorDialog.setLocationRelativeTo(parent);

        timer.start();

        try {

            errorDialog.setVisible(true);

        } finally {

            timer.stop();
        }
    }

    // ==========================================
    // SUCCESS MESSAGE
    // ==========================================

    private void showSuccess(
            Component parent, String message) {

        JOptionPane.showMessageDialog(
                parent,
                message,
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // ==========================================
    // CLEAR ALL FIELDS
    // ==========================================

    private void clearFields() {

        nameField.setText("");
        usnField.setText("");

        deptBox.setSelectedIndex(0);
        semBox.setSelectedIndex(0);

        nameField.requestFocus();
    }

    // ==========================================
    // MAIN METHOD
    // ==========================================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(
                StudentRegistration::new);
    }
}
 
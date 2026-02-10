
import javax.swing.*;
import java.awt.*;
import java.util.*;

/* =======================
   Grade Entry Class
   ======================= */
class GradeEntry {
    String subject;
    double grade;

    GradeEntry(String subject, double grade) {
        this.subject = subject;
        this.grade = grade;
    }

    String getGradeLetter() {
        if (grade >= 90) return "A";
        else if (grade >= 80) return "B";
        else if (grade >= 70) return "C";
        else if (grade >= 60) return "D";
        else return "F";
    }

    boolean isPass() {
        return grade >= 40;
    }
}

/* =======================
   Student Class
   ======================= */
class Student {
    String name;
    HashMap<String, GradeEntry> grades = new HashMap<>();

    Student(String name) {
        this.name = name;
    }

    void addOrUpdateGrade(String subject, double grade) {
        grades.put(subject, new GradeEntry(subject, grade));
    }

    double getAverage() {
        if (grades.isEmpty()) return 0;
        double total = 0;
        for (GradeEntry g : grades.values()) {
            total += g.grade;
        }
        return total / grades.size();
    }
}

/* =======================
   Main Application
   ======================= */
public class Stu_grd_sys extends JFrame {

    private HashMap<String, Student> studentMap = new HashMap<>();
    private JTextField nameField, subjectField, gradeField;
    private JTextArea displayArea;

    public Stu_grd_sys() {

        setTitle("Student Grade Tracker");
        setSize(650, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        /* -------- Input Fields -------- */
        nameField = new JTextField();
        subjectField = new JTextField();
        gradeField = new JTextField();

        JButton addBtn = new JButton("Add / Update Grade");
        JButton reportBtn = new JButton("Generate Report");
        JButton clearBtn = new JButton("Clear Screen");

        /* -------- Display Area -------- */
        displayArea = new JTextArea();
        displayArea.setEditable(false);
        displayArea.setFont(new Font("Consolas", Font.PLAIN, 13));

        JScrollPane scrollPane = new JScrollPane(displayArea);

        /* -------- Layout -------- */
        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Enter Student Details"));

        inputPanel.add(new JLabel("Student Name:"));
        inputPanel.add(nameField);

        inputPanel.add(new JLabel("Subject:"));
        inputPanel.add(subjectField);

        inputPanel.add(new JLabel("Grade (0–100):"));
        inputPanel.add(gradeField);

        inputPanel.add(addBtn);
        inputPanel.add(reportBtn);

        inputPanel.add(clearBtn);

        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        /* -------- Events -------- */
        addBtn.addActionListener(e -> addGrade());
        reportBtn.addActionListener(e -> generateReport());
        clearBtn.addActionListener(e -> displayArea.setText(""));
    }

    /* =======================
       Add or Update Grade
       ======================= */
    private void addGrade() {
        String name = nameField.getText().trim();
        String subject = subjectField.getText().trim();
        String gradeText = gradeField.getText().trim();

        if (name.isEmpty() || subject.isEmpty() || gradeText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required!");
            return;
        }

        try {
            double grade = Double.parseDouble(gradeText);

            if (grade < 0 || grade > 100) {
                JOptionPane.showMessageDialog(this, "Grade must be between 0 and 100");
                return;
            }

            Student student = studentMap.getOrDefault(name, new Student(name));
            student.addOrUpdateGrade(subject, grade);
            studentMap.put(name, student);

            displayArea.append(
                    "Saved → " + name + " | " + subject + " | " + grade + "\n"
            );

            nameField.setText("");
            subjectField.setText("");
            gradeField.setText("");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Grade must be numeric");
        }
    }

    /* =======================
       Generate Summary Report
       ======================= */
    private void generateReport() {

        if (studentMap.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No student data available");
            return;
        }

        StringBuilder report = new StringBuilder();
        report.append("STUDENT PERFORMANCE REPORT\n");
        report.append("====================================\n");

        double classTotal = 0;
        int gradeCount = 0;
        double highest = -1, lowest = 101;
        String highInfo = "", lowInfo = "";

        for (Student s : studentMap.values()) {
            report.append("\nStudent: ").append(s.name).append("\n");

            ArrayList<GradeEntry> gradeList = new ArrayList<>(s.grades.values());
            gradeList.sort((a, b) -> Double.compare(b.grade, a.grade));

            for (GradeEntry g : gradeList) {
                report.append(String.format(
                        "  %-10s : %6.2f  (%s)  [%s]\n",
                        g.subject,
                        g.grade,
                        g.getGradeLetter(),
                        g.isPass() ? "PASS" : "FAIL"
                ));

                classTotal += g.grade;
                gradeCount++;

                if (g.grade > highest) {
                    highest = g.grade;
                    highInfo = s.name + " - " + g.subject;
                }
                if (g.grade < lowest) {
                    lowest = g.grade;
                    lowInfo = s.name + " - " + g.subject;
                }
            }

            report.append("  Average: ")
                  .append(String.format("%.2f", s.getAverage()))
                  .append("\n");
        }

        report.append("\n====================================\n");
        report.append("Highest Score : ").append(highest).append(" (").append(highInfo).append(")\n");
        report.append("Lowest Score  : ").append(lowest).append(" (").append(lowInfo).append(")\n");
        report.append("Class Average : ")
              .append(String.format("%.2f", classTotal / gradeCount))
              .append("\n");

        displayArea.setText(report.toString());
    }

    /* =======================
       Main Method
       ======================= */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new Stu_grd_sys().setVisible(true)
        );
    }
}

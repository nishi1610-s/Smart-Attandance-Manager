import javax.swing.*;
import javax.swing.table.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.time.LocalDate;
import java.util.*;
import java.util.List;

public class SmartAttendanceSystem extends JFrame implements ActionListener {
    CardLayout card;
    JPanel mainPanel;
    JTextField userField, nameField, rollField, usernameField, dateField;
    JPasswordField passField;
    JTable reportTable;
    DefaultTableModel tableModel;
    File studentFile = new File("students.txt");
    JComboBox<String> viewCombo;
    JLabel clockLabel;
    String loggedStudentUsername = "";

    public SmartAttendanceSystem() {
        setTitle("Smart Attendance Management System");
        setSize(1000, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        card = new CardLayout();
        mainPanel = new JPanel(card);

        mainPanel.add(loginPanel(), "Login");
        mainPanel.add(menuPanel(), "Menu");
        mainPanel.add(addStudentPanel(), "Add");
        mainPanel.add(markAttendancePanel(), "Mark");
        mainPanel.add(viewReportPanel(), "Report");
        mainPanel.add(studentDashboardPanel(), "Student");

        add(mainPanel);
        card.show(mainPanel, "Login");
        setVisible(true);

        // Create students.txt if not exists
        try {
            if (!studentFile.exists()) {
                try (PrintWriter pw = new PrintWriter(new FileWriter(studentFile))) {
                    pw.println("101,John,student1");
                    pw.println("102,Alice,student2");
                    pw.println("103,Ravi,student3");
                }
            }
        } catch (IOException ignored) {}
    }

    // ================= LOGIN PANEL =================
    JPanel loginPanel() {
        JPanel p = new GradientPanel();
        p.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel title = new JLabel("🔐 Smart Attendance Login");
        title.setFont(new Font("Poppins", Font.BOLD, 26));
        title.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        p.add(title, gbc);

        gbc.gridwidth = 1;
        userField = new JTextField(18);
        passField = new JPasswordField(18);
        JButton facultyLogin = createStyledButton("Faculty Login");
        JButton studentLogin = createStyledButton("Student Login");
        JButton reset = createStyledButton("Reset");
        JLabel msg = new JLabel("");
        msg.setForeground(Color.YELLOW);

        gbc.gridx = 0; gbc.gridy = 1; p.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; p.add(userField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; p.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; p.add(passField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        JPanel btnPanel = new JPanel();
        btnPanel.setOpaque(false);
        btnPanel.add(facultyLogin);
        btnPanel.add(studentLogin);
        btnPanel.add(reset);
        p.add(btnPanel, gbc);
        gbc.gridy = 4; p.add(msg, gbc);

        facultyLogin.addActionListener(e -> {
            if (userField.getText().equals("nishant") &&
                String.valueOf(passField.getPassword()).equals("123456789")) {
                card.show(mainPanel, "Menu");
                msg.setText("");
            } else msg.setText("❌ Invalid Faculty credentials!");
        });

        studentLogin.addActionListener(e -> {
            String username = userField.getText().trim();
            String password = new String(passField.getPassword()).trim();
            if (password.equals("niet@123") && checkStudentUsername(username)) {
                loggedStudentUsername = username;
                loadStudentDashboard(username);
                card.show(mainPanel, "Student");
                msg.setText("");
            } else msg.setText("❌ Invalid Student credentials!");
        });

        reset.addActionListener(e -> {
            userField.setText("");
            passField.setText("");
            msg.setText("");
        });

        return p;
    }

    boolean checkStudentUsername(String username) {
        try (Scanner sc = new Scanner(studentFile)) {
            while (sc.hasNextLine()) {
                String[] s = sc.nextLine().split(",");
                if (s.length >= 3 && s[2].equalsIgnoreCase(username)) return true;
            }
        } catch (Exception ignored) {}
        return false;
    }

    // ================= FACULTY MENU =================
    JPanel menuPanel() {
        JPanel p = new GradientPanel();
        p.setLayout(new BorderLayout(20, 20));

        JLabel title = new JLabel("🎓 Faculty Dashboard", JLabel.CENTER);
        title.setFont(new Font("Poppins", Font.BOLD, 30));
        title.setForeground(Color.WHITE);
        p.add(title, BorderLayout.NORTH);

        clockLabel = new JLabel("", JLabel.CENTER);
        clockLabel.setFont(new Font("Consolas", Font.BOLD, 18));
        clockLabel.setForeground(Color.WHITE);
        p.add(clockLabel, BorderLayout.SOUTH);

        JPanel center = new JPanel(new GridLayout(4, 1, 25, 25));
        center.setOpaque(false);
        center.setBorder(BorderFactory.createEmptyBorder(50, 250, 50, 250));

        JButton add = createStyledButton("➕ Add Student");
        JButton mark = createStyledButton("🕒 Mark Attendance");
        JButton view = createStyledButton("📄 View Attendance Report");
        JButton exit = createStyledButton("🚪 Logout");

        for (JButton b : new JButton[]{add, mark, view, exit}) {
            center.add(b);
            b.addActionListener(this);
        }
        p.add(center, BorderLayout.CENTER);

        new javax.swing.Timer(1000, e -> clockLabel.setText("⏰ " + java.time.LocalTime.now().withNano(0))).start();
        return p;
    }

    // ================= ADD STUDENT =================
    JPanel addStudentPanel() {
        JPanel p = makeFormPanel("➕ Add New Student");
        nameField = new JTextField(15);
        rollField = new JTextField(15);
        usernameField = new JTextField(15);
        JButton submit = createStyledButton("Submit");
        JButton back = createStyledButton("Back");

        p.add(makeRow("Student Name:", nameField));
        p.add(makeRow("Roll No:", rollField));
        p.add(makeRow("Username:", usernameField));
        JPanel btns = new JPanel(); btns.setOpaque(false);
        btns.add(submit); btns.add(back);
        p.add(btns);

        submit.addActionListener(e -> addStudent());
        back.addActionListener(e -> card.show(mainPanel, "Menu"));
        return wrapWithGradient(p);
    }

    void addStudent() {
        try {
            if (!studentFile.exists()) studentFile.createNewFile();
            String name = nameField.getText().trim();
            String roll = rollField.getText().trim();
            String username = usernameField.getText().trim();

            if (name.isEmpty() || roll.isEmpty() || username.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Fill all fields!");
                return;
            }

            try (Scanner sc = new Scanner(studentFile)) {
                while (sc.hasNextLine()) {
                    String[] s = sc.nextLine().split(",");
                    if (s[0].equalsIgnoreCase(roll) || (s.length >= 3 && s[2].equalsIgnoreCase(username))) {
                        JOptionPane.showMessageDialog(this, "Roll or Username already exists!");
                        return;
                    }
                }
            }

            try (FileWriter fw = new FileWriter(studentFile, true)) {
                fw.write(roll + "," + name + "," + username + "\n");
            }
            JOptionPane.showMessageDialog(this, "Student added successfully!");
            nameField.setText(""); rollField.setText(""); usernameField.setText("");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    // ================= MARK ATTENDANCE =================
    JPanel markAttendancePanel() {
        JPanel p = makeFormPanel("🕒 Mark Attendance");
        dateField = new JTextField(LocalDate.now().toString(), 12);
        JButton load = createStyledButton("Load Students");
        JButton save = createStyledButton("Save");
        JButton back = createStyledButton("Back");
        JPanel studentPanel = new JPanel();
        studentPanel.setLayout(new BoxLayout(studentPanel, BoxLayout.Y_AXIS));
        JScrollPane scroll = new JScrollPane(studentPanel);

        p.add(makeRow("Date (yyyy-MM-dd):", dateField));
        p.add(load);
        p.add(scroll);
        JPanel btns = new JPanel(); btns.setOpaque(false);
        btns.add(save); btns.add(back);
        p.add(btns);

        load.addActionListener(e -> loadStudents(studentPanel));
        save.addActionListener(e -> saveAttendance(studentPanel));
        back.addActionListener(e -> card.show(mainPanel, "Menu"));

        return wrapWithGradient(p);
    }

    void loadStudents(JPanel panel) {
        panel.removeAll();
        String date = dateField.getText().trim();
        if (date.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a date first!");
            return;
        }

        File attendanceFile = new File("attendance_" + date + ".txt");
        Map<String, Boolean> previous = new HashMap<>();
        if (attendanceFile.exists()) {
            try (Scanner sc = new Scanner(attendanceFile)) {
                while (sc.hasNextLine()) {
                    String[] s = sc.nextLine().split(",");
                    if (s.length >= 2) previous.put(s[0], Boolean.parseBoolean(s[1]));
                }
            } catch (Exception ignored) {}
        }

        try (Scanner sc = new Scanner(studentFile)) {
            while (sc.hasNextLine()) {
                String[] s = sc.nextLine().split(",");
                if (s.length < 2) continue;
                JCheckBox cb = new JCheckBox(s[0] + " - " + s[1]);
                cb.setFont(new Font("Segoe UI", Font.PLAIN, 16));
                cb.setOpaque(false);
                cb.setSelected(previous.getOrDefault(s[0], false));
                panel.add(cb);
            }
        } catch (Exception ex) {
            panel.add(new JLabel("No students found."));
        }
        panel.revalidate();
        panel.repaint();
    }

    void saveAttendance(JPanel panel) {
        String date = dateField.getText().trim();
        if (date.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a date first!");
            return;
        }
        try (FileWriter fw = new FileWriter("attendance_" + date + ".txt")) {
            for (Component c : panel.getComponents()) {
                if (c instanceof JCheckBox cb) {
                    String roll = cb.getText().split(" - ")[0];
                    fw.write(roll + "," + cb.isSelected() + "\n");
                }
            }
            JOptionPane.showMessageDialog(this, "Attendance saved for " + date);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // ================= VIEW REPORT =================
    JPanel viewReportPanel() {
        JPanel p = makeFormPanel("📄 View Attendance Report");
        viewCombo = new JComboBox<>();
        JButton load = createStyledButton("Load Attendance");
        JButton percent = createStyledButton("Filter by %");
        JButton back = createStyledButton("Back");

        JPanel top = new JPanel(); top.setOpaque(false);
        top.add(new JLabel("Select Date:")); top.add(viewCombo);
        top.add(load); top.add(percent);

        tableModel = new DefaultTableModel(new String[]{"Roll", "Name", "Status"}, 0);
        reportTable = new JTable(tableModel);
        reportTable.setRowHeight(26);
        JScrollPane scroll = new JScrollPane(reportTable);

        JPanel btns = new JPanel(); btns.setOpaque(false);
        btns.add(back);

        p.add(top); p.add(scroll); p.add(btns);

        load.addActionListener(e -> loadReport());
        percent.addActionListener(e -> showPercentageReport());
        back.addActionListener(e -> card.show(mainPanel, "Menu"));
        updateCombo();
        return wrapWithGradient(p);
    }

    void updateCombo() {
        viewCombo.removeAllItems();
        File[] files = new File(".").listFiles(f -> f.getName().startsWith("attendance_") && f.getName().endsWith(".txt"));
        if (files != null) {
            Arrays.sort(files, Comparator.comparing(File::getName));
            for (File f : files)
                viewCombo.addItem(f.getName().replace("attendance_", "").replace(".txt", ""));
        }
    }

    void loadReport() {
        tableModel.setRowCount(0);
        String date = (String) viewCombo.getSelectedItem();
        if (date == null) return;
        File file = new File("attendance_" + date + ".txt");
        if (!file.exists()) {
            JOptionPane.showMessageDialog(this, "No data found for this date.");
            return;
        }

        Map<String, String> map = new HashMap<>();
        try (Scanner sc = new Scanner(file)) {
            while (sc.hasNextLine()) {
                String[] s = sc.nextLine().split(",");
                if (s.length >= 2) map.put(s[0], s[1]);
            }
        } catch (Exception ignored) {}

        try (Scanner sc = new Scanner(studentFile)) {
            while (sc.hasNextLine()) {
                String[] s = sc.nextLine().split(",");
                if (s.length < 2) continue;
                String status = map.getOrDefault(s[0], "false");
                tableModel.addRow(new Object[]{s[0], s[1], status.equals("true") ? "Present ✅" : "Absent ❌"});
            }
        } catch (Exception ignored) {}
    }

    // ================= PERCENTAGE FILTER FIXED =================
// ================= SHOW PERCENTAGE REPORT (Enhanced) =================
void showPercentageReport() {
    Map<String, Integer> total = new HashMap<>();
    Map<String, Integer> present = new HashMap<>();
    File[] files = new File(".").listFiles(f -> f.getName().startsWith("attendance_") && f.getName().endsWith(".txt"));
    if (files == null || files.length == 0) {
        JOptionPane.showMessageDialog(this, "No attendance files found."); 
        return;
    }

    // Step 1️⃣ : Count attendance
    for (File f : files) {
        try (Scanner sc = new Scanner(f)) {
            while (sc.hasNextLine()) {
                String[] s = sc.nextLine().split(",");
                if (s.length >= 2) {
                    total.put(s[0], total.getOrDefault(s[0], 0) + 1);
                    if (Boolean.parseBoolean(s[1]))
                        present.put(s[0], present.getOrDefault(s[0], 0) + 1);
                }
            }
        } catch (IOException ignored) {}
    }

    // Step 2️⃣ : Show table for ALL students
    DefaultTableModel allModel = new DefaultTableModel(new String[]{"Roll", "Name", "Attendance %"}, 0);
    JTable allTable = new JTable(allModel);
    allTable.setRowHeight(26);

    try (Scanner sc = new Scanner(studentFile)) {
        while (sc.hasNextLine()) {
            String[] s = sc.nextLine().split(",");
            if (s.length < 2) continue;
            int tot = total.getOrDefault(s[0], 0);
            int pres = present.getOrDefault(s[0], 0);
            double perc = tot == 0 ? 0 : pres * 100.0 / tot;
            allModel.addRow(new Object[]{s[0], s[1], String.format("%.2f%%", perc)});
        }
    } catch (IOException ignored) {}

    JScrollPane allScroll = new JScrollPane(allTable);
    allScroll.setPreferredSize(new Dimension(500, 300));
    JOptionPane.showMessageDialog(this, allScroll, "📊 Attendance Percentage of All Students", JOptionPane.INFORMATION_MESSAGE);

    // Step 3️⃣ : Ask for threshold
    String input = JOptionPane.showInputDialog(this, "Enter attendance % threshold (e.g. 75):", "Filter by %", JOptionPane.QUESTION_MESSAGE);
    double threshold = 0;
    if (input != null && !input.isEmpty()) {
        try { threshold = Double.parseDouble(input.trim()); } catch (Exception ignored) {}
    }

    // Step 4️⃣ : Filter students below threshold
    DefaultTableModel model = new DefaultTableModel(new String[]{"Roll", "Name", "Attendance %"}, 0);
    JTable t = new JTable(model);
    t.setRowHeight(26);

    try (Scanner sc = new Scanner(studentFile)) {
        while (sc.hasNextLine()) {
            String[] s = sc.nextLine().split(",");
            if (s.length < 2) continue;
            int tot = total.getOrDefault(s[0], 0);
            int pres = present.getOrDefault(s[0], 0);
            double perc = tot == 0 ? 0 : pres * 100.0 / tot;
            if (threshold > 0 && perc < threshold)
                model.addRow(new Object[]{s[0], s[1], String.format("%.2f%%", perc)});
        }
    } catch (IOException ignored) {}

    JScrollPane sp = new JScrollPane(t);
    sp.setPreferredSize(new Dimension(500, 300));
    JOptionPane.showMessageDialog(this, sp, "⚠️ Students Below " + threshold + "% Attendance", JOptionPane.INFORMATION_MESSAGE);
}


    // ================= STUDENT DASHBOARD =================
JPanel studentDashboardPanel() {
    JPanel p = new GradientPanel();
    p.setLayout(new BorderLayout(20, 20));

    // 🌟 Title Section
    JLabel title = new JLabel("📊 Student Dashboard", JLabel.CENTER);
    title.setFont(new Font("Poppins", Font.BOLD, 36));
    title.setForeground(Color.WHITE);
    title.setBorder(BorderFactory.createEmptyBorder(30, 0, 10, 0));
    p.add(title, BorderLayout.NORTH);

    // 🌈 Card Panel (glass style)
    JPanel cardPanel = new JPanel(new BorderLayout());
    cardPanel.setOpaque(true);
    cardPanel.setBackground(new Color(255, 255, 255, 200)); // semi-transparent white
    cardPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 255, 255, 200), 2),
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
    ));

    JTextPane area = new JTextPane();
    area.setEditable(false);
    area.setFont(new Font("Segoe UI", Font.PLAIN, 18));
    area.setForeground(new Color(30, 30, 30));
    area.setOpaque(false);

    JScrollPane scroll = new JScrollPane(area);
    scroll.setOpaque(false);
    scroll.getViewport().setOpaque(false);
    scroll.setBorder(BorderFactory.createEmptyBorder());
    cardPanel.add(scroll, BorderLayout.CENTER);

    // ✅ FIXED: Corrected CardLayout reference
    JButton back = createStyledButton("🚪 Logout");
    back.setFont(new Font("Poppins", Font.BOLD, 16));
    back.setBackground(new Color(240, 240, 240, 230));
    back.addActionListener(e -> card.show(mainPanel, "Login"));
    cardPanel.add(back, BorderLayout.SOUTH);

    p.add(cardPanel, BorderLayout.CENTER);
    p.putClientProperty("area", area);
    return p;
}

void loadStudentDashboard(String username) {
    JPanel panel = (JPanel) mainPanel.getComponent(5);
    JTextPane area = (JTextPane) panel.getClientProperty("area");

    StyledDocument doc = area.getStyledDocument();
    area.setText("");
    area.setContentType("text/html"); // Use HTML for colorful text

    String roll = "", name = "";
    try (Scanner sc = new Scanner(studentFile)) {
        while (sc.hasNextLine()) {
            String[] s = sc.nextLine().split(",");
            if (s.length >= 3 && s[2].equalsIgnoreCase(username)) {
                roll = s[0];
                name = s[1];
                break;
            }
        }
    } catch (Exception ignored) {}

    // Collect attendance data (date-wise)
    File[] files = new File(".").listFiles(f -> f.getName().startsWith("attendance_") && f.getName().endsWith(".txt"));
    int total = 0, present = 0;
    StringBuilder dateWise = new StringBuilder("<html><body style='font-family:Segoe UI; font-size:16px;'>");

    if (files != null && files.length > 0) {
        Arrays.sort(files, Comparator.comparing(File::getName));
        for (File f : files) {
            String date = f.getName().replace("attendance_", "").replace(".txt", "");
            try (Scanner sc = new Scanner(f)) {
                while (sc.hasNextLine()) {
                    String[] s = sc.nextLine().split(",");
                    if (s.length >= 2 && s[0].equals(roll)) {
                        total++;
                        boolean status = Boolean.parseBoolean(s[1]);
                        if (status) present++;
                        dateWise.append("<b>").append(date).append("</b>")
                                .append("  ➜  ")
                                .append(status
                                        ? "<span style='color:green;'>✅ Present</span>"
                                        : "<span style='color:red;'>❌ Absent</span>")
                                .append("<br>");
                    }
                }
            } catch (Exception ignored) {}
        }
    }

    double percent = total == 0 ? 0 : (present * 100.0 / total);
    String remark = percent >= 75 ? "<span style='color:green;'>Excellent Attendance 👏</span>" :
                    percent >= 50 ? "<span style='color:orange;'>Average Attendance 😐</span>" :
                    "<span style='color:red;'>Poor Attendance ⚠️ Please Attend Regularly</span>";

    // Create formatted summary
    String summary = "<h2 style='text-align:center;'>🎓 Welcome, " + name + " (" + roll + ")</h2>"
            + "<hr>"
            + "<p><b>Total Classes Held:</b> " + total + "<br>"
            + "<b>Classes Attended:</b> " + present + "<br>"
            + "<b>Attendance Percentage:</b> " + String.format("%.2f%%", percent) + "<br>"
            + "<b>Remarks:</b> " + remark + "</p><br>"
            + "<h2>📅 Date-wise Attendance:</h2><p>"
            + (dateWise.length() > 0 ? dateWise.toString() : "No attendance records found.")
            + "</p></body></html>";

    area.setText(summary);
}



    // ================= UTILITIES =================
    JButton createStyledButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Poppins", Font.BOLD, 16));
        b.setBackground(new Color(255, 255, 255, 230));
        b.setForeground(new Color(20, 20, 60));
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) { b.setBackground(new Color(210, 230, 255)); }
            public void mouseExited(java.awt.event.MouseEvent evt) { b.setBackground(new Color(255, 255, 255, 230)); }
        });
        return b;
    }

    JPanel makeFormPanel(String titleText) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel title = new JLabel(titleText, JLabel.CENTER);
        title.setFont(new Font("Poppins", Font.BOLD, 26));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setForeground(Color.WHITE);
        p.add(title);
        p.add(Box.createVerticalStrut(20));
        return p;
    }

    JPanel makeRow(String label, JComponent field) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER));
        row.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(new Font("Poppins", Font.PLAIN, 16));
        l.setForeground(Color.WHITE);
        row.add(l);
        row.add(field);
        return row;
    }

    JPanel wrapWithGradient(JPanel inner) {
        JPanel outer = new GradientPanel();
        outer.setLayout(new GridBagLayout());
        outer.add(inner);
        return outer;
    }

    static class GradientPanel extends JPanel {
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            GradientPaint gp = new GradientPaint(0, 0, new Color(86, 180, 211),
                    getWidth(), getHeight(), new Color(52, 143, 80));
            g2.setPaint(gp);
            g2.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();
        if (cmd.contains("Add")) card.show(mainPanel, "Add");
        else if (cmd.contains("Mark")) card.show(mainPanel, "Mark");
        else if (cmd.contains("View")) { updateCombo(); card.show(mainPanel, "Report"); }
        else if (cmd.contains("Logout")) card.show(mainPanel, "Login");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SmartAttendanceSystem::new);
    }
}

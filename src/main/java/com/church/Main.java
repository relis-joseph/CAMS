/*
package com.church;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.swing.*;
import java.awt.*;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.*;

public class Main {

    static ArrayList<Member> members = new ArrayList<>();
    static ArrayList<Event> events = new ArrayList<>();
    static JsonNode bibleData;
    static JPanel contentPanel;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> createUI());
    }

    public static void createUI() {
        loadSampleData(); // <-- ADD THIS FIRST

        JFrame frame = new JFrame("Church Management System");
        frame.setSize(900, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        JPanel jpanel = new JPanel();

        String[] options = {"Song", "French", "English", "Spanish"};
        JComboBox<String> dropdown = new JComboBox<>(options);

        JButton membersBtn = new JButton("Members");
        JButton eventsBtn = new JButton("Events");
        JButton attendanceBtn = new JButton("Attendance");
        JButton monthlyBtn = new JButton("Monthly Attendance");
        JButton weeklyBtn = new JButton("Weekly Attendance");

        jpanel.add(dropdown);
        jpanel.add(membersBtn);
        jpanel.add(weeklyBtn);
        jpanel.add(eventsBtn);

        JPanel jpanel1 = new JPanel();
        JLabel welcome = new JLabel("Welcome to Church System", SwingConstants.CENTER);
        welcome.setFont(new Font("Arial", Font.BOLD, 18));

        jpanel1.add(welcome, BorderLayout.CENTER);

        dropdown.addActionListener(e -> {
            String selected = (String) dropdown.getSelectedItem();

            if (selected.equals("French.")) {
                loadBible("/francais.json");
                showBible();
            } else if (selected.equals("Spanish")) {
                loadBible("/espagnol.json");
                showBible();
            } else if (selected.equals("English")) {
                loadBible("/english.json");
                showBible();
            } else if (selected.equals("Song")) {
                loadBible("/song.json");
                showBible();
            }
        });
        monthlyBtn.addActionListener(e -> showMonthlyAttendance());
        membersBtn.addActionListener(e -> showMembers());
        eventsBtn.addActionListener(e -> showEvents());
        attendanceBtn.addActionListener(e -> showAttendance());
        weeklyBtn.addActionListener(e -> showWeeklyAttendance());

        contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.add(jpanel);
        contentPanel.add(jpanel1);

        frame.add(contentPanel, BorderLayout.CENTER);
        frame.setVisible(true);
    }

    static void showMembers() {
        contentPanel.removeAll();

        JTextArea area = new JTextArea();
        area.setFont(new Font("Monospaced", Font.PLAIN, 14));

        StringBuilder text = new StringBuilder("=== MEMBERS ===\n\n");

        if (members.isEmpty()) {
            text.append("No members found");
        } else {
            for (Member m : members) {
                text.append(m.getName())
                        .append(" - ")
                        .append(m.getEmail())
                        .append("\n");
            }
        }

        area.setText(text.toString());
        contentPanel.add(new JScrollPane(area));

        refresh();
    }
    static void showEvents() {
        contentPanel.removeAll();

        JTextArea area = new JTextArea();
        area.setFont(new Font("Monospaced", Font.PLAIN, 14));

        StringBuilder text = new StringBuilder("=== EVENTS ===\n\n");

        if (events.isEmpty()) {
            text.append("No events found");
        } else {
            for (Event e : events) {
                text.append(e.getName())
                        .append(" - ")
                        .append(e.getDate())
                        .append("\n");
            }
        }

        area.setText(text.toString());
        contentPanel.add(new JScrollPane(area));

        refresh();
    }

    static void showAttendance() {
        contentPanel.removeAll();

        JTextArea area = new JTextArea();
        area.setFont(new Font("Monospaced", Font.PLAIN, 14));

        StringBuilder text = new StringBuilder("=== ATTENDANCE ===\n\n");

        for (Event e : events) {
            text.append("Event: ").append(e.getName()).append("\n");

            if (e.getAttendees().isEmpty()) {
                text.append("  No attendees\n");
            } else {
                for (Member m : e.getAttendees()) {
                    text.append("  - ").append(m.getName()).append("\n");
                }
            }
            text.append("\n");
        }

        area.setText(text.toString());
        contentPanel.add(new JScrollPane(area));

        refresh();
    }

    static void showBible() {
        contentPanel.removeAll();
        contentPanel.setLayout(new BorderLayout());

        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));

        JsonNode books = bibleData.get("books");

        Iterator<String> bookNames = books.fieldNames();

        while (bookNames.hasNext()) {
            String bookName = bookNames.next();

            JButton bookBtn = new JButton(bookName);
            bookBtn.setAlignmentX(Component.LEFT_ALIGNMENT);

            bookBtn.addActionListener(e -> showChapter(bookName));

            listPanel.add(bookBtn);
        }

        contentPanel.add(new JScrollPane(listPanel), BorderLayout.CENTER);
        refresh();
    }

    static void showChapter(String bookName) {
        contentPanel.removeAll();
        contentPanel.setLayout(new BorderLayout());

        JTextArea area = new JTextArea();
        area.setFont(new Font("Serif", Font.PLAIN, 16));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);

        try {
            JsonNode chapter = bibleData.get("books")
                    .get(bookName)
                    .get(0); // first chapter

            StringBuilder text = new StringBuilder("📖 " + bookName + " 1\n\n");

            for (int i = 0; i < chapter.size(); i++) {
                text.append(i + 1)
                        .append(". ")
                        .append(chapter.get(i).asText())
                        .append("\n\n");
            }

            area.setText(text.toString());

        } catch (Exception e) {
            area.setText("Error loading chapter");
        }

        // 🔙 BACK button
        JButton back = new JButton("← Back");
        back.addActionListener(e -> showBible());

        contentPanel.add(back, BorderLayout.NORTH);
        contentPanel.add(new JScrollPane(area), BorderLayout.CENTER);

        refresh();
    }

    static void loadBible(String s) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            InputStream is = Main.class.getResourceAsStream(s);

            if (is == null) {
                System.out.println("❌ french.json NOT FOUND");
            } else {
                System.out.println("✅ french.json loaded");
                bibleData = mapper.readTree(is);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void refresh() {
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    static void showWeeklyAttendance() {

        contentPanel.removeAll();

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(members.size() + 1, 5, 0, 0)); // tighter spacing

        WeekFields weekFields = WeekFields.of(Locale.getDefault());

        int currentMonth = LocalDate.now().getMonthValue();
        int currentYear = LocalDate.now().getYear();

        // ===== HEADER =====
        panel.add(new JLabel("Member"));

        for (int i = 1; i <= 4; i++) {
            panel.add(new JLabel("Week " + i, SwingConstants.CENTER));
        }

        // ===== ROWS =====
        for (Member m : members) {

            panel.add(new JLabel(m.getName()));

            for (int week = 1; week <= 4; week++) {

                JButton btn = createRoundButton();
                btn.setFocusPainted(false);
                btn.setBorderPainted(false);
                btn.setContentAreaFilled(false);
                btn.setOpaque(false);

                // check if attended
                Event[] matchedEvent = new Event[1];
                boolean[] attended = {false};

                for (Event e : events) {
                    try {
                        LocalDate date = LocalDate.parse(e.getDate());

                        if (date.getMonthValue() == currentMonth &&
                                date.getYear() == currentYear) {

                            int w = date.get(weekFields.weekOfMonth());

                            if (w == week && e.getAttendees().contains(m)) {
                                attended[0] = true;
                                matchedEvent[0] = e;
                                break;
                            }
                        }
                    } catch (Exception ex) {
                        // ignore bad date
                    }
                }

                updateButtonStyle(btn, attended[0]);

                int finalWeek = week;
                btn.addActionListener(e -> {

                    boolean isNowAttending = btn.getBackground().equals(Color.BLUE);

                    if (isNowAttending) {
                        // REMOVE
                        int confirm = JOptionPane.showConfirmDialog(
                                null,
                                "Remove attendance for " + m.getName() + "?",
                                "Confirm Removal",
                                JOptionPane.YES_NO_OPTION
                        );

                        if (confirm == JOptionPane.YES_OPTION) {
                            btn.setBackground(Color.RED);

                            if (matchedEvent[0] != null) {
                                matchedEvent[0].getAttendees().remove(m);
                            }
                        }

                    } else {
                        // ADD
                        btn.setBackground(Color.BLUE);

                        Event event = findOrCreateWeeklyEvent(finalWeek);
                        event.addAttendee(m);
                    }
                });

                JPanel cell = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
                cell.setOpaque(false);
                cell.add(btn);

                panel.add(cell);            }
        }

        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        wrapper.add(panel);

        JScrollPane scroll = new JScrollPane(wrapper);
        scroll.setBorder(null);
        scroll.getViewport().setBorder(null);

        contentPanel.add(scroll, BorderLayout.CENTER);
        int rowHeight = 30; // 🔥 adjust this
        int totalRows = members.size() + 1;

        panel.setPreferredSize(new Dimension(400, totalRows * rowHeight));
        refresh();
    }
    private static JButton createRoundButton() {
        return new JButton() {

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                // draw circle
                g2.setColor(getBackground());
                g2.fillOval(0, 0, getWidth(), getHeight());

                g2.dispose();
            }

            @Override
            public Dimension getPreferredSize() {
                return new Dimension(18, 18); // 🔥 small like a dot
            }
        };
    }

    static void showMonthlyAttendance() {

        contentPanel.removeAll();

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(20, 3, 5, 5));

        WeekFields weekFields = WeekFields.of(Locale.getDefault());

        // Count attendance per week (current month only)
        Map<Integer, Integer> weekAttendance = new HashMap<>();

        int currentMonth = LocalDate.now().getMonthValue();
        int currentYear = LocalDate.now().getYear();

        for (Event e : events) {
            try {
                LocalDate date = LocalDate.parse(e.getDate());

                if (date.getMonthValue() == currentMonth &&
                        date.getYear() == currentYear) {

                    int week = date.get(weekFields.weekOfMonth());

                    weekAttendance.put(
                            week,
                            weekAttendance.getOrDefault(week, 0)
                                    + e.getAttendees().size()
                    );
                }

            } catch (Exception ex) {
                // ignore invalid date
            }
        }

        // Create 4 weekly buttons
        for (int i = 1; i <= 4; i++) {

            JButton weekBtn = new JButton("Week " + i);

            int count = weekAttendance.getOrDefault(i, 0);

            if (count > 0) {
                weekBtn.setBackground(Color.BLUE);
                weekBtn.setForeground(Color.WHITE);
            } else {
                weekBtn.setBackground(Color.RED);
                weekBtn.setForeground(Color.WHITE);
            }

            weekBtn.setOpaque(true);
            weekBtn.setBorderPainted(false);

            int weekIndex = i;

            weekBtn.addActionListener(e -> {
                JOptionPane.showMessageDialog(
                        null,
                        "Week " + weekIndex + " Attendance: " + weekAttendance.getOrDefault(weekIndex, 0)
                );
            });

            panel.add(weekBtn);
        }

        contentPanel.add(panel, BorderLayout.CENTER);
        refresh();
    }

    static void loadSampleData() {

        // ===== MEMBERS =====
        Member m1 = new Member("John Doe", "john@email.com");
        Member m2 = new Member("Mary Smith", "mary@email.com");
        Member m3 = new Member("Peter Johnson", "peter@email.com");

        members.add(m1);
        members.add(m2);
        members.add(m3);

        // ===== EVENTS (with real dates) =====
        Event e1 = new Event("Sunday Service", "2026-04-01");
        Event e2 = new Event("Bible Study", "2026-04-08");
        Event e3 = new Event("Youth Meeting", "2026-04-15");
        Event e4 = new Event("Prayer Night", "2026-04-22");

        events.add(e1);
        events.add(e2);
        events.add(e3);
        events.add(e4);

        // ===== ATTENDANCE (sample) =====
        e1.addAttendee(m1);
        e1.addAttendee(m2);

        e2.addAttendee(m2);
        e2.addAttendee(m3);

        e3.addAttendee(m1);

        e4.addAttendee(m1);
        e4.addAttendee(m2);
        e4.addAttendee(m3);
    }

    static void updateButtonStyle(JButton btn, boolean attended) {

        if (attended) {
            btn.setBackground(Color.BLUE);
            btn.setText("");
        } else {
            btn.setBackground(Color.RED);
            btn.setText("");
        }

        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
    }

    static Event findOrCreateWeeklyEvent(int week) {

        WeekFields weekFields = WeekFields.of(Locale.getDefault());

        int currentMonth = LocalDate.now().getMonthValue();
        int currentYear = LocalDate.now().getYear();

        for (Event e : events) {
            try {
                LocalDate date = LocalDate.parse(e.getDate());

                if (date.getMonthValue() == currentMonth &&
                        date.getYear() == currentYear &&
                        date.get(weekFields.weekOfMonth()) == week) {

                    return e;
                }

            } catch (Exception ignored) {}
        }

        LocalDate date = LocalDate.of(currentYear, currentMonth, 1)
                .plusWeeks(week - 1);

        Event newEvent = new Event("Week " + week, date.toString());
        events.add(newEvent);

        return newEvent;
    }
}*/

package com.church;

import com.fasterxml.jackson.databind.JsonNode;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

import javax.swing.*;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.*;
import java.time.*;
import java.time.temporal.WeekFields;
import java.util.*;
import java.util.List;
import java.util.regex.Pattern;

public class ContentPanel extends JPanel {
    private String currentBook;
    private int currentChapterIndex = 0;
    private boolean sonng = false;
    private Map<Integer, String> mp3Map = new HashMap<>();
    private MediaPlayer player;
    private boolean isPlaying = false;
    private boolean mediaplayersong = false;
    private JButton playBtn;
    private JSlider seekBar;
    private Timer seekTimer;

    public ContentPanel(ChurchService church, BibleService bible) {
        setLayout(new BorderLayout());
        showWelcome();
    }

    //Welcome panel
    private boolean showWelcome() {
        removeAll();

        JLabel label = new JLabel("Welcome to Church System", SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 18));

        add(label, BorderLayout.CENTER);
        refresh();
        return false;
    }

    //Book panel
    public boolean showBible(BibleService bible, String selected) {

        removeAll();
        setLayout(new BorderLayout());
        JPanel topPanel = new JPanel(new BorderLayout());

        JTextField searchField = new JTextField();
        JButton searchBtn = new JButton("Search Verses");

        topPanel.add(searchField, BorderLayout.CENTER);
        topPanel.add(searchBtn, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setAlignmentX(Component.CENTER_ALIGNMENT);

        var books = bible.getBooks();
        Iterator<String> it = books.fieldNames();

        while (it.hasNext()) {
            String book = it.next();

            JLabel label = new JLabel(book);
            label.setForeground(Color.BLUE);
            label.setFont(new Font("Arial", Font.PLAIN, 20));
            label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            label.setAlignmentX(Component.CENTER_ALIGNMENT);

            label.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    showChapters(bible, book, selected);
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    label.setForeground(Color.RED);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    label.setForeground(Color.BLUE);
                }
            });

            panel.add(label);
            panel.add(Box.createVerticalStrut(5));
        }

        JScrollPane scrollPane = new JScrollPane(panel);
        add(scrollPane, BorderLayout.CENTER);

        refresh();

        if ("Song".equals(selected)) {
            sonng = true;
        }

        searchBtn.addActionListener(e -> {

            String query = searchField.getText().toLowerCase().trim();
            if (query.isEmpty()) return;

            JPanel resultPanel = new JPanel();
            resultPanel.setLayout(new BoxLayout(resultPanel, BoxLayout.Y_AXIS));

            Iterator<String> bookIt = books.fieldNames();

            int found = 0;

            while (bookIt.hasNext()) {

                String book = bookIt.next();
                JsonNode chapters = books.get(book);

                if (chapters == null || !chapters.isArray()) continue;

                for (int c = 0; c < chapters.size(); c++) {

                    JsonNode chapter = chapters.get(c);

                    if (chapter == null || !chapter.isArray()) continue;

                    for (int v = 0; v < chapter.size(); v++) {

                        String verseText = chapter.get(v).asText();

                        if (verseText != null &&
                                verseText.toLowerCase().contains(query)) {

                            JLabel result = new JLabel(
                                    book + " " + (c + 1) + ":" + (v + 1) + " - " + verseText
                            );

                            result.setFont(new Font("Arial", Font.PLAIN, 14));
                            result.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

                            int finalC = c;
                            result.addMouseListener(new MouseAdapter() {
                                @Override
                                public void mouseClicked(MouseEvent e) {

                                    currentBook = book;
                                    currentChapterIndex = finalC;

                                    renderChapter(bible, selected);
                                }

                                @Override
                                public void mouseEntered(MouseEvent e) {
                                    result.setForeground(Color.BLUE);
                                }

                                @Override
                                public void mouseExited(MouseEvent e) {
                                    result.setForeground(Color.BLACK);
                                }
                            });

                            resultPanel.add(result);
                            resultPanel.add(Box.createVerticalStrut(5));

                            found++;
                        }
                    }
                }
            }

            if (found == 0) {
                resultPanel.add(new JLabel("No results found"));
            }

            JScrollPane resultsScroll = new JScrollPane(resultPanel);

            remove(scrollPane);
            add(resultsScroll, BorderLayout.CENTER);

            revalidate();
            repaint();
        });
        return false;
    }

    //Chapter panel
    private boolean showChapters(BibleService bible, String book, String selected) {

        removeAll();
        setLayout(new BorderLayout());

        JsonNode chapters = bible.getBooks().get(book);
        int totalChapters = chapters.size();

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(0, 5, 10, 10)); // 5 columns, uniform grid

        for (int i = 0; i < totalChapters; i++) {

            int chapterIndex = i;

            JLabel label = new JLabel("Ch " + (i + 1), SwingConstants.CENTER);

            label.setPreferredSize(new Dimension(90, 90));
            label.setMinimumSize(new Dimension(90, 90));
            label.setMaximumSize(new Dimension(90, 90));

            label.setOpaque(true);
            label.setBackground(Color.LIGHT_GRAY);
            label.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));

            label.setFont(new Font("Arial", Font.BOLD, 14));
            label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            label.setVerticalAlignment(SwingConstants.CENTER);

            label.addMouseListener(new MouseAdapter() {

                @Override
                public void mouseClicked(MouseEvent e) {
                    currentBook = book;
                    currentChapterIndex = chapterIndex;
                    renderChapter(bible, selected);
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    label.setBackground(Color.YELLOW);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    label.setBackground(Color.LIGHT_GRAY);
                }
            });

            panel.add(label);
        }

        JScrollPane scroll = new JScrollPane(panel);
        add(scroll, BorderLayout.CENTER);

        refresh();
        return false;
    }

    //Verse
    private boolean renderChapter(BibleService bible, String selected) {
        mediaplayersong = false;
        loadMp3Links();
        removeAll();
        setLayout(new BorderLayout());

        JsonNode chapters = bible.getBooks().get(currentBook);
        JsonNode chapter = chapters.get(currentChapterIndex);

        JTextPane area = new JTextPane();
        area.setEditable(false);

        // ================= BUILD TEXT =================
        StringBuilder text = new StringBuilder();

        text.append(currentBook)
                .append(" ")
                .append(currentChapterIndex + 1)
                .append("\n");

        for (int i = 0; i < chapter.size(); i++) {
            if (!selected.equals("Song")) {
                text.append(i + 1).append(". ");
            }
            text.append(chapter.get(i).asText()).append("\n");
        }

        area.setText(text.toString());

        JScrollPane scroll = new JScrollPane(area);

        // ================= STYLE STATE =================
        final int[] fontSize = {16};
        final String[] fontFamily = {"Serif"};
        final java.awt.Color[] textColor = {java.awt.Color.BLACK};
        final java.awt.Color[] bgColor = {java.awt.Color.WHITE};
        final int[] align = {StyleConstants.ALIGN_LEFT};

        // ================= APPLY STYLE =================
        Runnable applyStyle = () -> {
            area.setFont(new Font(fontFamily[0], Font.PLAIN, fontSize[0]));
            area.setForeground(textColor[0]);
            area.setBackground(bgColor[0]);

            StyledDocument doc = area.getStyledDocument();
            SimpleAttributeSet attr = new SimpleAttributeSet();

            StyleConstants.setAlignment(attr, align[0]);
            doc.setParagraphAttributes(0, doc.getLength(), attr, false);
        };

        applyStyle.run();

        // ================= CONTROLS =================

        JButton zoomIn = new JButton("+");
        JButton zoomOut = new JButton("-");

        JButton leftBtn = new JButton("Left");
        JButton centerBtn = new JButton("Center");
        JButton rightBtn = new JButton("Right");

        JButton textColorBtn = new JButton("Text");
        JButton bgColorBtn = new JButton("BG");

        if (mediaplayersong){
        playBtn = new JButton("▶");

        seekBar = new JSlider(0, 100, 0);
        seekBar.setEnabled(false);
}
        // ================= FONT DROPDOWN (NEW) =================
        String[] fonts = GraphicsEnvironment
                .getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames();

        JComboBox<String> fontBox = new JComboBox<>(fonts);
        fontBox.setSelectedItem(fontFamily[0]);
        fontBox.setToolTipText("Select Font");

        fontBox.addActionListener(e -> {
            fontFamily[0] = (String) fontBox.getSelectedItem();
            applyStyle.run();
        });

        // ================= ALIGN =================
        leftBtn.addActionListener(e -> {
            align[0] = StyleConstants.ALIGN_LEFT;
            applyStyle.run();
        });

        centerBtn.addActionListener(e -> {
            align[0] = StyleConstants.ALIGN_CENTER;
            applyStyle.run();
        });

        rightBtn.addActionListener(e -> {
            align[0] = StyleConstants.ALIGN_RIGHT;
            applyStyle.run();
        });

        // ================= ZOOM =================
        zoomIn.addActionListener(e -> {
            fontSize[0] += 2;
            applyStyle.run();
        });

        zoomOut.addActionListener(e -> {
            fontSize[0] = Math.max(10, fontSize[0] - 2);
            applyStyle.run();
        });

        // ================= COLORS =================
        textColorBtn.addActionListener(e -> {
            java.awt.Color c = JColorChooser.showDialog(this, "Text Color", textColor[0]);
            if (c != null) {
                textColor[0] = c;
                applyStyle.run();
            }
        });

        bgColorBtn.addActionListener(e -> {
            java.awt.Color c = JColorChooser.showDialog(this, "Background", bgColor[0]);
            if (c != null) {
                bgColor[0] = c;
                applyStyle.run();
            }
        });

        if (mediaplayersong) {
            // ================= PLAY =================
            playBtn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    togglePlay(currentChapterIndex);
                }
            });

            seekBar.addChangeListener(e -> {
                if (player != null && seekBar.getValueIsAdjusting()) {
                    player.seek(Duration.seconds(seekBar.getValue()));
                }
            });
        }
        // ================= TOP TOOLBAR =================
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 5));

        top.add(zoomOut);
        top.add(zoomIn);

        top.add(leftBtn);
        top.add(centerBtn);
        top.add(rightBtn);

        top.add(new JLabel("Font:"));
        top.add(fontBox);

        top.add(textColorBtn);
        top.add(bgColorBtn);

        if (mediaplayersong) {
            top.add(playBtn);
            top.add(seekBar);
        }
        // ================= NAV =================
        JsonNode chaptersNode = bible.getBooks().get(currentBook);
        int totalChapters = chaptersNode.size();

        JButton prev = new JButton("← Back");
        JButton next = new JButton("Next →");

        prev.addActionListener(e -> {
            stopMedia();
            if (currentChapterIndex > 0) {
                currentChapterIndex--;
                renderChapter(bible, "");
            }
        });

        next.addActionListener(e -> {
            stopMedia();
            if (currentChapterIndex < totalChapters - 1) {
                currentChapterIndex++;
                renderChapter(bible, "");
            }
        });

        JPanel nav = new JPanel();
        nav.add(prev);
        nav.add(next);

        // ================= ADD =================
        add(top, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(nav, BorderLayout.SOUTH);

        revalidate();
        repaint();

        return false;
    }

    //Media stop
    private void stopMedia() {
        if (player != null) {
            player.stop();
            player.dispose();
            player = null;
        }
    }

    //Weekly attendance
    public boolean showWeekly(ChurchService church) {

        AttendanceDAO attendanceDAO = new AttendanceDAO();

        removeAll();
        setLayout(new BorderLayout());
        revalidate();
        repaint();

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(1, 2, 1, 2);
        gbc.fill = GridBagConstraints.NONE;

        Font font = new Font("Arial", Font.PLAIN, 12);

        int month = LocalDate.now().getMonthValue();
        int year = LocalDate.now().getYear();

        for (Member m : church.getMembers()) {
            m.getAttendance().clear(); // avoid duplicates
            m.getAttendance().addAll(
                    attendanceDAO.getAttendanceByMember(m.getId())
            );
        }

        gbc.gridy = 0;

        gbc.gridx = 0;
        panel.add(fixedLabel("Member", 140, font), gbc);

        for (int i = 1; i <= 4; i++) {
            gbc.gridx = i;
            panel.add(fixedLabel("Week " + i, 40, font), gbc);
        }

        int row = 1;

        for (Member m : church.getMembers()) {
            final Member member = m; // IMPORTANT FIX
            gbc.gridx = 0;
            gbc.gridy = row;
            panel.add(fixedLabel(m.getName(), 140, font), gbc);

            for (int week = 1; week <= 4; week++) {

                JButton btn = createRoundButton();

                btn.setPreferredSize(new Dimension(18, 18));
                btn.setMinimumSize(new Dimension(18, 18));
                btn.setMaximumSize(new Dimension(18, 18));

                btn.setFocusPainted(false);
                btn.setBorderPainted(false);
                btn.setContentAreaFilled(false);
                btn.setOpaque(false);

                String key = getWeekKey(week, month, year);

                int finalWeek = week;

                boolean attended = member.hasAttended(key);
                updateCircleStyle(btn, attended);

                btn.addActionListener(ev -> {

                    String k = getWeekKey(finalWeek, month, year);

                    if (member.hasAttended(k)) {

                        int confirm = JOptionPane.showConfirmDialog(
                                null,
                                "Remove attendance for " + member.getName() + "?",
                                "Confirm",
                                JOptionPane.YES_NO_OPTION
                        );

                        if (confirm == JOptionPane.YES_OPTION) {
                            member.removeAttendance(k);
                            attendanceDAO.deleteAttendance(member.getId(), k);
                        }

                    } else {
                        member.markPresent(k);
                        attendanceDAO.saveAttendance(member.getId(), k);
                    }

                    updateCircleStyle(btn, member.hasAttended(k));
                });

                gbc.gridx = week;
                gbc.gridy = row;
                panel.add(btn, gbc);
            }

            row++;
        }

        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        wrapper.add(panel);

        JScrollPane scroll = new JScrollPane(wrapper);
        scroll.setBorder(null);
        scroll.getViewport().setBorder(null);
        scroll.setPreferredSize(new Dimension(600, 400));

        add(scroll, BorderLayout.CENTER);

        refresh();
        return false;
    }

    //Fix dot
    private JLabel fixedLabel(String text, int width, Font font) {

        JLabel label = new JLabel(text);
        label.setFont(font);

        label.setPreferredSize(new Dimension(width, 20));
        label.setMinimumSize(new Dimension(width, 20));
        label.setMaximumSize(new Dimension(width, 20));

        label.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 2));
        label.setHorizontalAlignment(SwingConstants.LEFT);

        return label;
    }

    //Update attendance color
    private boolean updateCircleStyle(JButton btn, boolean attended) {

        if (attended) {
            btn.setBackground(Color.BLUE);
        } else {
            btn.setBackground(Color.RED);
        }

        btn.setOpaque(true);
        btn.setBorderPainted(false);
        return attended;
    }

    //Attendance button
    private JButton createRoundButton() {
        return new JButton() {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(getBackground());
                g2.fillOval(0, 0, getWidth(), getHeight());

                g2.dispose();
            }

            @Override
            public Dimension getPreferredSize() {
                return new Dimension(18, 18); // 🔵 FIXED SIZE DOT
            }
        };
    }

    //Refresh
    private boolean refresh() {
        revalidate();
        repaint();
        return false;
    }

    //Member panel
    public boolean showMemberManager(ChurchService church) {

        removeAll();
        setLayout(new BorderLayout());

        DefaultListModel<Member> model = new DefaultListModel<>();

        for (Member m : church.getMembers()) {
            model.addElement(m);
        }

        JList<Member> list = new JList<>(model);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(list);

        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();

        JButton loadCsvBtn = new JButton("Load CSV");
        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");

        JLabel nameLabel = new JLabel("Full Name:");
        JLabel emailLabel = new JLabel("Email Address:");
        JPanel form = new JPanel(new GridLayout(5, 1, 5, 5));
        form.add(nameLabel);
        form.add(nameField);
        form.add(emailLabel);
        form.add(emailField);

        JPanel buttons = new JPanel();
        buttons.add(addBtn);
        buttons.add(updateBtn);
        buttons.add(deleteBtn);
        buttons.add(loadCsvBtn);
        form.add(buttons);

        loadCsvBtn.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            int result = fileChooser.showOpenDialog(this);

            if (result == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();
                try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                    String line;
                    int lineNumber = 0;
                    while ((line = br.readLine()) != null) {
                        lineNumber++;

                        // Skip header
                        if (lineNumber == 1 && line.contains("Full Name")) continue;

                        String[] parts = line.split(",", -1); // allow empty fields
                        if (parts.length < 2) continue; // skip malformed lines

                        String name = parts[0].trim();
                        String email = parts[1].trim();

                        // Validate name
                        boolean validName = name.matches("[A-Za-z]+\\s+[A-Za-z]+.*");
                        // Validate email
                        boolean validEmail = email.matches("^[\\w.-]+@[\\w.-]+\\.[A-Za-z]{2,6}$");

                        if (validName && validEmail) {
                            Member m = new Member(name, email);
                            church.addMember(m);
                            model.addElement(m);
                        } else {
                            System.err.println("Skipping invalid line " + lineNumber + ": " + line);
                        }
                    }
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }
        });

        nameField.getDocument().addDocumentListener(new DocumentListener() {
            void validate() {
                String name = nameField.getText().trim();
                if (!name.matches("[A-Za-z]+\\s+[A-Za-z]+.*") && !name.isEmpty()) {
                    nameLabel.setForeground(Color.RED); // light red
                    nameLabel.setText("Enter Both First and Last name");
                    addBtn.setEnabled(false);
                    updateBtn.setEnabled(false);
                } else {
                    addBtn.setEnabled(true);
                    updateBtn.setEnabled(true);
                    nameLabel.setForeground(Color.BLACK); // light red
                    nameLabel.setText("Full name");
                }
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                validate();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                validate();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                validate();
            }
        });

        // Live validation for email
        emailField.getDocument().addDocumentListener(new DocumentListener() {
            void validate() {
                String email = emailField.getText().trim();
                String emailRegex = "^[\\w.-]+@[\\w.-]+\\.[A-Za-z]{2,6}$";
                if (!Pattern.matches(emailRegex, email) && !email.isEmpty()) {
                    emailLabel.setForeground(Color.RED); // light red
                    emailLabel.setText("Please check the email address");
                    addBtn.setEnabled(false);
                    updateBtn.setEnabled(false);
                } else {
                    addBtn.setEnabled(true);
                    updateBtn.setEnabled(true);
                    emailLabel.setForeground(Color.BLACK);
                    emailLabel.setText("Email Address");
                }
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                validate();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                validate();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                validate();
            }
        });

        addBtn.addActionListener(e -> {
            Member m = new Member(nameField.getText(), emailField.getText());

            church.addMember(m);
            model.addElement(m);

            nameField.setText("");
            emailField.setText("");
        });

        updateBtn.addActionListener(e -> {
            Member selected = list.getSelectedValue();

            if (selected != null) {
                church.updateMember(
                        selected,
                        nameField.getText(),
                        emailField.getText()
                );

                list.repaint();
            }
        });

        deleteBtn.setEnabled(false); // start disabled
        updateBtn.setEnabled(false); // start disabled
        addBtn.setEnabled(false); // start disabled

        list.addListSelectionListener(e -> {
            deleteBtn.setEnabled(!list.isSelectionEmpty());
            updateBtn.setEnabled(!list.isSelectionEmpty());
        });

        list.addListSelectionListener(e -> {
            deleteBtn.setEnabled(!list.isSelectionEmpty());
            updateBtn.setEnabled(!list.isSelectionEmpty());
        });

        deleteBtn.addActionListener(e -> {
            Member selected = list.getSelectedValue();

            if (selected != null) {
                church.deleteMember(selected);
                model.removeElement(selected);
            }
        });

        list.addListSelectionListener(e -> {
            Member selected = list.getSelectedValue();

            if (selected != null) {
                nameField.setText(selected.getName());
                emailField.setText(selected.getEmail());
            }
        });

        add(scroll, BorderLayout.CENTER);
        add(form, BorderLayout.EAST);

        refresh();
        return false;
    }

    //Event panel
    public boolean showEventManager(ChurchService church) {

        removeAll();
        setLayout(new BorderLayout());

        DefaultListModel<Event> model = new DefaultListModel<>();

        for (Event e : church.getEvents()) {
            model.addElement(e);
        }

        JList<Event> list = new JList<>(model);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(list);

        JTextField nameField = new JTextField();
        JTextField dateField = new JTextField();
        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");

        JPanel form = new JPanel(new GridLayout(6, 1, 5, 5));

        form.add(new JLabel("Event Name"));
        form.add(nameField);
        form.add(new JLabel("Event Date (YYYY-MM-DD)"));
        form.add(dateField);

        JPanel buttons = new JPanel();
        buttons.add(addBtn);
        buttons.add(updateBtn);
        buttons.add(deleteBtn);

        form.add(buttons);

        addBtn.addActionListener(e -> {

            Event event = new Event(
                    nameField.getText(),
                    dateField.getText()
            );

            church.addEvent(event);
            model.addElement(event);

            nameField.setText("");
            dateField.setText("");
        });

        deleteBtn.setEnabled(false); // start disabled
        updateBtn.setEnabled(false); // start disabled

        list.addListSelectionListener(e -> {
            deleteBtn.setEnabled(!list.isSelectionEmpty());
            updateBtn.setEnabled(!list.isSelectionEmpty());
        });

        list.addListSelectionListener(e -> {
            deleteBtn.setEnabled(!list.isSelectionEmpty());
            updateBtn.setEnabled(!list.isSelectionEmpty());
        });

        updateBtn.addActionListener(e -> {

            Event selected = list.getSelectedValue();

            if (selected != null) {

                church.updateEvent(
                        selected,
                        nameField.getText(),
                        dateField.getText()
                );

                list.repaint();
            }
        });

        deleteBtn.addActionListener(e -> {

            Event selected = list.getSelectedValue();

            if (selected != null) {
                church.deleteEvent(selected);
                model.removeElement(selected);
            }
        });

        list.addListSelectionListener(e -> {

            Event selected = list.getSelectedValue();

            if (selected != null) {
                nameField.setText(selected.getName());
                dateField.setText(selected.getDate());
            }
        });

        add(scroll, BorderLayout.CENTER);
        add(form, BorderLayout.EAST);

        refresh();
        return false;
    }

    //Note panel
    public boolean showNotesManager(ChurchService church) {

        removeAll();
        setLayout(new BorderLayout());

        noteService noteService = new noteService();

        DefaultListModel<Note> model = new DefaultListModel<>();

        JList<Note> list = new JList<>(model);
        JScrollPane listScroll = new JScrollPane(list);

        JTextField titleField = new JTextField();
        JTextArea contentArea = new JTextArea();
        JScrollPane contentScroll = new JScrollPane(contentArea);

        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton refreshBtn = new JButton("Refresh");

        JPanel buttons = new JPanel();
        buttons.add(addBtn);
        buttons.add(updateBtn);
        buttons.add(deleteBtn);
        buttons.add(refreshBtn);

        JPanel form = new JPanel(new BorderLayout());
        form.add(titleField, BorderLayout.NORTH);
        form.add(contentScroll, BorderLayout.CENTER);
        form.add(buttons, BorderLayout.SOUTH);

        Runnable reload = () -> {
            model.clear();
            for (Note n : noteService.getAll()) {
                model.addElement(n);
            }
        };

        reload.run();

        addBtn.addActionListener(e -> {
            noteService.add(titleField.getText(), contentArea.getText());
            reload.run();

            titleField.setText("");
            contentArea.setText("");
        });

        updateBtn.addActionListener(e -> {
            Note selected = list.getSelectedValue();

            if (selected != null) {
                noteService.update(selected,
                        titleField.getText(),
                        contentArea.getText());

                reload.run();
            }
        });

        deleteBtn.addActionListener(e -> {
            Note selected = list.getSelectedValue();

            if (selected != null) {
                noteService.delete(selected);
                reload.run();
            }
        });

        refreshBtn.addActionListener(e -> reload.run());

        list.addListSelectionListener(e -> {
            Note selected = list.getSelectedValue();

            if (selected != null) {
                titleField.setText(selected.getTitle());
                contentArea.setText(selected.getContent());
            }
        });

        add(listScroll, BorderLayout.WEST);
        add(form, BorderLayout.CENTER);

        revalidate();
        repaint();
        return false;
    }

    private List<String> mp3List = new ArrayList<>();

    //Mp3 link
    private boolean loadMp3Links() {

        mp3List.clear();

        try (InputStream is = getClass().getClassLoader().getResourceAsStream("mp3link.txt");
             BufferedReader br = new BufferedReader(new InputStreamReader(is))) {

            String line;
            boolean targetSection = false;

            while ((line = br.readLine()) != null) {

                line = line.trim();

                if (line.isEmpty()) continue;

                // start section
                if (line.contains(currentBook)) {
                    mediaplayersong = true;
                    targetSection = true;
                    continue;
                }

                // end section
                if (line.contains("@@@@@")) {
                    targetSection = false;
                    continue;
                }

                // collect links
                if (targetSection && line.startsWith("http")) {
                    mp3List.add(line);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        System.out.println("MP3 COUNT = " + mp3List.size());
        return false;
    }

    //Start audio
    private boolean startAudio(int chapterIndex) {

        try {

            if (chapterIndex < 0 || chapterIndex >= mp3List.size()) return false;

            String url = mp3List.get(chapterIndex);

            if (player != null) {
                player.stop();
            }

            Media media = new Media(url);
            player = new MediaPlayer(media);

            player.setOnReady(() -> {

                seekBar.setMinimum(0);
                seekBar.setMaximum((int) player.getTotalDuration().toSeconds());
                seekBar.setEnabled(true);

                player.play();
                isPlaying = true;
                playBtn.setText("⏸");

                startSeekUpdater();
            });

            player.setOnEndOfMedia(() -> {
                playBtn.setText("▶");
                isPlaying = false;
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    //Seekbar
    private boolean startSeekUpdater() {

        if (seekTimer != null) seekTimer.stop();

        seekTimer = new Timer(500, e -> {

            try {

                if (player == null) return;
                if (!player.getStatus().equals(javafx.scene.media.MediaPlayer.Status.PLAYING)) return;

                javafx.util.Duration time = player.getCurrentTime();
                if (time == null) return;

                if (!seekBar.getValueIsAdjusting()) {
                    seekBar.setValue((int) time.toSeconds());
                }

            } catch (Exception ex) {
                System.out.println("Seek update skipped (media not ready)");
            }
        });

        seekTimer.start();
        return false;
    }

    //Toggle play
    private boolean togglePlay(int chapterIndex) {
        try {
            if (player == null) {
                startAudio(chapterIndex);
                return false;
            }

            if (isPlaying) {
                player.pause();
                playBtn.setText("▶");
                isPlaying = false;
            } else {
                player.play();
                playBtn.setText("⏸");
                isPlaying = true;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    //Weekly key
    private String getWeekKey(int week, int month, int year) {
        return year + "-" + month + "-week" + week;
    }
}
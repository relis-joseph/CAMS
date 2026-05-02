package com.church;
import javax.swing.*;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;
import java.awt.*;
import java.io.File;


public class SidebarPanel extends JPanel {
    private MediaPlayerWindow player;
    public SidebarPanel(ChurchService church, BibleService bible, ContentPanel content) {
        DBInit.init();
        ContributionService contributionService = new ContributionService();

        JButton contributionBtn = new JButton("Contributions");

        setLayout(new GridLayout(10, 1));

        String[] options = {"Song", "French", "English", "Spanish"};
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>(options);
        JComboBox<String> dropdown = new JComboBox<>(model);

        JButton membersBtn = new JButton("Members");
        JButton eventsBtn = new JButton("Events");
        JButton weeklyBtn = new JButton("Weekly Attendance");
        JButton notesBtn = new JButton("Notepad");
        JButton realtime = new JButton("Share Screen");

        JButton loadBtn = new JButton("Play Video");
        add(dropdown);
        add(membersBtn);
        add(eventsBtn);
        add(weeklyBtn);
        add(notesBtn);
        add(contributionBtn);
        add(realtime);
        add(loadBtn);

        // ===== ACTIONS (UNCHANGED BEHAVIOR) =====
        contributionBtn.addActionListener(e -> {

            content.removeAll();

            ContributionPanel panel =
                    new ContributionPanel(church.getMembers(), contributionService);

            content.setLayout(new BorderLayout());
            content.add(panel, BorderLayout.CENTER);

            content.revalidate();
            content.repaint();
        });

        loadBtn.addActionListener(e -> {

            if (player == null) {
                player = new MediaPlayerWindow();
            }

            SwingUtilities.invokeLater(() -> {
                player.open();
            });
        });

        dropdown.setRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (index == -1 && value.equals("Song")) {
                    setText("Lyrics");
                    setHorizontalAlignment(CENTER);// what user sees when dropdown is not expanded
                }
                return this;
            }
        });

        dropdown.addActionListener(e -> {
            boolean sonng = false;
            String selected = (String) dropdown.getSelectedItem();

            switch (selected) {
                case "French" -> bible.loadBible("/francais.json");
                case "English" -> bible.loadBible("/english.json");
                case "Spanish" -> bible.loadBible("/espagnol.json");
                case "Song" -> bible.loadBible("/song.json");
            }
            content.showBible(bible, selected);
        });

        membersBtn.addActionListener(e -> content.showMemberManager(church));
        eventsBtn.addActionListener(e -> content.showEventManager(church));
        weeklyBtn.addActionListener(e -> content.showWeekly(church));
        notesBtn.addActionListener(e -> content.showNotesManager(church));
    }
    static {
        new javafx.embed.swing.JFXPanel(); // 🔥 REQUIRED
    }
}
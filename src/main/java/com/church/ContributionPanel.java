package com.church;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ContributionPanel extends JPanel {

    private final List<Member> members;
    private final ContributionService service;

    //Contribution panel
    public ContributionPanel(List<Member> members, ContributionService service) {
        this.members = members;
        this.service = service;

        setLayout(new BorderLayout());

        JButton addBtn = new JButton("Add Contribution");

        addBtn.addActionListener(e -> openDialog());

        add(addBtn, BorderLayout.NORTH);

        ChartPanel chart = new ChartPanel();
        chart.setPreferredSize(new Dimension(800, 400));

        add(chart, BorderLayout.CENTER);
    }

    private void openDialog() {

        JComboBox<Member> memberBox =
                new JComboBox<>(members.toArray(new Member[0]));

        JTextField amountField = new JTextField();

        Object[] form = {
                "Member:", memberBox,
                "Amount:", amountField
        };

        JOptionPane optionPane = new JOptionPane(
                form,
                JOptionPane.PLAIN_MESSAGE,
                JOptionPane.OK_CANCEL_OPTION
        );

        JDialog dialog = optionPane.createDialog(this, "Add Contribution");

        JButton okButton = null;
        for (Component c : optionPane.getComponents()) {
            if (c instanceof JPanel panel) {
                for (Component b : panel.getComponents()) {
                    if (b instanceof JButton btn && "OK".equals(btn.getText())) {
                        okButton = btn;
                    }
                }
            }
        }

        if (okButton != null) {

            okButton.setEnabled(false);
            Color defaultBg = amountField.getBackground();
            Color errorBg = new Color(255, 200, 200);

            JButton finalOkButton = okButton;

            amountField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {

                void validateInput() {
                    String text = amountField.getText();

                    if (text.isBlank()) {

                        amountField.setBackground(defaultBg);
                        finalOkButton.setEnabled(false);
                        return;
                    }

                    try {
                        Double.parseDouble(text);
                        amountField.setBackground(defaultBg);
                        finalOkButton.setEnabled(true);
                    } catch (Exception e) {
                        amountField.setBackground(errorBg);
                        finalOkButton.setEnabled(false);
                    }
                }

                public void insertUpdate(javax.swing.event.DocumentEvent e) { validateInput(); }
                public void removeUpdate(javax.swing.event.DocumentEvent e) { validateInput(); }
                public void changedUpdate(javax.swing.event.DocumentEvent e) { validateInput(); }
            });
        }

        dialog.setVisible(true);

        Object selectedValue = optionPane.getValue();
        if (selectedValue != null && (int) selectedValue == JOptionPane.OK_OPTION) {

            Member m = (Member) memberBox.getSelectedItem();
            double amount = Double.parseDouble(amountField.getText());

            Contribution c = new Contribution(
                    m,
                    amount,
                    java.time.LocalDate.now(),
                    "General"
            );

            service.addContribution(c);

            repaint();
            revalidate();
        }
    }
    class ChartPanel extends JPanel {

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            setBackground(Color.WHITE);

            if (members == null || members.isEmpty()) return;

            int x = 60;
            int barWidth = 40;
            int maxHeight = 250;
            int baseY = getHeight() - 50;

            double[] values = new double[members.size()];

            double max = 0;
            double min = Double.MAX_VALUE;
            double sum = 0;

            for (int i = 0; i < members.size(); i++) {
                double total = service.getMonthlyTotalForMember(members.get(i));
                values[i] = total;

                sum += total;

                if (total > max) max = total;
                if (total < min) min = total;
            }

            if (max == 0) return;
            double avg = sum / members.size();

            for (int i = 0; i < members.size(); i++) {

                Member m = members.get(i);
                double total = values[i];

                int height = (int) ((total / max) * maxHeight);
                int y = baseY - height;

                if (total == max) {
                    g.setColor(new Color(0, 180, 0)); // green highest
                }
                else if (total == min) {
                    g.setColor(new Color(200, 0, 0)); // red lowest
                }
                else if (Math.abs(total - avg) <= avg * 0.2) {
                    g.setColor(new Color(255, 204, 0)); // yellow average
                }
                else if (total > avg) {
                    g.setColor(new Color(0, 120, 255)); // blue above avg
                }
                else {
                    g.setColor(Color.GRAY);
                }

                g.fillRect(x, y, barWidth, height);

                g.setColor(Color.BLACK);
                g.drawString(m.getName(), x, baseY + 15);
                g.drawString("$" + total, x, y - 5);

                x += 80;
            }

            int avgHeight = (int) ((avg / max) * maxHeight);
            g.setColor(Color.ORANGE);
            g.drawLine(40, baseY - avgHeight, getWidth() - 40, baseY - avgHeight);
        }
    }
}
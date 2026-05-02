package com.church;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ChartPanel extends JPanel {

    private List<Member> members;
    private ContributionService service;

    public ChartPanel(List<Member> members, ContributionService service) {
        this.members = members;
        this.service = service;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        int x = 50;

        for (Member m : members) {

            int value = (int) service.getTotalForMember(m);
            int height = value; // scale later

            g.setColor(Color.BLUE);
            g.fillRect(x, getHeight() - height, 30, height);

            g.setColor(Color.BLACK);
            g.drawString(m.getName(), x, getHeight() - 5);

            x += 60;
        }
    }
}
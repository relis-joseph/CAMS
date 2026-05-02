package com.church;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    public MainFrame(ChurchService church, BibleService bible) {

        setTitle("Church Management System");
        setSize(900, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        ContentPanel content = new ContentPanel(church, bible);

        SidebarPanel sidebar = new SidebarPanel(church, bible, content);

        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
    }
}
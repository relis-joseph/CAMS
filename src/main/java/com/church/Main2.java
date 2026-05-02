package com.church;

import javax.swing.*;

public class Main2 {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            LoginFrame login = new LoginFrame(success -> {

                if (!success) {
                    System.exit(0);
                    return;
                }

                // ✅ ONLY run app if login succeeds
                startApplication();
            });

            login.setVisible(true);
        });
    }

    private static void startApplication() {

        SplashScreenFrame splash = new SplashScreenFrame();
        splash.setVisible(true);

        new SwingWorker<Void, String>() {

            ChurchService churchService;
            BibleService bibleService;

            @Override
            protected Void doInBackground() throws Exception {

                publish("Connecting to database...");
                Database.connect();

                publish("Initializing database...");
                DBInit.init();

                publish("Loading services...");
                churchService = new ChurchService();
                bibleService = new BibleService();

                publish("Launching application...");
                Thread.sleep(500);

                return null;
            }

            @Override
            protected void process(java.util.List<String> chunks) {
                splash.setStatus(chunks.get(chunks.size() - 1));
            }

            @Override
            protected void done() {

                splash.dispose();

                try {
                    MainFrame frame = new MainFrame(churchService, bibleService);
                    frame.setVisible(true);

                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(
                            null,
                            "Startup failed: " + e.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }

        }.execute();
    }
}
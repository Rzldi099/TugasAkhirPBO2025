package com.eventmanagement.gui;

import com.eventmanagement.DataManager;
import javax.swing.*;
import java.awt.*;
import javax.swing.Timer;

public class MainWindow extends JFrame {
    private DataManager dataManager;
    private JTabbedPane tabbedPane;

    public MainWindow() {
        dataManager = DataManager.getInstance();

        setTitle("Creative Event Management System v2.0");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Create menu bar
        createMenuBar();

        // Create tabbed pane
        tabbedPane = new JTabbedPane(JTabbedPane.TOP, JTabbedPane.SCROLL_TAB_LAYOUT);
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 14));

        // Add all panels
        tabbedPane.addTab("🏠 Dashboard", new DashboardPanel(dataManager, this));
        tabbedPane.addTab("📅 Events", new EventPanel(dataManager));
        tabbedPane.addTab("👥 Participants", new ParticipantPanel(dataManager));
        tabbedPane.addTab("💰 Payments", new PaymentPanel(dataManager));
        tabbedPane.addTab("🎫 Tickets", new TicketPanel(dataManager));
        tabbedPane.addTab("🔗 Certificates", new CertificatePanel(dataManager));
        tabbedPane.addTab("📟 Console", new ConsolePanel(dataManager));

        add(tabbedPane, BorderLayout.CENTER);

        // Status bar
        createStatusBar();

        // Set icon
        try {
            // You can add an icon file later
            // setIconImage(new ImageIcon("icon.png").getImage());
        } catch (Exception e) {
            // Ignore if icon not found
        }
    }

    // ============================================================
    // METHOD UNTUK SWITCH TAB (DIPANGGIL DARI DashboardPanel)
    // ============================================================

    public void switchToTab(int index) {
        if (index >= 0 && index < tabbedPane.getTabCount()) {
            tabbedPane.setSelectedIndex(index);
        }
    }

    public void switchToParticipantsTab() {
        switchToTab(2); // Index 2 adalah Participants tab
    }

    public void switchToPaymentsTab() {
        switchToTab(3); // Index 3 adalah Payments tab
    }

    public void switchToTicketsTab() {
        switchToTab(4); // Index 4 adalah Tickets tab
    }

    public void switchToCertificatesTab() {
        switchToTab(5); // Index 5 adalah Certificates tab
    }

    // ============================================================
    // METHOD MENU BAR
    // ============================================================

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // File Menu
        JMenu fileMenu = new JMenu("File");
        fileMenu.setMnemonic('F');

        JMenuItem newItem = new JMenuItem("New", 'N');
        JMenuItem openItem = new JMenuItem("Open", 'O');
        JMenuItem saveItem = new JMenuItem("Save", 'S');
        JMenuItem exportItem = new JMenuItem("Export Data", 'E');
        JMenuItem exitItem = new JMenuItem("Exit", 'X');

        fileMenu.add(newItem);
        fileMenu.add(openItem);
        fileMenu.add(saveItem);
        fileMenu.addSeparator();
        fileMenu.add(exportItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        // View Menu
        JMenu viewMenu = new JMenu("View");
        viewMenu.setMnemonic('V');

        JMenuItem refreshItem = new JMenuItem("Refresh All", 'R');
        JCheckBoxMenuItem statusBarItem = new JCheckBoxMenuItem("Show Status Bar", true);
        JCheckBoxMenuItem consoleItem = new JCheckBoxMenuItem("Show Console Tab", true);

        viewMenu.add(refreshItem);
        viewMenu.addSeparator();
        viewMenu.add(statusBarItem);
        viewMenu.add(consoleItem);

        // Tools Menu
        JMenu toolsMenu = new JMenu("Tools");
        toolsMenu.setMnemonic('T');

        JMenuItem statisticsItem = new JMenuItem("Statistics", 'S');
        JMenuItem backupItem = new JMenuItem("Backup Data", 'B');
        JMenuItem restoreItem = new JMenuItem("Restore Data", 'R');

        toolsMenu.add(statisticsItem);
        toolsMenu.addSeparator();
        toolsMenu.add(backupItem);
        toolsMenu.add(restoreItem);

        // Help Menu
        JMenu helpMenu = new JMenu("Help");
        helpMenu.setMnemonic('H');

        JMenuItem aboutItem = new JMenuItem("About", 'A');
        JMenuItem helpItem = new JMenuItem("Help Contents", 'H');
        JMenuItem demoItem = new JMenuItem("Run Demo", 'D');

        helpMenu.add(helpItem);
        helpMenu.addSeparator();
        helpMenu.add(demoItem);
        helpMenu.addSeparator();
        helpMenu.add(aboutItem);

        // Add action listeners
        exitItem.addActionListener(e -> System.exit(0));
        refreshItem.addActionListener(e -> refreshAllTabs());
        aboutItem.addActionListener(e -> showAboutDialog());
        demoItem.addActionListener(e -> runDemo());
        statisticsItem.addActionListener(e -> showStatistics());

        // Tambahkan action listeners untuk menu yang belum diimplementasi
        newItem.addActionListener(e -> showNotImplementedMessage("New"));
        openItem.addActionListener(e -> showNotImplementedMessage("Open"));
        saveItem.addActionListener(e -> showNotImplementedMessage("Save"));
        exportItem.addActionListener(e -> showNotImplementedMessage("Export"));
        backupItem.addActionListener(e -> showNotImplementedMessage("Backup"));
        restoreItem.addActionListener(e -> showNotImplementedMessage("Restore"));
        helpItem.addActionListener(e -> showNotImplementedMessage("Help"));

        // Add menus to menu bar
        menuBar.add(fileMenu);
        menuBar.add(viewMenu);
        menuBar.add(toolsMenu);
        menuBar.add(helpMenu);

        setJMenuBar(menuBar);
    }

    private void showNotImplementedMessage(String feature) {
        JOptionPane.showMessageDialog(this,
                feature + " feature is not implemented yet.\nThis is a demo version.",
                "Not Implemented", JOptionPane.INFORMATION_MESSAGE);
    }

    // ============================================================
    // STATUS BAR
    // ============================================================

    private void createStatusBar() {
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createEtchedBorder());

        JLabel statusLabel = new JLabel(" Ready | System: Online | " + dataManager.getStatistics());
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        JLabel timeLabel =
                new JLabel(new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date()));
        timeLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        // Update time every second
        Timer timer = new Timer(1000, e -> {
            timeLabel.setText(
                    new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date()));
        });
        timer.start();

        statusPanel.add(statusLabel, BorderLayout.WEST);
        statusPanel.add(timeLabel, BorderLayout.EAST);

        add(statusPanel, BorderLayout.SOUTH);
    }

    // ============================================================
    // METHOD UTILITY
    // ============================================================

    public void refreshAllTabs() {
        // Refresh semua tab
        Component[] components = tabbedPane.getComponents();
        for (Component comp : components) {
            if (comp instanceof Refreshable) {
                ((Refreshable) comp).refresh();
            }
        }
        JOptionPane.showMessageDialog(this, "All tabs refreshed!");
    }

    private void showAboutDialog() {
        String aboutText = "<html><div style='text-align: center;'>"
                + "<h2>Creative Event Management System</h2>"
                + "<p><b>Version:</b> 2.0 (GUI Edition)</p>" + "<p><b>Build Date:</b> May 2025</p>"
                + "<p><b>Features:</b> Full GUI Integration, Blockchain Certificates</p>"
                + "<p><b>Status:</b> All Services Active</p>" + "<hr>"
                + "<p><i>Developed for PBO 2025 Project</i></p>" + "</div></html>";

        JOptionPane.showMessageDialog(this, aboutText, "About", JOptionPane.INFORMATION_MESSAGE);
    }

    private void runDemo() {
        // Run demo sequence
        new Thread(() -> {
            try {
                JOptionPane.showMessageDialog(this, "Starting demo sequence...");

                // Simulate demo operations
                Thread.sleep(1000);
                switchToTab(1); // Switch to Events tab
                Thread.sleep(1000);
                switchToTab(2); // Switch to Participants tab
                Thread.sleep(1000);
                switchToTab(6); // Switch to Console tab

                JOptionPane.showMessageDialog(this, "Demo completed!");
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void showStatistics() {
        String stats = dataManager.getStatistics();
        JOptionPane.showMessageDialog(this,
                "System Statistics:\n\n" + stats + "\n\n" + "Blockchain Status: Active\n"
                        + "Database: In-Memory\n" + "GUI Version: Fully Integrated",
                "Statistics", JOptionPane.INFORMATION_MESSAGE);
    }

    // ============================================================
    // INTERFACE REFRESHABLE
    // ============================================================

    // Interface untuk komponen yang bisa di-refresh
    public interface Refreshable {
        void refresh();
    }
}

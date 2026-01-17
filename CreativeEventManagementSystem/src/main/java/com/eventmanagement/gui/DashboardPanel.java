package com.eventmanagement.gui;

import com.eventmanagement.DataManager;
import com.eventmanagement.model.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import com.eventmanagement.model.Event;

public class DashboardPanel extends JPanel implements MainWindow.Refreshable {
    private DataManager dataManager;
    private MainWindow mainWindow; // Tambahkan referensi ke MainWindow

    public DashboardPanel(DataManager dataManager, MainWindow mainWindow) {
        this.dataManager = dataManager;
        this.mainWindow = mainWindow; // Simpan referensi ke MainWindow
        setLayout(new BorderLayout());

        // Header
        JLabel headerLabel = new JLabel("DASHBOARD", SwingConstants.CENTER);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 28));
        headerLabel.setForeground(new Color(0, 102, 204));
        headerLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        add(headerLabel, BorderLayout.NORTH);

        // Main content panel
        JPanel contentPanel = new JPanel(new GridLayout(1, 2, 20, 20));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Left: Statistics cards
        contentPanel.add(createStatsPanel());

        // Right: Quick actions
        contentPanel.add(createQuickActionsPanel());

        add(contentPanel, BorderLayout.CENTER);

        // Footer
        add(createFooterPanel(), BorderLayout.SOUTH);
    }

    private JPanel createStatsPanel() {
        JPanel statsPanel = new JPanel(new GridLayout(3, 2, 15, 15));

        // Create stat cards
        StatCard[] cards = {
                new StatCard("Total Events", String.valueOf(dataManager.getAllEvents().size()),
                        "📅", new Color(41, 128, 185)),
                new StatCard("Total Participants",
                        String.valueOf(dataManager.getParticipants().size()), "👥",
                        new Color(39, 174, 96)),
                new StatCard("Total Revenue", "Rp " + calculateRevenue(), "💰",
                        new Color(241, 196, 15)),
                new StatCard("Active Tickets",
                        String.valueOf(dataManager.getTicketService().getAllTickets().size()), "🎫",
                        new Color(155, 89, 182)),
                new StatCard("Certificates", "Blockchain Ready", "🔗", new Color(52, 152, 219)),
                new StatCard("System", "Online", "✅", new Color(46, 204, 113))};

        for (StatCard card : cards) {
            statsPanel.add(card);
        }

        JPanel container = new JPanel(new BorderLayout());
        container.setBorder(BorderFactory.createTitledBorder("System Statistics"));
        container.add(statsPanel, BorderLayout.CENTER);

        return container;
    }

    private String calculateRevenue() {
        // Simple revenue calculation
        double revenue = dataManager.getPaymentService().calculateTotalRevenue();
        return String.format("%,.0f", revenue);
    }

    private JPanel createQuickActionsPanel() {
        JPanel actionsPanel = new JPanel(new GridLayout(8, 1, 10, 10));

        String[] actions = {"📝 Create New Event", "👤 Register New Participant",
                "💳 Process Payment", "🎫 Generate Ticket QR Code", "🔗 Create Certificate",
                "📊 Generate Report", "⚙️ System Settings", "🔄 Refresh All Data"};

        for (String action : actions) {
            JButton button = new JButton(action);
            button.setFont(new Font("Arial", Font.PLAIN, 14));
            button.setHorizontalAlignment(SwingConstants.LEFT);
            button.addActionListener(new QuickActionListener(action));
            actionsPanel.add(button);
        }

        JPanel container = new JPanel(new BorderLayout());
        container.setBorder(BorderFactory.createTitledBorder("Quick Actions"));
        container.add(actionsPanel, BorderLayout.CENTER);

        return container;
    }

    private class QuickActionListener implements ActionListener {
        private String action;

        public QuickActionListener(String action) {
            this.action = action;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            handleQuickAction(action);
        }
    }

    private void handleQuickAction(String action) {
        switch (action) {
            case "📝 Create New Event":
                createNewEvent();
                break;
            case "👤 Register New Participant":
                registerNewParticipant();
                break;
            case "💳 Process Payment":
                processPayment();
                break;
            case "🎫 Generate Ticket QR Code":
                generateTicketQRCode();
                break;
            case "🔗 Create Certificate":
                createCertificate();
                break;
            case "📊 Generate Report":
                generateReport();
                break;
            case "⚙️ System Settings":
                showSettings();
                break;
            case "🔄 Refresh All Data":
                refreshAllData();
                break;
        }
    }

    private void createNewEvent() {
        // Buka dialog untuk membuat event baru (mirip dengan di EventPanel)
        EventDialog dialog = new EventDialog((JFrame) SwingUtilities.getWindowAncestor(this),
                "Create New Event", null);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            dataManager.getEventService().addEvent(dialog.getCreatedEvent());
            JOptionPane.showMessageDialog(this, "Event created successfully!");
            refresh();
        }
    }

    private void registerNewParticipant() {
        // Pindah ke tab Participants dan buka form registrasi
        if (mainWindow != null) {
            mainWindow.switchToParticipantsTab();
        }
    }

    private void processPayment() {
        // Pindah ke tab Payments
        if (mainWindow != null) {
            mainWindow.switchToPaymentsTab();
        }
    }

    private void generateTicketQRCode() {
        // Pindah ke tab Tickets
        if (mainWindow != null) {
            mainWindow.switchToTicketsTab();
        }
    }

    private void createCertificate() {
        // Pindah ke tab Certificates
        if (mainWindow != null) {
            mainWindow.switchToCertificatesTab();
        }
    }

    private void generateReport() {
        // Generate report
        String report = generateSystemReport();
        JTextArea textArea = new JTextArea(report);
        textArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(500, 400));

        JOptionPane.showMessageDialog(this, scrollPane, "System Report",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private String generateSystemReport() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        StringBuilder report = new StringBuilder();

        report.append("=== SYSTEM REPORT ===\n");
        report.append("Generated: ").append(sdf.format(new Date())).append("\n");
        report.append("\n");
        report.append("Events: ").append(dataManager.getAllEvents().size()).append("\n");
        report.append("Participants: ").append(dataManager.getParticipants().size()).append("\n");
        report.append("Tickets: ").append(dataManager.getTicketService().getAllTickets().size())
                .append("\n");
        report.append("Payments: ")
                .append(dataManager.getPaymentService().getSuccessfulPayments().size())
                .append("\n");
        report.append("Revenue: Rp ").append(calculateRevenue()).append("\n");

        return report.toString();
    }

    private void showSettings() {
        JOptionPane.showMessageDialog(this,
                "System Settings:\n\n" + "• Version: 2.0\n" + "• Database: In-Memory\n"
                        + "• Blockchain: Active\n" + "• Max Participants per Event: 1000\n"
                        + "• Currency: IDR (Rp)",
                "System Settings", JOptionPane.INFORMATION_MESSAGE);
    }

    private void refreshAllData() {
        if (mainWindow != null) {
            mainWindow.refreshAllTabs();
            JOptionPane.showMessageDialog(this, "All data refreshed!");
        }

    }

    private JPanel createFooterPanel() {
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBorder(BorderFactory.createEtchedBorder());
        footerPanel.setBackground(new Color(240, 240, 240));

        JLabel leftLabel = new JLabel(" Creative Event Management System v2.0");
        leftLabel.setFont(new Font("Arial", Font.ITALIC, 12));

        JLabel rightLabel = new JLabel("All Services Active ");
        rightLabel.setFont(new Font("Arial", Font.BOLD, 12));
        rightLabel.setForeground(new Color(0, 153, 0));

        footerPanel.add(leftLabel, BorderLayout.WEST);
        footerPanel.add(rightLabel, BorderLayout.EAST);

        return footerPanel;
    }

    @Override
    public void refresh() {
        // Refresh data in dashboard
        removeAll();

        // Re-create the dashboard
        JLabel headerLabel = new JLabel("DASHBOARD", SwingConstants.CENTER);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 28));
        headerLabel.setForeground(new Color(0, 102, 204));
        headerLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        add(headerLabel, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel(new GridLayout(1, 2, 20, 20));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        contentPanel.add(createStatsPanel());
        contentPanel.add(createQuickActionsPanel());
        add(contentPanel, BorderLayout.CENTER);
        add(createFooterPanel(), BorderLayout.SOUTH);

        revalidate();
        repaint();
    }

    // Inner class for stat cards
    class StatCard extends JPanel {
        public StatCard(String title, String value, String icon, Color color) {
            setLayout(new BorderLayout());
            setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(color, 2),
                    BorderFactory.createEmptyBorder(15, 15, 15, 15)));
            setBackground(Color.WHITE);

            JLabel iconLabel = new JLabel(icon);
            iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
            iconLabel.setHorizontalAlignment(SwingConstants.CENTER);

            JLabel valueLabel = new JLabel(value);
            valueLabel.setFont(new Font("Arial", Font.BOLD, 20));
            valueLabel.setHorizontalAlignment(SwingConstants.CENTER);

            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
            titleLabel.setForeground(Color.GRAY);

            add(iconLabel, BorderLayout.NORTH);
            add(valueLabel, BorderLayout.CENTER);
            add(titleLabel, BorderLayout.SOUTH);
        }
    }

    // Inner class for Event Dialog (sama seperti di EventPanel)
    class EventDialog extends JDialog {
        private boolean saved = false;
        private Event createdEvent;

        private JTextField idField, nameField, dateField, locationField, priceField;
        private JComboBox<String> typeCombo;
        private JTextField themeField, artTypeField;
        private JCheckBox materialsCheckBox;
        private JPanel creativePanel;

        public EventDialog(Frame parent, String title, Event existingEvent) {
            super(parent, title, true);
            setSize(500, 600);
            setLocationRelativeTo(parent);
            setLayout(new BorderLayout());

            initComponents();

            if (existingEvent != null) {
                populateFields(existingEvent);
            } else {
                // Generate auto ID for new event
                idField.setText("EVT" + (dataManager.getAllEvents().size() + 100));
            }

            JButton saveButton = new JButton("Save");
            JButton cancelButton = new JButton("Cancel");

            saveButton.addActionListener(e -> saveEvent());
            cancelButton.addActionListener(e -> dispose());

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            buttonPanel.add(saveButton);
            buttonPanel.add(cancelButton);

            add(createFormPanel(), BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);
        }

        private void initComponents() {
            idField = new JTextField(20);
            nameField = new JTextField(20);
            dateField = new JTextField(20);
            locationField = new JTextField(20);
            priceField = new JTextField(20);

            typeCombo = new JComboBox<>(new String[] {"Regular", "Creative"});
            typeCombo.addActionListener(e -> toggleCreativeFields());

            themeField = new JTextField(20);
            artTypeField = new JTextField(20);
            materialsCheckBox = new JCheckBox();

            creativePanel = new JPanel(new GridLayout(3, 2, 10, 10));
            creativePanel.setBorder(BorderFactory.createTitledBorder("Creative Event Details"));
            creativePanel.add(new JLabel("Theme:"));
            creativePanel.add(themeField);
            creativePanel.add(new JLabel("Art Type:"));
            creativePanel.add(artTypeField);
            creativePanel.add(new JLabel("Requires Materials:"));
            creativePanel.add(materialsCheckBox);
            creativePanel.setVisible(false);
        }

        private JPanel createFormPanel() {
            JPanel formPanel = new JPanel(new GridLayout(0, 2, 15, 15));
            formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

            formPanel.add(new JLabel("Event ID:"));
            formPanel.add(idField);

            formPanel.add(new JLabel("Event Name:"));
            formPanel.add(nameField);

            formPanel.add(new JLabel("Date (YYYY-MM-DD):"));
            formPanel.add(dateField);

            formPanel.add(new JLabel("Location:"));
            formPanel.add(locationField);

            formPanel.add(new JLabel("Price:"));
            formPanel.add(priceField);

            formPanel.add(new JLabel("Event Type:"));
            formPanel.add(typeCombo);

            return formPanel;
        }

        private void toggleCreativeFields() {
            boolean isCreative = "Creative".equals(typeCombo.getSelectedItem());
            if (isCreative && !creativePanel.isVisible()) {
                add(creativePanel, BorderLayout.NORTH);
                creativePanel.setVisible(true);
                pack();
                setSize(500, 700);
                setLocationRelativeTo(getParent());
            } else if (!isCreative && creativePanel.isVisible()) {
                remove(creativePanel);
                creativePanel.setVisible(false);
                pack();
                setSize(500, 600);
                setLocationRelativeTo(getParent());
            }
        }

        private void populateFields(Event event) {
            idField.setText(event.getEventId());
            nameField.setText(event.getName());
            dateField.setText(new SimpleDateFormat("yyyy-MM-dd").format(event.getDate()));
            locationField.setText(event.getLocation());
            priceField.setText(String.valueOf(event.getPrice()));

            if (event instanceof CreativeEvent) {
                CreativeEvent ce = (CreativeEvent) event;
                typeCombo.setSelectedItem("Creative");
                themeField.setText(ce.getTheme());
                artTypeField.setText(ce.getArtType());
                materialsCheckBox.setSelected(ce.isRequiresMaterials());
                toggleCreativeFields();
            }
        }

        private void saveEvent() {
            try {
                // Validation
                if (idField.getText().isEmpty() || nameField.getText().isEmpty()
                        || dateField.getText().isEmpty() || locationField.getText().isEmpty()
                        || priceField.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please fill all required fields.");
                    return;
                }

                String id = idField.getText();
                String name = nameField.getText();
                Date date = new SimpleDateFormat("yyyy-MM-dd").parse(dateField.getText());
                String location = locationField.getText();
                double price = Double.parseDouble(priceField.getText());

                if ("Creative".equals(typeCombo.getSelectedItem())) {
                    CreativeEvent ce = new CreativeEvent(id, name, date, location, price);
                    ce.setTheme(themeField.getText());
                    ce.setArtType(artTypeField.getText());
                    ce.setRequiresMaterials(materialsCheckBox.isSelected());
                    createdEvent = ce;
                } else {
                    createdEvent = new Event(id, name, date, location, price);
                }

                saved = true;
                dispose();

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }

        public boolean isSaved() {
            return saved;
        }

        public Event getCreatedEvent() {
            return createdEvent;
        }
    }
}

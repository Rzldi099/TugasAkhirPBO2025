package com.eventmanagement.gui;

import com.eventmanagement.DataManager;
import com.eventmanagement.model.*;
import com.eventmanagement.util.DateHelper;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import com.eventmanagement.model.Event;

public class EventPanel extends JPanel implements MainWindow.Refreshable {
    private DataManager dataManager;
    private JTable eventTable;
    private DefaultTableModel tableModel;

    public EventPanel(DataManager dataManager) {
        this.dataManager = dataManager;
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("EVENT MANAGEMENT");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 102, 204));
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JLabel countLabel = new JLabel("Total Events: " + dataManager.getAllEvents().size());
        countLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        headerPanel.add(countLabel, BorderLayout.EAST);

        // Table
        String[] columns = {"ID", "Name", "Date", "Location", "Price", "Type", "Participants"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        eventTable = new JTable(tableModel);
        eventTable.setRowHeight(30);
        JScrollPane scrollPane = new JScrollPane(eventTable);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        String[] buttons = {"➕ Add Event", "✏️ Edit", "🗑️ Delete", "👁️ View Details", "📊 Statistics", "🔄 Refresh"};

        for (String btn : buttons) {
            JButton button = new JButton(btn);
            button.addActionListener(new EventButtonListener(btn));
            buttonPanel.add(button);
        }

        // Add components
        add(headerPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Load data
        loadEventData();
    }

    private void loadEventData() {
        tableModel.setRowCount(0);

        for (Event event : dataManager.getAllEvents()) {
            String type = (event instanceof CreativeEvent) ? "Creative" : "Regular";
            String date = new SimpleDateFormat("dd/MM/yyyy").format(event.getDate());
            String price = String.format("Rp %,.0f", event.getPrice());

            // Count participants for this event
            long participantCount = dataManager.getParticipants().stream()
                .filter(p -> p.getTickets() != null)
                .flatMap(p -> p.getTickets().stream())
                .filter(t -> t.getEventId().equals(event.getEventId()))
                .count();

            tableModel.addRow(new Object[] {
                event.getEventId(), 
                event.getName(), 
                date,
                event.getLocation(), 
                price, 
                type, 
                participantCount + " participants"
            });
        }
    }

    private void addEvent() {
        EventDialog dialog = new EventDialog((JFrame) SwingUtilities.getWindowAncestor(this),
                "Add New Event", null);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            dataManager.getEventService().addEvent(dialog.getCreatedEvent());
            loadEventData();
        }
    }

    private void editEvent() {
        int row = eventTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select an event to edit.");
            return;
        }

        String eventId = (String) tableModel.getValueAt(row, 0);
        Event event = dataManager.getEventById(eventId);

        EventDialog dialog = new EventDialog((JFrame) SwingUtilities.getWindowAncestor(this),
                "Edit Event", event);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            loadEventData();
        }
    }

    private void deleteEvent() {
        int row = eventTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select an event to delete.");
            return;
        }

        String eventId = (String) tableModel.getValueAt(row, 0);
        String eventName = (String) tableModel.getValueAt(row, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete event: " + eventName + "?\nThis will also delete all related tickets.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            dataManager.getEventService().removeEvent(eventId);
            loadEventData();
            JOptionPane.showMessageDialog(this, "Event deleted successfully.");
        }
    }

    private void showEventDetails() {
        int row = eventTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select an event.");
            return;
        }

        String eventId = (String) tableModel.getValueAt(row, 0);
        Event event = dataManager.getEventById(eventId);

        if (event != null) {
            StringBuilder details = new StringBuilder();
            details.append("=== EVENT DETAILS ===\n\n");
            details.append("ID: ").append(event.getEventId()).append("\n");
            details.append("Name: ").append(event.getName()).append("\n");
            details.append("Date: ").append(event.getDate()).append("\n");
            details.append("Location: ").append(event.getLocation()).append("\n");
            details.append("Price: Rp ").append(String.format("%,.0f", event.getPrice())).append("\n");

            if (event instanceof CreativeEvent) {
                CreativeEvent ce = (CreativeEvent) event;
                details.append("Type: Creative Event\n");
                details.append("Theme: ").append(ce.getTheme()).append("\n");
                details.append("Art Type: ").append(ce.getArtType()).append("\n");
                details.append("Requires Materials: ").append(ce.isRequiresMaterials() ? "Yes" : "No").append("\n");
            } else {
                details.append("Type: Regular Event\n");
            }

            // Show participants
            details.append("\n=== REGISTERED PARTICIPANTS ===\n");
            boolean hasParticipants = false;

            for (Participant p : dataManager.getParticipants()) {
                if (p.getTickets() != null) {
                    for (Ticket t : p.getTickets()) {
                        if (t.getEventId().equals(eventId)) {
                            details.append("• ").append(p.getName()).append(" (ID: ")
                                  .append(p.getParticipantId()).append(")\n");
                            hasParticipants = true;
                        }
                    }
                }
            }

            if (!hasParticipants) {
                details.append("No participants yet.\n");
            }

            JTextArea textArea = new JTextArea(details.toString());
            textArea.setEditable(false);
            textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(500, 400));

            JOptionPane.showMessageDialog(this, scrollPane, "Event Details",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showStatistics() {
        String stats = dataManager.getEventService().getEventStatistics();
        JTextArea textArea = new JTextArea(stats);
        textArea.setEditable(false);

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 300));

        JOptionPane.showMessageDialog(this, scrollPane, "Event Statistics",
                JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void refresh() {
        loadEventData();
    }

    private class EventButtonListener implements ActionListener {
        private String action;

        public EventButtonListener(String action) {
            this.action = action;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            switch (action) {
                case "➕ Add Event":
                    addEvent();
                    break;
                case "✏️ Edit":
                    editEvent();
                    break;
                case "🗑️ Delete":
                    deleteEvent();
                    break;
                case "👁️ View Details":
                    showEventDetails();
                    break;
                case "📊 Statistics":
                    showStatistics();
                    break;
                case "🔄 Refresh":
                    refresh();
                    break;
            }
        }
    }

    // Dialog for adding/editing events
    class EventDialog extends JDialog {
        private boolean saved = false;
        private Event createdEvent;

        private JTextField idField, nameField, dateField, locationField, priceField;
        private JComboBox<String> typeCombo;
        private JTextField themeField, artTypeField;
        private JCheckBox materialsCheckBox;
        private JPanel creativePanel;

        public EventDialog(JFrame parent, String title, Event existingEvent) {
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
                Date date = DateHelper.parseDate(dateField.getText());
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

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid price format.");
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
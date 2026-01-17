package com.eventmanagement.gui;

import com.eventmanagement.DataManager;
import com.eventmanagement.model.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import com.eventmanagement.model.Event;

public class ParticipantPanel extends JPanel implements MainWindow.Refreshable {
    private DataManager dataManager;
    private JTable participantTable;
    private DefaultTableModel tableModel;

    public ParticipantPanel(DataManager dataManager) {
        this.dataManager = dataManager;
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("PARTICIPANT MANAGEMENT");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 102, 204));
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JLabel countLabel =
                new JLabel("Total Participants: " + dataManager.getParticipants().size());
        countLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        headerPanel.add(countLabel, BorderLayout.EAST);

        // Table
        String[] columns = {"ID", "Name", "Email", "Tickets", "Registration Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        participantTable = new JTable(tableModel);
        participantTable.setRowHeight(30);
        JScrollPane scrollPane = new JScrollPane(participantTable);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        String[] buttons = {"➕ Add Participant", "✏️ Edit", "🗑️ Delete", "🎫 View Tickets",
                "📅 Register to Event", "🔄 Refresh"};

        for (String btn : buttons) {
            JButton button = new JButton(btn);
            button.addActionListener(new ParticipantButtonListener(btn));
            buttonPanel.add(button);
        }

        // Add components
        add(headerPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Load data
        loadParticipantData();
    }

    private void loadParticipantData() {
        tableModel.setRowCount(0);

        for (Participant participant : dataManager.getParticipants()) {
            tableModel.addRow(new Object[] {participant.getParticipantId(), participant.getName(),
                    participant.getEmail(), participant.getTicketsBought() + " tickets", "Today" // In
                                                                                                 // real
                                                                                                 // app,
                                                                                                 // store
                                                                                                 // actual
                                                                                                 // date
            });
        }
    }

    private void addParticipant() {
        ParticipantDialog dialog =
                new ParticipantDialog((JFrame) SwingUtilities.getWindowAncestor(this), null);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            Participant p = dialog.getParticipant();
            dataManager.addParticipant(p);
            loadParticipantData();
            JOptionPane.showMessageDialog(this, "Participant added successfully!");
        }
    }

    private void editParticipant() {
        int row = participantTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a participant.");
            return;
        }

        String participantId = (String) tableModel.getValueAt(row, 0);
        Participant participant = dataManager.getParticipantById(participantId);

        ParticipantDialog dialog =
                new ParticipantDialog((JFrame) SwingUtilities.getWindowAncestor(this), participant);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            loadParticipantData();
            JOptionPane.showMessageDialog(this, "Participant updated successfully!");
        }
    }

    private void deleteParticipant() {
        int row = participantTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a participant.");
            return;
        }

        String participantId = (String) tableModel.getValueAt(row, 0);
        String participantName = (String) tableModel.getValueAt(row, 1);

        int confirm =
                JOptionPane.showConfirmDialog(this, "Delete participant: " + participantName + "?",
                        "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            dataManager.getParticipants().removeIf(p -> p.getParticipantId().equals(participantId));
            loadParticipantData();
            JOptionPane.showMessageDialog(this, "Participant deleted successfully!");
        }
    }

    private void viewTickets() {
        int row = participantTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a participant.");
            return;
        }

        String participantId = (String) tableModel.getValueAt(row, 0);
        Participant participant = dataManager.getParticipantById(participantId);

        if (participant != null) {
            StringBuilder sb = new StringBuilder();
            sb.append("Tickets for: ").append(participant.getName()).append("\n\n");

            if (participant.getTickets().isEmpty()) {
                sb.append("No tickets purchased yet.");
            } else {
                for (Ticket ticket : participant.getTickets()) {
                    Event event = dataManager.getEventById(ticket.getEventId());
                    sb.append("🎫 Ticket ID: ").append(ticket.getTicketId()).append("\n");
                    sb.append("   Event: ").append(event != null ? event.getName() : "Unknown")
                            .append("\n");
                    sb.append("   Price: Rp ").append(String.format("%,.0f", ticket.getPrice()))
                            .append("\n");
                    sb.append("   Status: ").append(ticket.isPaid() ? "✅ Paid" : "❌ Unpaid")
                            .append("\n");
                    sb.append("   -------------------\n");
                }
            }

            JTextArea textArea = new JTextArea(sb.toString());
            textArea.setEditable(false);
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(400, 300));

            JOptionPane.showMessageDialog(this, scrollPane, "Participant Tickets",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void registerToEvent() {
        int row = participantTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a participant.");
            return;
        }

        String participantId = (String) tableModel.getValueAt(row, 0);
        Participant participant = dataManager.getParticipantById(participantId);

        if (participant != null) {
            EventSelectionDialog dialog = new EventSelectionDialog(
                    (JFrame) SwingUtilities.getWindowAncestor(this),
                    "Select Event for " + participant.getName(), dataManager.getAllEvents());
            dialog.setVisible(true);

            Event selectedEvent = dialog.getSelectedEvent();
            if (selectedEvent != null) {
                // Create ticket
                Ticket ticket =
                        new Ticket("TKT" + System.currentTimeMillis(), selectedEvent.getEventId(),
                                participantId, new java.util.Date(), selectedEvent.getPrice());

                dataManager.getTicketService().addTicket(ticket);
                participant.addTicket(ticket);

                JOptionPane.showMessageDialog(this,
                        "✅ Registration Successful!\n\n" + "Participant: " + participant.getName()
                                + "\n" + "Event: " + selectedEvent.getName() + "\n" + "Ticket ID: "
                                + ticket.getTicketId() + "\n" + "Amount: Rp "
                                + String.format("%,.0f", selectedEvent.getPrice()) + "\n\n"
                                + "Please complete payment to activate ticket.",
                        "Registration Complete", JOptionPane.INFORMATION_MESSAGE);

                loadParticipantData();
            }
        }
    }

    @Override
    public void refresh() {
        loadParticipantData();
    }

    private class ParticipantButtonListener implements ActionListener {
        private String action;

        public ParticipantButtonListener(String action) {
            this.action = action;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            switch (action) {
                case "➕ Add Participant":
                    addParticipant();
                    break;
                case "✏️ Edit":
                    editParticipant();
                    break;
                case "🗑️ Delete":
                    deleteParticipant();
                    break;
                case "🎫 View Tickets":
                    viewTickets();
                    break;
                case "📅 Register to Event":
                    registerToEvent();
                    break;
                case "🔄 Refresh":
                    refresh();
                    break;
            }
        }
    }

    class ParticipantDialog extends JDialog {
        private boolean saved = false;
        private Participant participant;
        private JTextField idField, nameField, emailField;

        public ParticipantDialog(JFrame parent, Participant existingParticipant) {
            super(parent, existingParticipant == null ? "Add Participant" : "Edit Participant",
                    true);
            setSize(400, 300);
            setLocationRelativeTo(parent);

            participant = existingParticipant;
            initComponents();

            JButton saveButton = new JButton("Save");
            JButton cancelButton = new JButton("Cancel");

            saveButton.addActionListener(e -> saveParticipant());
            cancelButton.addActionListener(e -> dispose());

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            buttonPanel.add(saveButton);
            buttonPanel.add(cancelButton);

            setLayout(new BorderLayout());
            add(createFormPanel(), BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);
        }

        private void initComponents() {
            idField = new JTextField(20);
            nameField = new JTextField(20);
            emailField = new JTextField(20);

            if (participant != null) {
                idField.setText(participant.getParticipantId());
                nameField.setText(participant.getName());
                emailField.setText(participant.getEmail());
                idField.setEditable(false); // Can't change ID for existing
            } else {
                idField.setText("P" + (dataManager.getParticipants().size() + 100));
            }
        }

        private JPanel createFormPanel() {
            JPanel panel = new JPanel(new GridLayout(3, 2, 15, 15));
            panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

            panel.add(new JLabel("Participant ID:"));
            panel.add(idField);

            panel.add(new JLabel("Full Name:"));
            panel.add(nameField);

            panel.add(new JLabel("Email:"));
            panel.add(emailField);

            return panel;
        }

        private void saveParticipant() {
            if (idField.getText().isEmpty() || nameField.getText().isEmpty()
                    || emailField.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields.");
                return;
            }

            if (!emailField.getText().contains("@")) {
                JOptionPane.showMessageDialog(this, "Please enter a valid email.");
                return;
            }

            participant =
                    new Participant(idField.getText(), emailField.getText(), nameField.getText());
            saved = true;
            dispose();
        }

        public boolean isSaved() {
            return saved;
        }

        public Participant getParticipant() {
            return participant;
        }
    }

    class EventSelectionDialog extends JDialog {
        private Event selectedEvent;
        private JList<String> eventList;

        public EventSelectionDialog(JFrame parent, String title, java.util.List<Event> events) {
            super(parent, title, true);
            setSize(400, 300);
            setLocationRelativeTo(parent);

            DefaultListModel<String> listModel = new DefaultListModel<>();
            for (Event event : events) {
                listModel.addElement(event.getName() + " - " + event.getLocation() + " - Rp "
                        + String.format("%,.0f", event.getPrice()));
            }

            eventList = new JList<>(listModel);
            JScrollPane scrollPane = new JScrollPane(eventList);

            JButton selectButton = new JButton("Select");
            JButton cancelButton = new JButton("Cancel");

            selectButton.addActionListener(e -> {
                int index = eventList.getSelectedIndex();
                if (index != -1) {
                    selectedEvent = events.get(index);
                    dispose();
                }
            });

            cancelButton.addActionListener(e -> dispose());

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            buttonPanel.add(selectButton);
            buttonPanel.add(cancelButton);

            setLayout(new BorderLayout());
            add(new JLabel("Select an event:"), BorderLayout.NORTH);
            add(scrollPane, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);
        }

        public Event getSelectedEvent() {
            return selectedEvent;
        }
    }
}

package com.eventmanagement.gui;

import com.eventmanagement.DataManager;
import com.eventmanagement.util.QRGenerator;
import com.eventmanagement.model.Ticket;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;

public class TicketPanel extends JPanel implements MainWindow.Refreshable {
    private DataManager dataManager;
    private JTable ticketTable;
    private DefaultTableModel tableModel;

    public TicketPanel(DataManager dataManager) {
        this.dataManager = dataManager;
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("TICKET MANAGEMENT");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 102, 204));
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JLabel countLabel = new JLabel(
                "Total Tickets: " + dataManager.getTicketService().getAllTickets().size());
        countLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        headerPanel.add(countLabel, BorderLayout.EAST);

        // Table
        String[] columns = {"Ticket ID", "Event ID", "Participant ID", "Amount", "Status", "Valid"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        ticketTable = new JTable(tableModel);
        ticketTable.setRowHeight(30);
        JScrollPane scrollPane = new JScrollPane(ticketTable);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        String[] buttons = {"🎫 Generate QR", "✅ Validate", "👁️ View Details", "💰 Mark as Paid",
                "📊 Statistics", "🔄 Refresh"};

        for (String btn : buttons) {
            JButton button = new JButton(btn);
            button.addActionListener(new TicketButtonListener(btn));
            buttonPanel.add(button);
        }

        // Add components
        add(headerPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Load data
        loadTicketData();
    }

    private void loadTicketData() {
        tableModel.setRowCount(0);

        for (Ticket ticket : dataManager.getTicketService().getAllTickets()) {
            tableModel.addRow(new Object[] {ticket.getTicketId(), ticket.getEventId(),
                    ticket.getParticipantId(), "Rp " + String.format("%,.0f", ticket.getPrice()),
                    ticket.isPaid() ? "✅ Paid" : "❌ Unpaid",
                    ticket.isValid() ? "✅ Valid" : "❌ Invalid"});
        }
    }

    private void generateQR() {
        int row = ticketTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a ticket.");
            return;
        }

        String ticketId = (String) tableModel.getValueAt(row, 0);
        String qrCode = QRGenerator.generateQRCode(ticketId);

        JTextArea qrArea = new JTextArea(qrCode);
        qrArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        qrArea.setEditable(false);

        JScrollPane scrollPane = new JScrollPane(qrArea);
        scrollPane.setPreferredSize(new Dimension(500, 400));

        JOptionPane.showMessageDialog(this, scrollPane, "QR Code for Ticket: " + ticketId,
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void validateTicket() {
        String ticketId = JOptionPane.showInputDialog(this, "Enter Ticket ID to validate:");
        if (ticketId != null && !ticketId.trim().isEmpty()) {
            boolean isValid = dataManager.getTicketService().validateTicket(ticketId);

            if (isValid) {
                JOptionPane.showMessageDialog(this,
                        "✅ Ticket is VALID\n\n" + "Ticket ID: " + ticketId + "\n"
                                + "Status: Can be used for entry",
                        "Validation Result", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "❌ Ticket is INVALID\n\n" + "Ticket ID: " + ticketId + "\n"
                                + "Reason: Not found or not paid",
                        "Validation Result", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void viewTicketDetails() {
        int row = ticketTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a ticket.");
            return;
        }

        String ticketId = (String) tableModel.getValueAt(row, 0);
        Ticket ticket = dataManager.getTicketService().getTicketById(ticketId);

        if (ticket != null) {
            String details = "=== TICKET DETAILS ===\n\n" + "Ticket ID: " + ticket.getTicketId()
                    + "\n" + "Event ID: " + ticket.getEventId() + "\n" + "Participant ID: "
                    + ticket.getParticipantId() + "\n" + "Purchase Date: "
                    + ticket.getPurchaseDate() + "\n" + "Price: Rp "
                    + String.format("%,.0f", ticket.getPrice()) + "\n" + "Payment Status: "
                    + (ticket.isPaid() ? "✅ Paid" : "❌ Unpaid") + "\n" + "Valid: "
                    + (ticket.isValid() ? "✅ Yes" : "❌ No") + "\n\n" + "QR Code Hash: "
                    + ticket.generateQR();

            JTextArea textArea = new JTextArea(details);
            textArea.setEditable(false);
            textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(400, 300));

            JOptionPane.showMessageDialog(this, scrollPane, "Ticket Details",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void markAsPaid() {
        int row = ticketTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a ticket.");
            return;
        }

        String ticketId = (String) tableModel.getValueAt(row, 0);
        Ticket ticket = dataManager.getTicketService().getTicketById(ticketId);

        if (ticket != null) {
            ticket.setPaid(true);
            loadTicketData();
            JOptionPane.showMessageDialog(this, "Ticket marked as paid successfully!");
        }
    }

    private void showStatistics() {
        String stats = dataManager.getTicketService().getTicketStatistics();
        JOptionPane.showMessageDialog(this, stats, "Ticket Statistics",
                JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void refresh() {
        loadTicketData();
    }

    private class TicketButtonListener implements ActionListener {
        private String action;

        public TicketButtonListener(String action) {
            this.action = action;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            switch (action) {
                case "🎫 Generate QR":
                    generateQR();
                    break;
                case "✅ Validate":
                    validateTicket();
                    break;
                case "👁️ View Details":
                    viewTicketDetails();
                    break;
                case "💰 Mark as Paid":
                    markAsPaid();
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
}

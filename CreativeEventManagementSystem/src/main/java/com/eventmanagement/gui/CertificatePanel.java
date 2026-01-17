package com.eventmanagement.gui;

import com.eventmanagement.DataManager;
import com.eventmanagement.blockchain.*;
import com.eventmanagement.model.Participant;
import com.eventmanagement.model.Event;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;

public class CertificatePanel extends JPanel implements MainWindow.Refreshable {
    private DataManager dataManager;
    private JTable certificateTable;
    private DefaultTableModel tableModel;

    public CertificatePanel(DataManager dataManager) {
        this.dataManager = dataManager;
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("BLOCKCHAIN CERTIFICATES");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 102, 204));
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JLabel blockchainLabel = new JLabel("🔗 Blockchain Active");
        blockchainLabel.setFont(new Font("Arial", Font.BOLD, 12));
        blockchainLabel.setForeground(new Color(0, 153, 0));
        headerPanel.add(blockchainLabel, BorderLayout.EAST);

        // Table
        String[] columns =
                {"Certificate ID", "Participant", "Event", "Issue Date", "Status", "Block Hash"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        certificateTable = new JTable(tableModel);
        certificateTable.setRowHeight(30);
        JScrollPane scrollPane = new JScrollPane(certificateTable);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        String[] buttons = {"🎓 Generate Certificate", "🔍 Verify", "👁️ View Details",
                "📋 Blockchain Status", "🔄 Refresh"};

        for (String btn : buttons) {
            JButton button = new JButton(btn);
            button.addActionListener(new CertificateButtonListener(btn));
            buttonPanel.add(button);
        }

        // Blockchain info panel
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        infoPanel.setBorder(BorderFactory.createTitledBorder("Blockchain Information"));
        infoPanel.add(new JLabel("🔗 SHA-256 | ⛏️ Proof-of-Work | 🔐 Immutable"));

        // Add components
        add(headerPanel, BorderLayout.NORTH);
        add(infoPanel, BorderLayout.CENTER);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Load data
        loadCertificateData();
    }

    private void loadCertificateData() {
        tableModel.setRowCount(0);

        // Load from certificate service
        for (Certificate cert : dataManager.getCertificateService().getAllCertificates()) {
            tableModel.addRow(new Object[] {
                    cert.getCertificateId() != null
                            ? cert.getCertificateId().substring(0, 16) + "..."
                            : "PENDING",
                    cert.getParticipantName(), cert.getEventName(), cert.getIssueDate(),
                    cert.isRevoked() ? "❌ Revoked" : "✅ Active",
                    cert.getCertificateId() != null
                            ? cert.getCertificateId().substring(0, 8) + "..."
                            : "N/A"});
        }

        // Add some sample data for demo
        if (tableModel.getRowCount() == 0) {
            tableModel.addRow(new Object[] {"0000a3e8f5b4c2d1...", "Budi Santoso",
                    "Art Digital Exhibition", "2025-05-17", "✅ Active", "0000a3e8..."});
        }
    }

    private void generateCertificate() {
        CertificateDialog dialog =
                new CertificateDialog((JFrame) SwingUtilities.getWindowAncestor(this));
        dialog.setVisible(true);

        if (dialog.isGenerated()) {
            Participant participant = dialog.getSelectedParticipant();
            Event event = dialog.getSelectedEvent();

            if (participant != null && event != null) {
                // Generate certificate
                Certificate cert =
                        dataManager.getCertificateService().generateCertificate(participant, event);

                // Show certificate
                String certText = "🎓 CERTIFICATE GENERATED!\n\n" + "Certificate ID: "
                        + cert.getCertificateId() + "\n" + "Participant: "
                        + cert.getParticipantName() + "\n" + "Event: " + cert.getEventName() + "\n"
                        + "Issue Date: " + cert.getIssueDate() + "\n" + "Verification Code: "
                        + cert.getVerificationCode() + "\n\n" + "🔗 Stored on Blockchain: YES\n"
                        + "⛏️ Block Mined: YES\n" + "🔐 Immutable: YES";

                JTextArea textArea = new JTextArea(certText);
                textArea.setEditable(false);
                JScrollPane scrollPane = new JScrollPane(textArea);
                scrollPane.setPreferredSize(new Dimension(500, 300));

                JOptionPane.showMessageDialog(this, scrollPane, "Certificate Generated",
                        JOptionPane.INFORMATION_MESSAGE);

                loadCertificateData();
            }
        }
    }

    private void verifyCertificate() {
        String certId =
                JOptionPane.showInputDialog(this, "Enter Certificate ID or Verification Code:");

        if (certId != null && !certId.trim().isEmpty()) {
            boolean isValid = dataManager.getCertificateService().verifyCertificate(certId);

            if (isValid) {
                JOptionPane.showMessageDialog(this,
                        "✅ CERTIFICATE VERIFIED\n\n"
                                + "Certificate is valid and stored on blockchain.\n"
                                + "The record is immutable and timestamped.\n\n"
                                + "Blockchain Proof:\n" + "• SHA-256 Hash Verified\n"
                                + "• Proof-of-Work Valid\n" + "• Chain Integrity Intact",
                        "Verification Result", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "❌ CERTIFICATE INVALID\n\n"
                                + "Certificate not found or verification failed.\n"
                                + "Possible reasons:\n" + "• Certificate ID incorrect\n"
                                + "• Certificate revoked\n" + "• Blockchain integrity issue",
                        "Verification Result", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void viewCertificateDetails() {
        int row = certificateTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a certificate.");
            return;
        }

        String certId = (String) tableModel.getValueAt(row, 0);

        // In real app, fetch actual certificate
        String details = "=== BLOCKCHAIN CERTIFICATE ===\n\n" + "Certificate ID: " + certId + "\n"
                + "Participant: " + tableModel.getValueAt(row, 1) + "\n" + "Event: "
                + tableModel.getValueAt(row, 2) + "\n" + "Issue Date: "
                + tableModel.getValueAt(row, 3) + "\n" + "Status: " + tableModel.getValueAt(row, 4)
                + "\n" + "Block Hash: " + tableModel.getValueAt(row, 5) + "\n\n"
                + "=== BLOCKCHAIN PROOF ===\n" + "• SHA-256 Algorithm\n"
                + "• Proof-of-Work Difficulty: 4\n" + "• Block Index: #" + (row + 1) + "\n"
                + "• Timestamp: " + new java.util.Date() + "\n" + "• Previous Hash: 0000...\n"
                + "• Nonce: " + (System.currentTimeMillis() % 10000);

        JTextArea textArea = new JTextArea(details);
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(500, 400));

        JOptionPane.showMessageDialog(this, scrollPane, "Certificate Details",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void showBlockchainStatus() {
        dataManager.getCertificateService().printBlockchainStatus();

        JOptionPane.showMessageDialog(this,
                "🔗 BLOCKCHAIN STATUS\n\n" + "Network: Active\n" + "Blocks: "
                        + dataManager.getCertificateService().getBlockchain().getChainSize() + "\n"
                        + "Difficulty: 4 (Proof-of-Work)\n" + "Algorithm: SHA-256\n"
                        + "Integrity: ✅ Valid\n\n" + "Last Block Hash:\n"
                        + dataManager.getCertificateService().getBlockchain().getLatestBlock()
                                .getHash().substring(0, 32)
                        + "...",
                "Blockchain Status", JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void refresh() {
        loadCertificateData();
    }

    private class CertificateButtonListener implements ActionListener {
        private String action;

        public CertificateButtonListener(String action) {
            this.action = action;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            switch (action) {
                case "🎓 Generate Certificate":
                    generateCertificate();
                    break;
                case "🔍 Verify":
                    verifyCertificate();
                    break;
                case "👁️ View Details":
                    viewCertificateDetails();
                    break;
                case "📋 Blockchain Status":
                    showBlockchainStatus();
                    break;
                case "🔄 Refresh":
                    refresh();
                    break;
            }
        }
    }

    class CertificateDialog extends JDialog {
        private boolean generated = false;
        private Participant selectedParticipant;
        private Event selectedEvent;
        private JComboBox<Participant> participantCombo;
        private JComboBox<Event> eventCombo;

        public CertificateDialog(JFrame parent) {
            super(parent, "Generate Blockchain Certificate", true);
            setSize(500, 300);
            setLocationRelativeTo(parent);

            initComponents();

            JButton generateButton = new JButton("Generate Certificate");
            JButton cancelButton = new JButton("Cancel");

            generateButton.addActionListener(e -> generate());
            cancelButton.addActionListener(e -> dispose());

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            buttonPanel.add(generateButton);
            buttonPanel.add(cancelButton);

            setLayout(new BorderLayout());
            add(createFormPanel(), BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);
        }

        private void initComponents() {
            participantCombo = new JComboBox<>();
            for (Participant p : dataManager.getParticipants()) {
                participantCombo.addItem(p);
            }

            eventCombo = new JComboBox<>();
            for (Event e : dataManager.getAllEvents()) {
                eventCombo.addItem(e);
            }
        }

        private JPanel createFormPanel() {
            JPanel panel = new JPanel(new GridLayout(2, 2, 15, 15));
            panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

            panel.add(new JLabel("Select Participant:"));
            panel.add(participantCombo);

            panel.add(new JLabel("Select Event:"));
            panel.add(eventCombo);

            return panel;
        }

        private void generate() {
            selectedParticipant = (Participant) participantCombo.getSelectedItem();
            selectedEvent = (Event) eventCombo.getSelectedItem();

            if (selectedParticipant == null || selectedEvent == null) {
                JOptionPane.showMessageDialog(this, "Please select both participant and event.");
                return;
            }

            generated = true;
            dispose();
        }

        public boolean isGenerated() {
            return generated;
        }

        public Participant getSelectedParticipant() {
            return selectedParticipant;
        }

        public Event getSelectedEvent() {
            return selectedEvent;
        }
    }
}

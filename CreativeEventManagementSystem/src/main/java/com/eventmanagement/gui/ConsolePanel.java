package com.eventmanagement.gui;

import com.eventmanagement.DataManager;
import javax.swing.*;
import java.awt.*;
import java.io.PrintStream;
import java.io.ByteArrayOutputStream;

public class ConsolePanel extends JPanel implements MainWindow.Refreshable {
    private JTextArea consoleArea;
    private JTextField commandField;
    private DataManager dataManager;
    private ByteArrayOutputStream baos;
    private PrintStream printStream;

    public ConsolePanel(DataManager dataManager) {
        this.dataManager = dataManager;
        setLayout(new BorderLayout());

        // Create console area
        consoleArea = new JTextArea();
        consoleArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        consoleArea.setBackground(Color.BLACK);
        consoleArea.setForeground(Color.GREEN);
        consoleArea.setEditable(false);
        consoleArea.setCaretColor(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(consoleArea);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

        // Create command panel
        JPanel commandPanel = new JPanel(new BorderLayout());
        commandPanel.setBorder(BorderFactory.createTitledBorder("Command Input"));

        commandField = new JTextField();
        commandField.setFont(new Font("Monospaced", Font.PLAIN, 14));
        commandField.addActionListener(e -> executeCommand());

        JButton executeButton = new JButton("Execute");
        executeButton.addActionListener(e -> executeCommand());

        commandPanel.add(commandField, BorderLayout.CENTER);
        commandPanel.add(executeButton, BorderLayout.EAST);

        // Create button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        String[] commands = {"view events", "view participants", "view tickets", "view payments",
                "view certificates", "stats", "clear", "help"};

        for (String cmd : commands) {
            JButton cmdButton = new JButton(cmd);
            cmdButton.addActionListener(e -> {
                commandField.setText(cmd);
                executeCommand();
            });
            buttonPanel.add(cmdButton);
        }

        JButton clearButton = new JButton("Clear Console");
        clearButton.addActionListener(e -> consoleArea.setText(""));
        buttonPanel.add(clearButton);

        // Redirect System.out to console
        redirectSystemOut();

        // Initial message
        printWelcomeMessage();

        // Add components
        add(scrollPane, BorderLayout.CENTER);
        add(commandPanel, BorderLayout.SOUTH);
        add(buttonPanel, BorderLayout.NORTH);
    }

    private void redirectSystemOut() {
        baos = new ByteArrayOutputStream() {
            @Override
            public synchronized void write(byte[] b, int off, int len) {
                super.write(b, off, len);
                String text = this.toString();
                consoleArea.append(text);
                this.reset();
            }
        };

        printStream = new PrintStream(baos, true);
        System.setOut(printStream);
        System.setErr(printStream);
    }

    private void printWelcomeMessage() {
        consoleArea.append("========================================\n");
        consoleArea.append("  CREATIVE EVENT MANAGEMENT SYSTEM\n");
        consoleArea.append("           GUI CONSOLE MODE\n");
        consoleArea.append("========================================\n");
        consoleArea.append("Type 'help' for available commands\n");
        consoleArea.append("========================================\n\n");
    }

    private void executeCommand() {
        String command = commandField.getText().trim().toLowerCase();
        commandField.setText("");

        consoleArea.append("> " + command + "\n");

        switch (command) {
            case "view events":
                viewEvents();
                break;
            case "view participants":
                viewParticipants();
                break;
            case "view tickets":
                viewTickets();
                break;
            case "view payments":
                viewPayments();
                break;
            case "view certificates":
                viewCertificates();
                break;
            case "stats":
                showStats();
                break;
            case "clear":
                consoleArea.setText("");
                printWelcomeMessage();
                break;
            case "help":
                showHelp();
                break;
            default:
                consoleArea.append("Unknown command. Type 'help' for available commands.\n");
        }

        consoleArea.append("\n");
        consoleArea.setCaretPosition(consoleArea.getDocument().getLength());
    }

    private void viewEvents() {
        consoleArea.append("=== ALL EVENTS ===\n");
        dataManager.getAllEvents().forEach(event -> {
            consoleArea.append("ID: " + event.getEventId() + "\n");
            consoleArea.append("Name: " + event.getName() + "\n");
            consoleArea.append("Location: " + event.getLocation() + "\n");
            consoleArea.append("Price: Rp " + event.getPrice() + "\n");
            consoleArea.append("-------------------\n");
        });
    }

    private void viewParticipants() {
        consoleArea.append("=== ALL PARTICIPANTS ===\n");
        dataManager.getParticipants().forEach(participant -> {
            consoleArea.append("ID: " + participant.getParticipantId() + "\n");
            consoleArea.append("Name: " + participant.getName() + "\n");
            consoleArea.append("Email: " + participant.getEmail() + "\n");
            consoleArea.append("Tickets Bought: " + participant.getTicketsBought() + "\n");
            consoleArea.append("-------------------\n");
        });
    }

    private void viewTickets() {
        consoleArea.append("=== TICKET SERVICE STATUS ===\n");
        consoleArea.append("Tickets in system: "
                + dataManager.getTicketService().getAllTickets().size() + "\n");
    }

    private void viewPayments() {
        consoleArea.append("=== PAYMENT SERVICE STATUS ===\n");
        consoleArea.append("Successful payments: "
                + dataManager.getPaymentService().getSuccessfulPayments().size() + "\n");
    }

    private void viewCertificates() {
        consoleArea.append("=== CERTIFICATE SERVICE STATUS ===\n");
        consoleArea.append("Blockchain active: Yes\n");
        consoleArea.append("Certificate service initialized\n");
    }

    private void showStats() {
        consoleArea.append("=== SYSTEM STATISTICS ===\n");
        consoleArea.append(dataManager.getStatistics() + "\n");
    }

    private void showHelp() {
        consoleArea.append("=== AVAILABLE COMMANDS ===\n");
        consoleArea.append("view events      - Show all events\n");
        consoleArea.append("view participants- Show all participants\n");
        consoleArea.append("view tickets     - Show ticket status\n");
        consoleArea.append("view payments    - Show payment status\n");
        consoleArea.append("view certificates- Show certificate status\n");
        consoleArea.append("stats            - Show system statistics\n");
        consoleArea.append("clear            - Clear console\n");
        consoleArea.append("help             - Show this help\n");
    }

    @Override
    public void refresh() {
        consoleArea.append("[System] Console refreshed at " + new java.util.Date() + "\n");
    }
}

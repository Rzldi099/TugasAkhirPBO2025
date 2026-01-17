package com.eventmanagement.gui;

import com.eventmanagement.DataManager;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;

public class PaymentPanel extends JPanel implements MainWindow.Refreshable {
    private DataManager dataManager;
    private JTable paymentTable;
    private DefaultTableModel tableModel;

    public PaymentPanel(DataManager dataManager) {
        this.dataManager = dataManager;
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("PAYMENT PROCESSING");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 102, 204));
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JLabel countLabel = new JLabel("Total Payments: "
                + dataManager.getPaymentService().getSuccessfulPayments().size());
        countLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        headerPanel.add(countLabel, BorderLayout.EAST);

        // Table
        String[] columns = {"Ticket ID", "Amount", "Method", "Status", "Transaction ID", "Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        paymentTable = new JTable(tableModel);
        paymentTable.setRowHeight(30);
        JScrollPane scrollPane = new JScrollPane(paymentTable);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        String[] buttons = {"💳 Process Payment", "📄 View Receipt", "↩️ Refund", "📊 Statistics",
                "🔄 Refresh"};

        for (String btn : buttons) {
            JButton button = new JButton(btn);
            button.addActionListener(new PaymentButtonListener(btn));
            buttonPanel.add(button);
        }

        // Add components
        add(headerPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Load data
        loadPaymentData();
    }

    private void loadPaymentData() {
        tableModel.setRowCount(0);

        // This is simplified - in real app, you'd store payment records
        // For demo, we'll create some dummy data
        tableModel.addRow(new Object[] {"TKT001", "Rp 150,000", "Credit Card", "✅ Success",
                "CC12345", "2025-05-01"});
        tableModel.addRow(new Object[] {"TKT002", "Rp 250,000", "E-Wallet", "✅ Success", "EW67890",
                "2025-05-02"});
        tableModel.addRow(new Object[] {"TKT003", "Rp 75,000", "Credit Card", "⏳ Pending",
                "CC54321", "2025-05-03"});
    }

    private void processPayment() {
        PaymentMethodDialog dialog =
                new PaymentMethodDialog((JFrame) SwingUtilities.getWindowAncestor(this));
        dialog.setVisible(true);

        if (dialog.isProcessed()) {
            // In real implementation, you would process the payment here
            loadPaymentData();
        }
    }

    private void viewReceipt() {
        int row = paymentTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a payment.");
            return;
        }

        String ticketId = (String) tableModel.getValueAt(row, 0);
        String amount = (String) tableModel.getValueAt(row, 1);
        String method = (String) tableModel.getValueAt(row, 2);
        String transId = (String) tableModel.getValueAt(row, 4);
        String date = (String) tableModel.getValueAt(row, 5);

        String receipt = "=== PAYMENT RECEIPT ===\n\n" + "Transaction ID: " + transId + "\n"
                + "Ticket ID: " + ticketId + "\n" + "Amount: " + amount + "\n" + "Method: " + method
                + "\n" + "Date: " + date + "\n" + "Status: PAID\n\n"
                + "Thank you for your payment!\n" + "=================================";

        JTextArea textArea = new JTextArea(receipt);
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 300));

        JOptionPane.showMessageDialog(this, scrollPane, "Payment Receipt",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void refundPayment() {
        int row = paymentTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a payment to refund.");
            return;
        }

        String ticketId = (String) tableModel.getValueAt(row, 0);
        String amount = (String) tableModel.getValueAt(row, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Refund payment for ticket " + ticketId + "?\nAmount: " + amount, "Confirm Refund",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            // In real implementation, process refund here
            JOptionPane.showMessageDialog(this, "Refund processed successfully!");
        }
    }

    private void showStatistics() {
        String stats = dataManager.getPaymentService().getPaymentStatistics();
        JOptionPane.showMessageDialog(this, stats, "Payment Statistics",
                JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void refresh() {
        loadPaymentData();
    }

    private class PaymentButtonListener implements ActionListener {
        private String action;

        public PaymentButtonListener(String action) {
            this.action = action;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            switch (action) {
                case "💳 Process Payment":
                    processPayment();
                    break;
                case "📄 View Receipt":
                    viewReceipt();
                    break;
                case "↩️ Refund":
                    refundPayment();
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

    class PaymentMethodDialog extends JDialog {
        private boolean processed = false;
        private JTabbedPane tabbedPane;
        private JTextField cardNumber, cardHolder, expiry, cvv;
        private JComboBox<String> walletType;
        private JTextField phoneNumber;
        private JTextField amountField;

        public PaymentMethodDialog(JFrame parent) {
            super(parent, "Process Payment", true);
            setSize(500, 600);
            setLocationRelativeTo(parent);

            initComponents();

            JButton processButton = new JButton("Process Payment");
            JButton cancelButton = new JButton("Cancel");

            processButton.addActionListener(e -> processPayment());
            cancelButton.addActionListener(e -> dispose());

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            buttonPanel.add(processButton);
            buttonPanel.add(cancelButton);

            setLayout(new BorderLayout());
            add(createAmountPanel(), BorderLayout.NORTH);
            add(tabbedPane, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);
        }

        private void initComponents() {
            tabbedPane = new JTabbedPane();

            // Credit Card Tab
            JPanel ccPanel = new JPanel(new GridLayout(4, 2, 10, 10));
            ccPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

            cardNumber = new JTextField();
            cardHolder = new JTextField();
            expiry = new JTextField();
            cvv = new JTextField();

            ccPanel.add(new JLabel("Card Number:"));
            ccPanel.add(cardNumber);
            ccPanel.add(new JLabel("Card Holder:"));
            ccPanel.add(cardHolder);
            ccPanel.add(new JLabel("Expiry (MM/YY):"));
            ccPanel.add(expiry);
            ccPanel.add(new JLabel("CVV:"));
            ccPanel.add(cvv);

            tabbedPane.addTab("💳 Credit Card", ccPanel);

            // E-Wallet Tab
            JPanel ewPanel = new JPanel(new GridLayout(3, 2, 10, 10));
            ewPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

            walletType = new JComboBox<>(new String[] {"OVO", "Gopay", "Dana", "ShopeePay"});
            phoneNumber = new JTextField();

            ewPanel.add(new JLabel("Wallet Type:"));
            ewPanel.add(walletType);
            ewPanel.add(new JLabel("Phone Number:"));
            ewPanel.add(phoneNumber);
            ewPanel.add(new JLabel(""));
            ewPanel.add(new JLabel(""));

            tabbedPane.addTab("📱 E-Wallet", ewPanel);
        }

        private JPanel createAmountPanel() {
            JPanel panel = new JPanel(new FlowLayout());
            panel.setBorder(BorderFactory.createTitledBorder("Payment Amount"));

            amountField = new JTextField(15);
            amountField.setText("150000");

            panel.add(new JLabel("Amount: Rp"));
            panel.add(amountField);

            return panel;
        }

        private void processPayment() {
            try {
                double amount = Double.parseDouble(amountField.getText());

                if (amount <= 0) {
                    JOptionPane.showMessageDialog(this, "Amount must be greater than 0.");
                    return;
                }

                // Simulate payment processing
                JOptionPane.showMessageDialog(this,
                        "✅ Payment Successful!\n\n" + "Amount: Rp " + String.format("%,.0f", amount)
                                + "\n" + "Method: "
                                + (tabbedPane.getSelectedIndex() == 0 ? "Credit Card" : "E-Wallet")
                                + "\n" + "Transaction ID: TXN" + System.currentTimeMillis(),
                        "Payment Complete", JOptionPane.INFORMATION_MESSAGE);

                processed = true;
                dispose();

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Please enter a valid amount.");
            }
        }

        public boolean isProcessed() {
            return processed;
        }
    }
}

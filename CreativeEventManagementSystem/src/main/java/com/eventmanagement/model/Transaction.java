package com.eventmanagement.model;

import java.util.Date;

public class Transaction {
    private String transactionId;
    private String description;
    private double amount;
    private Date timestamp;
    private String participantName;
    private String status; // SUCCESS, PENDING, FAILED

    public Transaction(String transactionId, String description, double amount, Date timestamp,
            String participantName, String status) {
        this.transactionId = transactionId;
        this.description = description;
        this.amount = amount;
        this.timestamp = timestamp;
        this.participantName = participantName;
        this.status = status;
    }

    // Getters and Setters
    public String getTransactionId() {
        return transactionId;
    }

    public String getDescription() {
        return description;
    }

    public double getAmount() {
        return amount;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public String getParticipantName() {
        return participantName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

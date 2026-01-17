package com.eventmanagement.blockchain;

import java.util.Date;

/**
 * Kelas Certificate untuk sertifikat digital Akan disimpan dalam blockchain sebagai data blok
 */
public class Certificate {
    private String certificateId; // Hash dari block yang menyimpan sertifikat
    private String participantId;
    private String participantName;
    private String eventId;
    private String eventName;
    private Date issueDate;
    private Date eventDate;
    private String certificateType; // Participation, Excellence, Completion
    private String verificationCode;
    private boolean revoked;

    public Certificate(String participantId, String participantName, String eventId,
            String eventName, Date eventDate) {
        this.participantId = participantId;
        this.participantName = participantName;
        this.eventId = eventId;
        this.eventName = eventName;
        this.eventDate = eventDate;
        this.issueDate = new Date();
        this.certificateType = "Certificate of Participation";
        this.verificationCode = generateVerificationCode();
        this.revoked = false;
    }

    // Generate verification code unik
    private String generateVerificationCode() {
        return "CERT-" + participantId.substring(Math.max(0, participantId.length() - 4)) + "-"
                + eventId.substring(Math.max(0, eventId.length() - 4)) + "-"
                + System.currentTimeMillis() % 10000;
    }

    // Convert certificate ke format JSON untuk disimpan di blockchain
    public String toJson() {
        return String.format(
                "{ " + "\"certificateId\": \"%s\", " + "\"participantId\": \"%s\", "
                        + "\"participantName\": \"%s\", " + "\"eventId\": \"%s\", "
                        + "\"eventName\": \"%s\", " + "\"issueDate\": \"%s\", "
                        + "\"eventDate\": \"%s\", " + "\"certificateType\": \"%s\", "
                        + "\"verificationCode\": \"%s\", " + "\"revoked\": %s " + "}",
                certificateId, participantId, participantName, eventId, eventName,
                issueDate.toString(), eventDate.toString(), certificateType, verificationCode,
                revoked);
    }

    // Parse dari JSON string
    public static Certificate fromJson(String json) {
        // Simple JSON parsing (untuk demo)
        // Dalam implementasi real, gunakan library seperti Gson
        try {
            String[] parts = json.replace("{", "").replace("}", "").split(",");
            Certificate cert = new Certificate(extractValue(parts[1]), // participantId
                    extractValue(parts[2]), // participantName
                    extractValue(parts[3]), // eventId
                    extractValue(parts[4]), // eventName
                    new Date() // eventDate - simplified
            );
            cert.certificateId = extractValue(parts[0]);
            cert.verificationCode = extractValue(parts[8]);
            cert.revoked = Boolean.parseBoolean(extractValue(parts[9]));
            return cert;
        } catch (Exception e) {
            return null;
        }
    }

    private static String extractValue(String part) {
        return part.split(":")[1].replace("\"", "").trim();
    }

    // Getters
    public String getCertificateId() {
        return certificateId;
    }

    public String getParticipantId() {
        return participantId;
    }

    public String getParticipantName() {
        return participantName;
    }

    public String getEventId() {
        return eventId;
    }

    public String getEventName() {
        return eventName;
    }

    public Date getIssueDate() {
        return issueDate;
    }

    public Date getEventDate() {
        return eventDate;
    }

    public String getCertificateType() {
        return certificateType;
    }

    public String getVerificationCode() {
        return verificationCode;
    }

    public boolean isRevoked() {
        return revoked;
    }

    // Setter untuk certificateId (akan di-set setelah mining)
    public void setCertificateId(String certificateId) {
        this.certificateId = certificateId;
    }

    // Revoke certificate
    public void revoke() {
        this.revoked = true;
    }

    @Override
    public String toString() {
        return String.format(
                "🎓 CERTIFICATE OF PARTICIPATION\n" + "==============================\n"
                        + "Participant: %s\n" + "Event: %s\n" + "Event Date: %s\n"
                        + "Certificate ID: %s\n" + "Verification Code: %s\n" + "Issue Date: %s\n"
                        + "Status: %s\n" + "Blockchain Verified: ✅ IMMUTABLE",
                participantName, eventName, eventDate,
                certificateId != null ? certificateId.substring(0, 16) + "..." : "PENDING",
                verificationCode, issueDate, revoked ? "❌ REVOKED" : "✅ ACTIVE");
    }
}

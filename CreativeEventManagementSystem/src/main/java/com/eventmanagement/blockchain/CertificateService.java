package com.eventmanagement.blockchain;

import com.eventmanagement.model.Event;
import com.eventmanagement.model.Participant;
import java.util.*;

/**
 * Service untuk mengelola sertifikat digital dengan blockchain
 */
public class CertificateService {
    private Blockchain blockchain;
    private Map<String, Certificate> certificateRegistry; // Map certificateId -> Certificate
    private Map<String, List<String>> participantCertificates; // Map participantId -> List of
                                                               // certificateIds
    private Map<String, List<String>> eventCertificates; // Map eventId -> List of certificateIds

    // Singleton instance
    private static CertificateService instance;

    private CertificateService() {
        this.blockchain = new Blockchain(4); // Difficulty = 4 (hash harus mulai dengan 0000)
        this.certificateRegistry = new HashMap<>();
        this.participantCertificates = new HashMap<>();
        this.eventCertificates = new HashMap<>();
        System.out.println("✅ Certificate Service initialized with blockchain");
    }

    // Singleton pattern
    public static CertificateService getInstance() {
        if (instance == null) {
            instance = new CertificateService();
        }
        return instance;
    }

    /**
     * Generate certificate untuk peserta yang mengikuti event
     */
    public Certificate generateCertificate(Participant participant, Event event) {
        System.out.println("\n🔐 Generating blockchain certificate...");

        // Buat certificate object
        Certificate certificate = new Certificate(participant.getParticipantId(),
                participant.getName(), event.getEventId(), event.getName(), event.getDate());

        // Tambahkan ke blockchain
        String certificateData = certificate.toJson();
        blockchain.addBlock(certificateData);

        // Dapatkan hash dari block yang baru ditambahkan
        Block latestBlock = blockchain.getLatestBlock();
        certificate.setCertificateId(latestBlock.getHash());

        // Register certificate
        registerCertificate(certificate);

        System.out.println("✅ Certificate generated and stored in blockchain!");
        System.out.println("📄 Certificate ID: " + certificate.getCertificateId());
        System.out.println("🔑 Verification Code: " + certificate.getVerificationCode());

        return certificate;
    }

    /**
     * Register certificate ke registry
     */
    private void registerCertificate(Certificate certificate) {
        String certId = certificate.getCertificateId();

        // Tambah ke registry utama
        certificateRegistry.put(certId, certificate);

        // Tambah ke participant registry
        String participantId = certificate.getParticipantId();
        participantCertificates.computeIfAbsent(participantId, k -> new ArrayList<>()).add(certId);

        // Tambah ke event registry
        String eventId = certificate.getEventId();
        eventCertificates.computeIfAbsent(eventId, k -> new ArrayList<>()).add(certId);
    }

    /**
     * Verify certificate dengan blockchain
     */
    public boolean verifyCertificate(String certificateId) {
        System.out.println("\n🔍 Verifying certificate in blockchain...");

        // Cek di registry lokal
        Certificate certificate = certificateRegistry.get(certificateId);
        if (certificate == null) {
            System.out.println("❌ Certificate not found in registry");
            return false;
        }

        // Cek di blockchain
        Block block = blockchain.findBlockByHash(certificateId);
        if (block == null) {
            System.out.println("❌ Certificate not found in blockchain");
            return false;
        }

        // Verifikasi data
        String blockData = block.getData();
        Certificate blockCert = Certificate.fromJson(blockData);

        if (blockCert == null
                || !blockCert.getVerificationCode().equals(certificate.getVerificationCode())) {
            System.out.println("❌ Certificate data mismatch!");
            return false;
        }

        // Verifikasi revoke status
        if (certificate.isRevoked()) {
            System.out.println("⚠️ Certificate has been revoked");
            return false;
        }

        // Verifikasi blockchain integrity
        if (!blockchain.isValidChain()) {
            System.out.println("⚠️ Blockchain integrity compromised!");
            return false;
        }

        System.out.println("✅ Certificate verified successfully!");
        System.out.println("📊 Blockchain Proof:");
        System.out.println("  - Block Index: " + block.getIndex());
        System.out.println("  - Timestamp: " + new Date(block.getTimestamp()));
        System.out
                .println("  - Previous Hash: " + block.getPreviousHash().substring(0, 16) + "...");

        return true;
    }

    /**
     * Revoke certificate (hanya admin)
     */
    public boolean revokeCertificate(String certificateId, String adminId) {
        Certificate certificate = certificateRegistry.get(certificateId);
        if (certificate == null) {
            System.out.println("❌ Certificate not found");
            return false;
        }

        certificate.revoke();
        System.out.println(
                "✅ Certificate " + certificateId.substring(0, 16) + "... has been revoked");

        // Tambahkan block baru untuk menandai revocation (transparansi)
        String revocationData = String.format(
                "{\"type\":\"REVOCATION\",\"certificateId\":\"%s\",\"adminId\":\"%s\",\"timestamp\":\"%s\"}",
                certificateId, adminId, new Date().toString());
        blockchain.addBlock(revocationData);

        return true;
    }

    /**
     * Get certificates by participant
     */
    public List<Certificate> getCertificatesByParticipant(String participantId) {
        List<String> certIds = participantCertificates.get(participantId);
        if (certIds == null)
            return new ArrayList<>();

        List<Certificate> certificates = new ArrayList<>();
        for (String certId : certIds) {
            Certificate cert = certificateRegistry.get(certId);
            if (cert != null)
                certificates.add(cert);
        }
        return certificates;
    }

    /**
     * Get certificates by event
     */
    public List<Certificate> getCertificatesByEvent(String eventId) {
        List<String> certIds = eventCertificates.get(eventId);
        if (certIds == null)
            return new ArrayList<>();

        List<Certificate> certificates = new ArrayList<>();
        for (String certId : certIds) {
            Certificate cert = certificateRegistry.get(certId);
            if (cert != null)
                certificates.add(cert);
        }
        return certificates;
    }

    /**
     * Get all certificates
     */
    public List<Certificate> getAllCertificates() {
        return new ArrayList<>(certificateRegistry.values());
    }

    /**
     * Print blockchain status
     */
    public void printBlockchainStatus() {
        blockchain.printBlockchainSummary();
    }

    /**
     * Print all certificates
     */
    public void printAllCertificates() {
        System.out.println("\n=== ALL CERTIFICATES ===");
        List<Certificate> certificates = getAllCertificates();

        if (certificates.isEmpty()) {
            System.out.println("No certificates issued yet.");
            return;
        }

        for (Certificate cert : certificates) {
            System.out.println("\n" + cert);
            System.out.println("-".repeat(40));
        }

        System.out.println("\n📊 Total Certificates: " + certificates.size());
        System.out.println("📊 Blockchain Blocks: " + blockchain.getChainSize());
    }

    /**
     * Get blockchain instance (untuk demo)
     */
    public Blockchain getBlockchain() {
        return blockchain;
    }
}

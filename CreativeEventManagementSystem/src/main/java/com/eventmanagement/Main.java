package com.eventmanagement;

import com.eventmanagement.model.*;
import com.eventmanagement.model.payment.*;
import com.eventmanagement.service.EventService;
import com.eventmanagement.service.PaymentService;
import com.eventmanagement.service.TicketService;
import com.eventmanagement.util.DateHelper;
import com.eventmanagement.util.QRGenerator;
import com.eventmanagement.blockchain.*;
import com.eventmanagement.blockchain.Certificate; // Tambah import

import java.util.Scanner;
import java.util.Date;
import java.util.ArrayList;
import java.util.List;

public class Main {
    // Tambah instance di class Main
    private static CertificateService certificateService = CertificateService.getInstance();
    private static EventService eventService = new EventService();
    private static TicketService ticketService = new TicketService();
    private static PaymentService paymentService = new PaymentService();
    private static Scanner scanner = new Scanner(System.in);

    private static List<Participant> participants = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("====================================");
        System.out.println("CREATIVE EVENT MANAGEMENT SYSTEM");
        System.out.println("====================================\n");

        // Initialize sample data
        initializeSampleData();

        boolean running = true;
        while (running) {
            displayMainMenu();
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1:
                    viewAllEvents();
                    break;
                case 2:
                    createNewEvent();
                    break;
                case 3:
                    registerParticipant();
                    break;
                case 4:
                    processPayment();
                    break;
                case 5:
                    generateTicket();
                    break;
                case 6:
                    viewEventStatistics();
                    break;
                case 7:
                    testPolymorphism();
                    break;
                case 8:
                    blockchainCertificateMenu();
                    break;
                case 9:
                    demoBlockchainSystem();
                    break;
                case 0:
                    running = false;
                    System.out.println("Terima kasih telah menggunakan sistem kami!");
                    break;
                default:
                    System.out.println("Pilihan tidak valid!");
            }
        }
        scanner.close();
    }

    private static void displayMainMenu() {
        System.out.println("\n=== MENU UTAMA ===");
        System.out.println("1. Lihat Semua Event");
        System.out.println("2. Buat Event Baru (Admin)");
        System.out.println("3. Daftar Peserta");
        System.out.println("4. Proses Pembayaran");
        System.out.println("5. Generate Tiket QR Code");
        System.out.println("6. Statistik Event");
        System.out.println("7. Demo Polimorfisme");
        System.out.println("8. Blockchain Certificate System");
        System.out.println("9. Demo Blockchain & Certificates");
        System.out.println("0. Keluar");
        System.out.print("Pilihan Anda: ");
    }

    // Method untuk blockchain certificate menu
    private static void blockchainCertificateMenu() {
        boolean back = false;

        while (!back) {
            System.out.println("\n=== BLOCKCHAIN CERTIFICATE SYSTEM ===");
            System.out.println("1. Generate Certificate for Participant");
            System.out.println("2. Verify Certificate");
            System.out.println("3. View All Certificates");
            System.out.println("4. Revoke Certificate (Admin)");
            System.out.println("5. View Blockchain Status");
            System.out.println("6. Demo Blockchain Mining");
            System.out.println("0. Kembali ke Menu Utama");
            System.out.print("Pilihan: ");

            int subChoice = scanner.nextInt();
            scanner.nextLine();

            switch (subChoice) {
                case 1:
                    generateCertificate();
                    break;
                case 2:
                    verifyCertificate();
                    break;
                case 3:
                    certificateService.printAllCertificates();
                    break;
                case 4:
                    revokeCertificate();
                    break;
                case 5:
                    certificateService.printBlockchainStatus();
                    break;
                case 6:
                    demoBlockchainMining();
                    break;
                case 0:
                    back = true;
                    break;
                default:
                    System.out.println("❌ Pilihan tidak valid!");
            }
        }
    }

    // Method untuk generate certificate
    private static void generateCertificate() {
        System.out.println("\n=== GENERATE BLOCKCHAIN CERTIFICATE ===");

        // Tampilkan semua peserta
        if (participants.isEmpty()) {
            System.out.println("❌ Tidak ada peserta terdaftar.");
            return;
        }

        System.out.println("Daftar Peserta:");
        for (int i = 0; i < participants.size(); i++) {
            System.out.println((i + 1) + ". " + participants.get(i).getName() + " (ID: "
                    + participants.get(i).getParticipantId() + ")");
        }

        System.out.print("Pilih peserta (nomor): ");
        int participantIndex = scanner.nextInt() - 1;
        scanner.nextLine();

        if (participantIndex < 0 || participantIndex >= participants.size()) {
            System.out.println("❌ Pilihan tidak valid.");
            return;
        }

        Participant selectedParticipant = participants.get(participantIndex);

        // Tampilkan semua event
        viewAllEvents();
        System.out.print("Masukkan ID Event: ");
        String eventId = scanner.nextLine();

        Event selectedEvent = eventService.getEventById(eventId);
        if (selectedEvent == null) {
            System.out.println("❌ Event tidak ditemukan.");
            return;
        }

        // Generate certificate
        Certificate certificate =
                certificateService.generateCertificate(selectedParticipant, selectedEvent);

        // Tampilkan certificate
        System.out.println("\n🎓 CERTIFICATE GENERATED SUCCESSFULLY!");
        System.out.println(certificate);

        // Simpan atau tampilkan QR code untuk verification
        System.out.println(
                "\n🔗 Verification Link: blockchain://verify/" + certificate.getCertificateId());
    }

    // Method untuk verify certificate
    private static void verifyCertificate() {
        System.out.println("\n=== VERIFY BLOCKCHAIN CERTIFICATE ===");
        System.out.print("Masukkan Certificate ID atau Verification Code: ");
        String input = scanner.nextLine();

        boolean isValid = certificateService.verifyCertificate(input);

        if (isValid) {
            System.out.println("\n✅ CERTIFICATE VALID!");
            System.out.println("This certificate is immutably stored on the blockchain.");
            System.out.println("Tamper-proof • Timestamped • Cryptographically Secure");
        } else {
            System.out.println("\n❌ CERTIFICATE INVALID OR NOT FOUND!");
            System.out.println("Possible reasons:");
            System.out.println("1. Certificate ID is incorrect");
            System.out.println("2. Certificate has been revoked");
            System.out.println("3. Blockchain integrity issue");
        }
    }

    // Method untuk revoke certificate
    private static void revokeCertificate() {
        System.out.println("\n=== REVOKE CERTIFICATE (ADMIN ONLY) ===");
        System.out.print("Masukkan Certificate ID: ");
        String certId = scanner.nextLine();

        System.out.print("Masukkan Admin ID: ");
        String adminId = scanner.nextLine();

        boolean success = certificateService.revokeCertificate(certId, adminId);

        if (success) {
            System.out.println("✅ Revocation recorded on blockchain.");
            System.out.println("Certificate is now marked as REVOKED.");
        }
    }

    // Method untuk demo blockchain
    private static void demoBlockchainSystem() {
        System.out.println("\n=== BLOCKCHAIN DEMONSTRATION ===");
        System.out.println("Demonstrating blockchain technology for digital certificates...");

        // 1. Show blockchain basics
        System.out.println("\n1. 📦 BLOCKCHAIN BASICS");
        System.out.println("   • Each block contains certificate data");
        System.out.println("   • Blocks are linked using cryptographic hashes");
        System.out.println("   • Proof-of-Work ensures security");
        System.out.println("   • Immutable once written");

        // 2. Generate sample certificates
        System.out.println("\n2. 🔐 GENERATING SAMPLE CERTIFICATES");

        // Generate 3 sample certificates
        if (!participants.isEmpty() && !eventService.getAllEvents().isEmpty()) {
            Participant sampleParticipant = participants.get(0);
            Event sampleEvent = eventService.getAllEvents().get(0);

            System.out.println("   Generating certificate for: " + sampleParticipant.getName());
            Certificate cert1 =
                    certificateService.generateCertificate(sampleParticipant, sampleEvent);

            // Show blockchain status
            System.out.println("\n3. 📊 BLOCKCHAIN STATUS");
            certificateService.printBlockchainStatus();

            // Verify the certificate
            System.out.println("\n4. 🔍 VERIFICATION PROCESS");
            System.out.println("   Certificate ID: " + cert1.getCertificateId());
            System.out.println("   Verifying...");
            boolean valid = certificateService.verifyCertificate(cert1.getCertificateId());

            if (valid) {
                System.out.println("   ✅ Verification successful!");
            }

            // Show certificate
            System.out.println("\n5. 🎓 CERTIFICATE DETAILS");
            System.out.println(cert1);

        } else {
            System.out.println("❌ Tidak ada data untuk demo.");
        }

        System.out.println("\n=== END OF DEMO ===");
    }

    // Method untuk demo blockchain mining
    private static void demoBlockchainMining() {
        System.out.println("\n=== BLOCKCHAIN MINING DEMO ===");
        System.out.println("Creating a simple blockchain with Proof-of-Work...");

        // Create a new blockchain for demo
        Blockchain demoBlockchain = new Blockchain(3); // Difficulty 3

        // Add some blocks
        System.out.println("\n⛏️ Mining blocks...");
        demoBlockchain.addBlock("Transaction 1: Alice → Bob 10 BTC");
        demoBlockchain.addBlock("Transaction 2: Bob → Charlie 5 BTC");
        demoBlockchain.addBlock("Transaction 3: Certificate for Event A");

        // Show blockchain
        demoBlockchain.printBlockchainSummary();

        // Validate chain
        System.out.println("\n🔍 Validating blockchain integrity...");
        boolean isValid = demoBlockchain.isValidChain();
        System.out.println("Blockchain valid: " + (isValid ? "✅" : "❌"));

        System.out.println("\n💡 Blockchain Concepts Demonstrated:");
        System.out.println("1. Cryptographic Hashing");
        System.out.println("2. Proof-of-Work (Mining)");
        System.out.println("3. Chain Linking");
        System.out.println("4. Data Immutability");
    }

    private static void initializeSampleData() {
        // Create admin
        Admin admin = new Admin("ADM001", "admin@event.com", "Admin Utama");
        admin.setAdminLevel(1);

        // Create sample participants
        Participant participant1 = new Participant("P001", "budi@email.com", "Budi Santoso");
        Participant participant2 = new Participant("P002", "sari@email.com", "Sari Wijaya");
        participants.add(participant1);
        participants.add(participant2);

        // Create sample events
        CreativeEvent artExhibition = new CreativeEvent("EVT001", "Art Digital Exhibition",
                DateHelper.parseDate("2025-07-15"), "Galeri Nasional", 150000.0);
        artExhibition.setArtType("Digital Art");
        artExhibition.setTheme("Futurism");
        artExhibition.setRequiresMaterials(true);

        CreativeEvent musicFestival = new CreativeEvent("EVT002", "Indie Music Festival",
                DateHelper.parseDate("2025-08-20"), "GBK Senayan", 250000.0);
        musicFestival.setArtType("Music Performance");
        musicFestival.setTheme("Indie Revolution");
        musicFestival.setRequiresMaterials(false);

        eventService.addEvent(artExhibition);
        eventService.addEvent(musicFestival);

        System.out.println("✅ Data sampel berhasil diinisialisasi!");
    }

    private static void viewAllEvents() {
        System.out.println("\n=== DAFTAR EVENT ===");
        for (Event event : eventService.getAllEvents()) {
            event.displayEventDetails();
            System.out.println("-------------------");
        }
    }

    private static void createNewEvent() {
        System.out.println("\n=== BUAT EVENT BARU ===");

        System.out.print("Masukkan ID Event: ");
        String id = scanner.nextLine();

        System.out.print("Nama Event: ");
        String name = scanner.nextLine();

        System.out.print("Tanggal (YYYY-MM-DD): ");
        String dateStr = scanner.nextLine();
        Date date = DateHelper.parseDate(dateStr);

        System.out.print("Lokasi: ");
        String location = scanner.nextLine();

        System.out.print("Harga Tiket: ");
        double price = scanner.nextDouble();
        scanner.nextLine();

        System.out.print("Jenis Event (1. Creative Event / 2. Regular Event): ");
        int type = scanner.nextInt();
        scanner.nextLine();

        if (type == 1) {
            CreativeEvent creativeEvent = new CreativeEvent(id, name, date, location, price);

            System.out.print("Tema Event: ");
            creativeEvent.setTheme(scanner.nextLine());

            System.out.print("Jenis Seni: ");
            creativeEvent.setArtType(scanner.nextLine());

            System.out.print("Butuh material khusus? (true/false): ");
            creativeEvent.setRequiresMaterials(scanner.nextBoolean());
            scanner.nextLine(); // Consume newline

            eventService.addEvent(creativeEvent);
            System.out.println("✅ Creative Event berhasil dibuat!");
        } else {
            Event event = new Event(id, name, date, location, price);
            eventService.addEvent(event);
            System.out.println("✅ Regular Event berhasil dibuat!");
        }
    }

    private static void registerParticipant() {
        System.out.println("\n=== PENDAFTARAN PESERTA ===");

        System.out.print("Masukkan ID Peserta: ");
        String participantId = scanner.nextLine();

        System.out.print("Nama Lengkap: ");
        String name = scanner.nextLine();

        System.out.print("Email: ");
        String email = scanner.nextLine();

        Participant participant = new Participant(participantId, email, name);
        participants.add(participant); // Tambah ke list participants

        viewAllEvents();
        System.out.print("Pilih ID Event yang ingin diikuti: ");
        String eventId = scanner.nextLine();

        Event selectedEvent = eventService.getEventById(eventId);
        if (selectedEvent != null) {
            Ticket ticket = new Ticket("TKT" + System.currentTimeMillis(), eventId, participantId,
                    new Date(), selectedEvent.getPrice());

            ticketService.addTicket(ticket);
            participant.addTicket(ticket);

            System.out.println("✅ Pendaftaran berhasil!");
            System.out.println("Tiket ID: " + ticket.getTicketId());
            System.out.println("Total yang harus dibayar: Rp " + selectedEvent.getPrice());
        } else {
            System.out.println("❌ Event tidak ditemukan!");
        }
    }

    private static void processPayment() {
        System.out.println("\n=== PROSES PEMBAYARAN ===");

        System.out.print("Masukkan ID Tiket: ");
        String ticketId = scanner.nextLine();

        Ticket ticket = ticketService.getTicketById(ticketId);
        if (ticket == null) {
            System.out.println("❌ Tiket tidak ditemukan!");
            return;
        }

        System.out.println("Metode Pembayaran:");
        System.out.println("1. Kartu Kredit");
        System.out.println("2. E-Wallet (OVO/Gopay/Dana)");
        System.out.print("Pilihan Anda: ");
        int method = scanner.nextInt();
        scanner.nextLine();

        Payment payment;

        if (method == 1) {
            System.out.print("Nomor Kartu: ");
            String cardNumber = scanner.nextLine();

            System.out.print("Nama di Kartu: ");
            String cardHolder = scanner.nextLine();

            System.out.print("Tanggal Kadaluarsa (MM/YY): ");
            String expiryDate = scanner.nextLine();

            System.out.print("CVV: ");
            String cvv = scanner.nextLine();

            payment = new CreditCardpayment(cardNumber, cardHolder, expiryDate, cvv);
        } else {
            System.out.print("Jenis E-Wallet (OVO/Gopay/Dana): ");
            String walletType = scanner.nextLine();

            System.out.print("Nomor Telepon: ");
            String phoneNumber = scanner.nextLine();

            payment = new EwalletPayment(walletType, phoneNumber);
        }

        boolean success = paymentService.processPayment(payment, ticket.getPrice());

        if (success) {
            ticket.setPaid(true);
            System.out.println("✅ Pembayaran berhasil!");
            System.out.println(payment.getReceipt());
        } else {
            System.out.println("❌ Pembayaran gagal!");
        }
    }

    private static void generateTicket() {
        System.out.println("\n=== GENERATE TIKET QR CODE ===");

        System.out.print("Masukkan ID Tiket: ");
        String ticketId = scanner.nextLine();

        Ticket ticket = ticketService.getTicketById(ticketId);
        if (ticket != null && ticket.isPaid()) {
            String qrCode = QRGenerator.generateQRCode(ticketId);
            System.out.println("🎫 QR Code Tiket:");
            System.out.println(qrCode);
            System.out.println(
                    "Tiket Valid: " + (ticketService.validateTicket(ticketId) ? "YA" : "TIDAK"));
        } else {
            System.out.println("❌ Tiket tidak ditemukan atau belum dibayar!");
        }
    }

    private static void viewEventStatistics() {
        System.out.println("\n=== STATISTIK EVENT ===");

        double totalRevenue = eventService.calculateTotalRevenue();
        int totalEvents = eventService.getAllEvents().size();
        int totalParticipants = ticketService.getAllTickets().size();

        System.out.println("Total Event: " + totalEvents);
        System.out.println("Total Peserta Terdaftar: " + totalParticipants);
        System.out.println("Total Pendapatan: Rp " + totalRevenue);

        System.out.println("\nDetail Event:");
        for (Event event : eventService.getAllEvents()) {
            double eventRevenue = event.calculateRevenue();
            System.out.println(event.getName() + ": Rp " + eventRevenue);
        }
    }

    private static void testPolymorphism() {
        System.out.println("\n=== DEMO POLIMORFISME ===");

        // Demonstrating polymorphism with Payment interface
        Payment creditCard =
                new CreditCardpayment("1234-5678-9012-3456", "John Doe", "12/25", "123");
        Payment eWallet = new EwalletPayment("OVO", "081234567890");

        System.out.println("1. Testing Credit Card Payment:");
        creditCard.processPayment(150000.0);
        System.out.println(creditCard.getReceipt());

        System.out.println("\n2. Testing E-Wallet Payment:");
        eWallet.processPayment(250000.0);
        System.out.println(eWallet.getReceipt());

        // Demonstrating inheritance
        Event regularEvent = new Event("EVT003", "Regular Event", new Date(), "Venue A", 100000.0);
        CreativeEvent creativeEvent =
                new CreativeEvent("EVT004", "Creative Event", new Date(), "Venue B", 200000.0);
        creativeEvent.setTheme("Abstract Art");

        System.out.println("\n3. Demonstrating Inheritance:");
        System.out.println("Regular Event Details:");
        regularEvent.displayEventDetails();

        System.out.println("\nCreative Event Details:");
        creativeEvent.displayEventDetails();
        creativeEvent.setupWorkshop(); // Method specific to CreativeEvent
    }
}

package com.eventmanagement.blockchain;

import java.util.Date;

/**
 * Kelas Block untuk menyimpan data sertifikat dalam blockchain Mengimplementasikan konsep
 * Proof-of-Work sederhana
 */
public class Block {
    private int index;
    private long timestamp;
    private String data; // Data sertifikat dalam format JSON
    private String previousHash;
    private String hash;
    private int nonce; // Untuk proof-of-work

    // Constructor untuk genesis block
    public Block(int index, String data, String previousHash) {
        this.index = index;
        this.timestamp = new Date().getTime();
        this.data = data;
        this.previousHash = previousHash;
        this.nonce = 0;
        this.hash = calculateHash();
    }

    // Calculate hash dari semua field
    public String calculateHash() {
        String input = index + timestamp + data + previousHash + nonce;
        return SHA256.hash(input);
    }

    // Mine block dengan difficulty tertentu (Proof-of-Work)
    public void mineBlock(int difficulty) {
        // Target: hash harus dimulai dengan sejumlah '0' sesuai difficulty
        String target = new String(new char[difficulty]).replace('\0', '0');

        System.out.print("⛏️ Mining block #" + index + "... ");

        while (!hash.substring(0, difficulty).equals(target)) {
            nonce++;
            hash = calculateHash();
        }

        System.out.println("✅ Block mined! Hash: " + hash.substring(0, 16) + "...");
    }

    // Validasi integritas block
    public boolean isValid() {
        return hash.equals(calculateHash());
    }

    // Getters
    public int getIndex() {
        return index;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public String getData() {
        return data;
    }

    public String getPreviousHash() {
        return previousHash;
    }

    public String getHash() {
        return hash;
    }

    public int getNonce() {
        return nonce;
    }

    @Override
    public String toString() {
        return "Block #" + index + "\nHash: " + hash + "\nPrevious: " + previousHash + "\nData: "
                + data.substring(0, Math.min(50, data.length())) + "..." + "\nTimestamp: "
                + new Date(timestamp) + "\nNonce: " + nonce;
    }
}

package com.eventmanagement.blockchain;

import java.util.ArrayList;
import java.util.List;

/**
 * Kelas Blockchain untuk menyimpan rantai blok Implementasi blockchain sederhana dengan
 * Proof-of-Work
 */
public class Blockchain {
    private List<Block> chain;
    private int difficulty;

    // Constructor - Inisialisasi dengan genesis block
    public Blockchain(int difficulty) {
        this.chain = new ArrayList<>();
        this.difficulty = difficulty;
        createGenesisBlock();
    }

    // Membuat genesis block (block pertama)
    private void createGenesisBlock() {
        Block genesisBlock = new Block(0, "GENESIS_BLOCK:Creative Event Management System", "0");
        genesisBlock.mineBlock(difficulty);
        chain.add(genesisBlock);
        System.out.println("✅ Genesis block created!");
    }

    // Mendapatkan block terakhir
    public Block getLatestBlock() {
        return chain.get(chain.size() - 1);
    }

    // Menambahkan block baru ke chain
    public void addBlock(String data) {
        Block newBlock = new Block(chain.size(), data, getLatestBlock().getHash());

        newBlock.mineBlock(difficulty);
        chain.add(newBlock);
        System.out.println("✅ Block #" + newBlock.getIndex() + " added to blockchain!");
    }

    // Validasi integritas seluruh blockchain
    public boolean isValidChain() {
        for (int i = 1; i < chain.size(); i++) {
            Block currentBlock = chain.get(i);
            Block previousBlock = chain.get(i - 1);

            // Cek hash current block valid
            if (!currentBlock.isValid()) {
                System.out.println("❌ Block #" + i + " hash is invalid!");
                return false;
            }

            // Cek previous hash sesuai
            if (!currentBlock.getPreviousHash().equals(previousBlock.getHash())) {
                System.out.println("❌ Block #" + i + " previous hash mismatch!");
                return false;
            }
        }
        return true;
    }

    // Mencari block berdasarkan hash
    public Block findBlockByHash(String hash) {
        for (Block block : chain) {
            if (block.getHash().equals(hash)) {
                return block;
            }
        }
        return null;
    }

    // Mencari block berdasarkan data (untuk sertifikat)
    public Block findBlockByData(String data) {
        for (Block block : chain) {
            if (block.getData().contains(data)) {
                return block;
            }
        }
        return null;
    }

    // Getter untuk chain
    public List<Block> getChain() {
        return new ArrayList<>(chain);
    }

    // Get chain size
    public int getChainSize() {
        return chain.size();
    }

    // Print seluruh blockchain
    public void printBlockchain() {
        System.out.println("\n=== BLOCKCHAIN LEDGER ===");
        System.out.println("Difficulty: " + difficulty);
        System.out.println("Chain Size: " + chain.size() + " blocks");
        System.out.println("Chain Valid: " + (isValidChain() ? "✅" : "❌"));

        for (Block block : chain) {
            System.out.println("\n" + block.toString());
            System.out.println("-".repeat(50));
        }
    }

    // Print summary (untuk performance)
    public void printBlockchainSummary() {
        System.out.println("\n📦 BLOCKCHAIN SUMMARY");
        System.out.println("Blocks: " + chain.size());
        System.out.println("Latest Hash: " + getLatestBlock().getHash());
        System.out.println("Integrity: " + (isValidChain() ? "✅ VALID" : "❌ CORRUPTED"));
    }
}

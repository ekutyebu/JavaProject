package com.iuc.manager.service;

import java.util.Random;

public class MockBiometricService implements BiometricService {

    private boolean isConnected = false;
    private final String deviceId = "MOCK-BIO-001";

    @Override
    public boolean connect() {
        System.out.println("[Biometric] Connecting to mock device...");
        try {
            Thread.sleep(1000); // Simulate delay
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        isConnected = true;
        System.out.println("[Biometric] Connected.");
        return true;
    }

    @Override
    public boolean scanFingerprint() {
        if (!isConnected) {
            System.err.println("[Biometric] Not connected.");
            return false;
        }
        System.out.println("[Biometric] Waiting for finger...");
        try {
            Thread.sleep(1500); // Simulate scanning
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        // Randomly succeed or fail
        boolean success = new Random().nextInt(10) > 1; // 90% success rate
        System.out.println("[Biometric] Scan result: " + (success ? "MATCH" : "NO MATCH"));
        return success;
    }

    @Override
    public String getDeviceId() {
        return deviceId;
    }

    @Override
    public boolean disconnect() {
        isConnected = false;
        System.out.println("[Biometric] Disconnected.");
        return true;
    }
}

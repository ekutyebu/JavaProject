package com.iuc.manager.service;

public interface BiometricService {
    boolean connect();
    boolean scanFingerprint();
    String getDeviceId();
    boolean disconnect();
}

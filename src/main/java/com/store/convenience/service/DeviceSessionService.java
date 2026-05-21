package com.store.convenience.service;

public interface DeviceSessionService {
    void registerDevice(String userId, String deviceId,String keyRefreshTokenRedis);
    void logoutDevice(String userId, String deviceId);
    void logoutAll(String userId);
}

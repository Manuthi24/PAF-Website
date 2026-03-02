package com.campusnexus.service;

import org.springframework.stereotype.Service;

@Service
public class NotificationService {
    public void send(String username, String message) {
        System.out.printf("[NOTIFY] to=%s :: %s%n", username, message);
    }
}

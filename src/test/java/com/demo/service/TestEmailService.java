package com.demo.service;

import com.demo.domain.Order;

/**
 * Test double for EmailService to avoid Mockito compatibility issues with Java 9+
 */
public class TestEmailService extends EmailService {
    private boolean shouldThrowException = false;
    private boolean sendEmailResult = true;
    private int sendEmailCallCount = 0;
    private int sendEmailWithCCCallCount = 0;
    private Order lastOrderSent = null;
    private String lastCCUsed = null;

    @Override
    public void sendEmail(Order order) {
        sendEmailCallCount++;
        lastOrderSent = order;
        order.setCustomerNotified(false);
        if (shouldThrowException) {
            throw new RuntimeException("An Exception Occurred");
        }
        order.setCustomerNotified(true);
    }

    @Override
    public boolean sendEmail(Order order, String cc) {
        sendEmailWithCCCallCount++;
        lastOrderSent = order;
        lastCCUsed = cc;
        order.setCustomerNotified(sendEmailResult);
        return sendEmailResult;
    }

    public void setShouldThrowException(boolean shouldThrowException) {
        this.shouldThrowException = shouldThrowException;
    }

    public void setSendEmailResult(boolean sendEmailResult) {
        this.sendEmailResult = sendEmailResult;
    }

    public int getSendEmailCallCount() {
        return sendEmailCallCount;
    }

    public int getSendEmailWithCCCallCount() {
        return sendEmailWithCCCallCount;
    }

    public Order getLastOrderSent() {
        return lastOrderSent;
    }

    public String getLastCCUsed() {
        return lastCCUsed;
    }

    public void reset() {
        sendEmailCallCount = 0;
        sendEmailWithCCCallCount = 0;
        lastOrderSent = null;
        lastCCUsed = null;
        shouldThrowException = false;
        sendEmailResult = true;
    }
}

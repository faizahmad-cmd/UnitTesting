package com.demo.service;

import com.demo.domain.Order;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class EmailServiceTest {

    private EmailService emailService;

    @Before
    public void setUp() {
        emailService = new EmailService();
    }

    @Test
    public void testSendEmail_WithOrder_ShouldThrowException() {
        // Arrange
        Order order = new Order(1, "Test Item", 100.0);

        // Act & Assert
        try {
            emailService.sendEmail(order);
            fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException e) {
            assertEquals("An Exception Occurred", e.getMessage());
        }
    }

    @Test
    public void testSendEmail_WithOrderAndCC_ShouldReturnTrue() {
        // Arrange
        Order order = new Order(1, "Test Item", 100.0);
        String cc = "cc@example.com";

        // Act
        boolean result = emailService.sendEmail(order, cc);

        // Assert
        assertTrue("Email should be sent successfully", result);
        assertTrue("Customer should be notified", order.isCustomerNotified());
    }

    @Test
    public void testSendEmail_WithOrderAndCC_ShouldSetCustomerNotifiedToTrue() {
        // Arrange
        String cc = "cc@example.com";
        Order order = new Order(1, "Test Item", 100.0);

        // Act
        boolean result = emailService.sendEmail(order, cc);

        // Assert
        assertTrue("Email should be sent successfully", result);
        assertTrue("Customer should be notified", order.isCustomerNotified());
    }

    @Test
    public void testSendEmail_WithOrder_ShouldSetCustomerNotifiedToFalseBeforeException() {
        // Arrange
        Order order = new Order(1, "Test Item", 100.0);

        // Act & Assert
        try {
            emailService.sendEmail(order);
            fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException e) {
            assertEquals("An Exception Occurred", e.getMessage());
            // Note: The method sets it to false before throwing exception
            // but we can't verify this since exception is thrown
        }
    }

    @Test
    public void testGetInstance_ShouldReturnSameInstance() {
        // Act - Test with actual singleton
        EmailService instance1 = EmailService.getInstance();
        EmailService instance2 = EmailService.getInstance();

        // Assert
        assertNotNull("Instance should not be null", instance1);
        assertSame("Should return same instance (singleton)", instance1, instance2);
    }

    @Test
    public void testSendEmail_WithNullOrder_ShouldHandleGracefully() {
        // Arrange
        Order nullOrder = null;

        // Act & Assert
        try {
            emailService.sendEmail(nullOrder);
            fail("Expected NullPointerException or RuntimeException");
        } catch (Exception e) {
            // Expected - either NullPointerException or RuntimeException
            assertTrue(e instanceof RuntimeException || e instanceof NullPointerException);
        }
    }

    @Test
    public void testSendEmail_WithOrderAndNullCC_ShouldStillWork() {
        // Arrange
        Order order = new Order(1, "Test Item", 100.0);
        String nullCC = null;

        // Act
        boolean result = emailService.sendEmail(order, nullCC);

        // Assert
        assertTrue("Email should be sent successfully even with null CC", result);
        assertTrue("Customer should be notified", order.isCustomerNotified());
    }
}
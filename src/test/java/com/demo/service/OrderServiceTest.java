package com.demo.service;

import com.demo.domain.Order;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class OrderServiceTest {











    private TestEmailService testEmailService;
    private OrderService orderService;

    @Before
    public void setUp() throws Exception {
        // Use test double instead of Mockito to avoid Java 9+ compatibility issues
        testEmailService = new TestEmailService();
        
        // Create OrderService instance
        orderService = new OrderService();
        
        // Use reflection to inject the test EmailService
        Field emailServiceField = OrderService.class.getDeclaredField("emailService");
        emailServiceField.setAccessible(true);
        emailServiceField.set(orderService, testEmailService);
    }

    @Test
    public void testPlaceOrder_WithOrder_ShouldCalculateTaxAndSendEmail() {
        // Arrange
        Order order = new Order(2, "Test Item", 100.0);
        double expectedTax = 100.0 * 20 / 100; // 20.0
        double expectedPriceWithTax = 100.0 + expectedTax; // 120.0

        // Act
        orderService.placeOrder(order);

        // Assert
        assertEquals("Tax should be 20% of price", expectedTax, order.getPriceWithTax() - order.getPrice(), 0.01);
        assertEquals("Price with tax should be calculated correctly", expectedPriceWithTax, order.getPriceWithTax(), 0.01);
        assertEquals("Email service should be called once", 1, testEmailService.getSendEmailCallCount());
        assertEquals("Last order sent should match", order, testEmailService.getLastOrderSent());
        assertTrue("Customer should be notified", order.isCustomerNotified());
    }

    @Test
    public void testPlaceOrder_WithOrder_WhenEmailThrowsException_ShouldPropagateException() {
        // Arrange
        Order order = new Order(2, "Test Item", 100.0);
        double expectedTax = 100.0 * 20 / 100; // 20.0
        double expectedPriceWithTax = 100.0 + expectedTax; // 120.0

        // Configure test email service to throw exception (matching real EmailService behavior)
        testEmailService.setShouldThrowException(true);

        // Act
        try {
            orderService.placeOrder(order);
            fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException e) {
            assertEquals("An Exception Occurred", e.getMessage());
        } finally {
            // Assert - tax should still be calculated before exception
            assertEquals("Tax should be calculated before exception", expectedTax, order.getPriceWithTax() - order.getPrice(), 0.01);
            assertEquals("Price with tax should be calculated before exception", expectedPriceWithTax, order.getPriceWithTax(), 0.01);
            assertEquals("Email service should be called once", 1, testEmailService.getSendEmailCallCount());
            // Customer should not be notified if exception is thrown
            assertFalse("Customer should not be notified when exception occurs", order.isCustomerNotified());
        }
    }

    @Test
    public void testPlaceOrder_WithOrderAndCC_ShouldCalculateTaxAndSendEmailWithCC() {
        // Arrange
        Order order = new Order(3, "Another Item", 200.0);
        String cc = "cc@example.com";
        double expectedTax = 200.0 * 20 / 100; // 40.0
        double expectedPriceWithTax = 200.0 + expectedTax; // 240.0

        // Act
        boolean result = orderService.placeOrder(order, cc);

        // Assert
        assertTrue("Email should be sent successfully", result);
        assertEquals("Tax should be 20% of price", expectedTax, order.getPriceWithTax() - order.getPrice(), 0.01);
        assertEquals("Price with tax should be calculated correctly", expectedPriceWithTax, order.getPriceWithTax(), 0.01);
        assertEquals("Email service with CC should be called once", 1, testEmailService.getSendEmailWithCCCallCount());
        assertEquals("Last order sent should match", order, testEmailService.getLastOrderSent());
        assertEquals("Last CC used should match", cc, testEmailService.getLastCCUsed());
        assertTrue("Customer should be notified", order.isCustomerNotified());
    }

    @Test
    public void testPlaceOrder_WithOrderAndCC_WhenEmailFails_ShouldReturnFalse() {
        // Arrange
        Order order = new Order(1, "Test Item", 50.0);
        String cc = "cc@example.com";

        testEmailService.setSendEmailResult(false);

        // Act
        boolean result = orderService.placeOrder(order, cc);

        // Assert
        assertFalse("Email sending should fail", result);
        assertFalse("Customer should not be notified when email fails", order.isCustomerNotified());
        assertEquals("Email service with CC should be called once", 1, testEmailService.getSendEmailWithCCCallCount());
    }

    @Test
    public void testPlaceOrder_WithZeroPrice_ShouldCalculateZeroTax() {
        // Arrange
        Order order = new Order(1, "Free Item", 0.0);
        double expectedTax = 0.0;
        double expectedPriceWithTax = 0.0;

        // Act
        orderService.placeOrder(order);

        // Assert
        assertEquals("Tax should be zero for zero price", expectedTax, order.getPriceWithTax() - order.getPrice(), 0.01);
        assertEquals("Price with tax should be zero", expectedPriceWithTax, order.getPriceWithTax(), 0.01);
        assertEquals("Email service should be called once", 1, testEmailService.getSendEmailCallCount());
        assertTrue("Customer should be notified", order.isCustomerNotified());
    }

    @Test
    public void testPlaceOrder_WithNegativePrice_ShouldCalculateNegativeTax() {
        // Arrange
        Order order = new Order(1, "Refund Item", -100.0);
        double expectedTax = -100.0 * 20 / 100; // -20.0
        double expectedPriceWithTax = -100.0 + expectedTax; // -120.0

        // Act
        orderService.placeOrder(order);

        // Assert
        assertEquals("Tax should be calculated even for negative price", expectedTax, order.getPriceWithTax() - order.getPrice(), 0.01);
        assertEquals("Price with tax should be negative", expectedPriceWithTax, order.getPriceWithTax(), 0.01);
        assertEquals("Email service should be called once", 1, testEmailService.getSendEmailCallCount());
        assertTrue("Customer should be notified", order.isCustomerNotified());
    }

    @Test
    public void testPlaceOrder_WithOrder_ShouldSetCustomerNotifiedToTrue() {
        // Arrange
        Order order = new Order(1, "Test Item", 100.0);

        // Act
        orderService.placeOrder(order);

        // Assert
        assertTrue("Customer should be notified after placing order", order.isCustomerNotified());
        assertEquals("Email service should be called once", 1, testEmailService.getSendEmailCallCount());
    }

    @Test
    public void testPlaceOrder_WithOrderAndCC_ShouldSetCustomerNotifiedBasedOnEmailResult() {
        // Arrange
        Order order = new Order(1, "Test Item", 100.0);
        String cc = "cc@example.com";

        // Act
        boolean result = orderService.placeOrder(order, cc);

        // Assert
        assertTrue("Email should be sent", result);
        assertTrue("Customer should be notified when email succeeds", order.isCustomerNotified());
        assertEquals("Email service with CC should be called once", 1, testEmailService.getSendEmailWithCCCallCount());
    }

    @Test
    public void testPlaceOrder_VerifyEmailServiceInteraction() {
        // Arrange
        Order order = new Order(1, "Test Item", 100.0);

        // Act
        orderService.placeOrder(order);

        // Assert
        assertEquals("Email service should be called once", 1, testEmailService.getSendEmailCallCount());
        assertEquals("Email service with CC should not be called", 0, testEmailService.getSendEmailWithCCCallCount());
    }

    @Test
    public void testPlaceOrder_WithOrderAndCC_VerifyEmailServiceInteractionWithCC() {
        // Arrange
        Order order = new Order(1, "Test Item", 100.0);
        String cc = "cc@example.com";

        // Act
        orderService.placeOrder(order, cc);

        // Assert
        assertEquals("Email service with CC should be called once", 1, testEmailService.getSendEmailWithCCCallCount());
        assertEquals("Email service without CC should not be called", 0, testEmailService.getSendEmailCallCount());
    }

    @Test
    public void testPlaceOrder_WithLargePrice_ShouldCalculateTaxCorrectly() {
        // Arrange
        Order order = new Order(1, "Expensive Item", 10000.0);
        double expectedTax = 10000.0 * 20 / 100; // 2000.0
        double expectedPriceWithTax = 10000.0 + expectedTax; // 12000.0

        // Act
        orderService.placeOrder(order);

        // Assert
        assertEquals("Tax should be calculated correctly for large price", expectedTax, order.getPriceWithTax() - order.getPrice(), 0.01);
        assertEquals("Price with tax should be calculated correctly", expectedPriceWithTax, order.getPriceWithTax(), 0.01);
        assertEquals("Email service should be called once", 1, testEmailService.getSendEmailCallCount());
        assertTrue("Customer should be notified", order.isCustomerNotified());
    }

    @Test
    public void testPlaceOrder_WithOrderAndCC_WithNullCC_ShouldStillWork() {
        // Arrange
        Order order = new Order(1, "Test Item", 100.0);
        String nullCC = null;

        // Act
        boolean result = orderService.placeOrder(order, nullCC);

        // Assert
        assertTrue("Email should be sent even with null CC", result);
        assertEquals("Email service with CC should be called once", 1, testEmailService.getSendEmailWithCCCallCount());
        assertEquals("Last CC used should be null", nullCC, testEmailService.getLastCCUsed());
    }
}

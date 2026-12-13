package nye.valyis.progtech;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// ==========================================
// 3. JUNIT 5 TEST CLASS: BookOrderManagerTest
// ==========================================
class BookOrderManagerTest {

    private BookOrderManager manager;
    private Book sampleBook;

    @BeforeEach
    void setUp() {
        manager = new BookOrderManager();
        sampleBook = new Book("Java Programming", 100.0, 10);
        manager.addBookToInventory(sampleBook);
    }

    @AfterEach
    void tearDown() {
        manager = null;
        sampleBook = null;
    }

    @Test
    void testCalculateOrderTotalStandard() {
        double total = manager.calculateOrderTotal("Java Programming", 2);
        assertEquals(200.0, total, 0.001, "Total should be 200.0 without discount.");
    }

    @Test
    void testCalculateOrderTotalWithDiscount() {
        manager.setDiscountRate(0.1);
        double total = manager.calculateOrderTotal("Java Programming", 2);
        assertEquals(180.0, total, 0.001, "Total should be 180.0 with 10% discount.");
    }

    @Test
    void testCalculateOrderTotalNullTitleThrowsException() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            manager.calculateOrderTotal(null, 1);
        });
        assertEquals("Book title cannot be null or empty.", exception.getMessage());
    }

    // ==========================================
    // HOMEWORK SECTION: BRANCH COVERAGE EXERCISE
    // ==========================================

    @Test
    void testAddNullBookThrowsException() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            manager.addBookToInventory(null);
        });
        assertEquals("Book cannot be null.", exception.getMessage());
    }

    @Test
    void testSetInvalidDiscountRateThrowsException() {
        Exception low = assertThrows(IllegalArgumentException.class, () -> {
            manager.setDiscountRate(-0.1);
        });
        assertEquals("Discount rate must be between 0.0 and 1.0.", low.getMessage());

        Exception high = assertThrows(IllegalArgumentException.class, () -> {
            manager.setDiscountRate(1.5);
        });
        assertEquals("Discount rate must be between 0.0 and 1.0.", high.getMessage());
    }

    @Test
    void testCalculateOrderTotalInsufficientStock() {
        Exception exception = assertThrows(IllegalStateException.class, () -> {
            manager.calculateOrderTotal("Java Programming", 20);
        });
        assertEquals("Insufficient stock available.", exception.getMessage());
    }

    @Test
    void testProcessCheckoutSuccessAndStockReduction() {
        boolean result = manager.processCheckout("Java Programming", 3, true);
        assertTrue(result, "Checkout should return true for valid order.");
        assertEquals(7, sampleBook.getStock(), "Stock should be reduced from 10 to 7.");
    }

    // Extra tests for full branch coverage
    @Test
    void testCalculateOrderTotalEmptyTitleAndInvalidQuantity() {
        assertThrows(IllegalArgumentException.class, () -> manager.calculateOrderTotal("   ", 1));
        assertThrows(IllegalArgumentException.class, () -> manager.calculateOrderTotal("Java Programming", 0));
    }

    @Test
    void testCalculateOrderTotalBookNotFound() {
        assertThrows(IllegalStateException.class, () -> manager.calculateOrderTotal("Unknown Book", 1));
    }

    @Test
    void testProcessCheckoutInvalidInputs() {
        assertFalse(manager.processCheckout(null, 1, false));
        assertFalse(manager.processCheckout("Java Programming", 0, false));
    }

    @Test
    void testProcessCheckoutWithMultipleBooks() {
        Book secondBook = new Book("Clean Code", 50.0, 5);
        manager.addBookToInventory(secondBook);
        assertTrue(manager.processCheckout("Clean Code", 2, false));
        assertEquals(3, secondBook.getStock());
    }
}

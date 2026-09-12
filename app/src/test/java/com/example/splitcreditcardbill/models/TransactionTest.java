package com.example.splitcreditcardbill.models;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class TransactionTest {

    @Test
    public void twoArgConstructor_setsCardHolderAndAmount_leavesNameAndDateNull() {
        Transaction transaction = new Transaction("Jane Doe", 12.34);

        assertEquals("Jane Doe", transaction.getCardHolder());
        assertEquals(12.34, transaction.getAmount(), 0.0);
        assertNull(transaction.getName());
        assertNull(transaction.getDate());
    }

    @Test
    public void allArgsConstructor_setsAllFields() {
        Transaction transaction = new Transaction("Coffee Shop", "Jane Doe", 5.5, "Jan 01");

        assertEquals("Coffee Shop", transaction.getName());
        assertEquals("Jane Doe", transaction.getCardHolder());
        assertEquals(5.5, transaction.getAmount(), 0.0);
        assertEquals("Jan 01", transaction.getDate());
    }

    @Test
    public void noArgsConstructor_defaultsToNullAndZero() {
        Transaction transaction = new Transaction();

        assertNull(transaction.getName());
        assertNull(transaction.getCardHolder());
        assertEquals(0d, transaction.getAmount(), 0.0);
        assertNull(transaction.getDate());
    }

    @Test
    public void setters_updateFields() {
        Transaction transaction = new Transaction();
        transaction.setName("Groceries");
        transaction.setCardHolder("John Smith");
        transaction.setAmount(99.99);
        transaction.setDate("Feb 14");

        assertEquals("Groceries", transaction.getName());
        assertEquals("John Smith", transaction.getCardHolder());
        assertEquals(99.99, transaction.getAmount(), 0.0);
        assertEquals("Feb 14", transaction.getDate());
    }

    @Test
    public void equalsAndHashCode_matchForSameFieldValues() {
        Transaction a = new Transaction("Coffee Shop", "Jane Doe", 5.5, "Jan 01");
        Transaction b = new Transaction("Coffee Shop", "Jane Doe", 5.5, "Jan 01");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void equals_differsWhenAmountDiffers() {
        Transaction a = new Transaction("Coffee Shop", "Jane Doe", 5.5, "Jan 01");
        Transaction b = new Transaction("Coffee Shop", "Jane Doe", 6.0, "Jan 01");

        assertNotEquals(a, b);
    }
}

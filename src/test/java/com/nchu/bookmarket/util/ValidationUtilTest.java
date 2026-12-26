package com.nchu.bookmarket.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidationUtilTest {

    @Test
    void usernameRules() {
        assertTrue(ValidationUtil.isValidUsername("book_2026"));
        assertTrue(ValidationUtil.isValidUsername("abcd"));
        assertFalse(ValidationUtil.isValidUsername("abc"));
        assertFalse(ValidationUtil.isValidUsername("a".repeat(21)));
        assertFalse(ValidationUtil.isValidUsername("中文用户"));
        assertFalse(ValidationUtil.isValidUsername("book lover"));
    }

    @Test
    void passwordLengthAndUnicodeCount() {
        assertTrue(ValidationUtil.isValidPassword("123456"));
        assertTrue(ValidationUtil.isValidPassword("a".repeat(20)));
        assertFalse(ValidationUtil.isValidPassword("12345"));
        assertFalse(ValidationUtil.isValidPassword("a".repeat(21)));
        assertFalse(ValidationUtil.isValidPassword(null));
        assertEquals(2, ValidationUtil.charCount("😀书"));
    }

    @Test
    void phoneRules() {
        assertTrue(ValidationUtil.isValidPhone("13800138000"));
        assertFalse(ValidationUtil.isValidPhone("12800138000"));
        assertFalse(ValidationUtil.isValidPhone("1380013800"));
        assertFalse(ValidationUtil.isValidPhone("138001380001"));
        assertFalse(ValidationUtil.isValidPhone("1380013800a"));
    }

    @Test
    void priceRules() {
        assertTrue(ValidationUtil.isValidPrice("0.01"));
        assertTrue(ValidationUtil.isValidPrice("9999.99"));
        assertTrue(ValidationUtil.isValidPrice("12.5"));
        assertFalse(ValidationUtil.isValidPrice("0"));
        assertFalse(ValidationUtil.isValidPrice("0.00"));
        assertFalse(ValidationUtil.isValidPrice("-1"));
        assertFalse(ValidationUtil.isValidPrice("10000.00"));
        assertFalse(ValidationUtil.isValidPrice("12.345"));
        assertFalse(ValidationUtil.isValidPrice("12."));
        assertFalse(ValidationUtil.isValidPrice(".5"));
        assertFalse(ValidationUtil.isValidPrice("abc"));
        assertFalse(ValidationUtil.isValidPrice(null));
        assertEquals("12.50", ValidationUtil.toPrice("12.5").toPlainString());
    }

    @Test
    void idAndPageNoParsingIsDefensive() {
        assertEquals(12L, ValidationUtil.parseId("12"));
        assertNull(ValidationUtil.parseId("0"));
        assertNull(ValidationUtil.parseId("-1"));
        assertNull(ValidationUtil.parseId("abc"));
        assertNull(ValidationUtil.parseId("999999999999999999999"));
        assertEquals(4, ValidationUtil.parsePositiveInt("4"));
        assertNull(ValidationUtil.parsePositiveInt("0"));
        assertNull(ValidationUtil.parsePositiveInt("abc"));
        assertEquals(1, ValidationUtil.parsePageNo(null));
        assertEquals(1, ValidationUtil.parsePageNo("abc"));
        assertEquals(1, ValidationUtil.parsePageNo("-3"));
        assertEquals(2, ValidationUtil.parsePageNo("2"));
        assertEquals(999999999, ValidationUtil.parsePageNo("999999999"));
    }
}

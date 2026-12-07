package com.isgt.app.commerciale.utils;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class SecurityUtilTest {

    @Test
    void parseIntOrDefaultAccepteLesValeursValides() {
        assertEquals(42, SecurityUtil.parseIntOrDefault("42", 7));
        assertEquals(7, SecurityUtil.parseIntOrDefault(null, 7));
        assertEquals(7, SecurityUtil.parseIntOrDefault("", 7));
        assertEquals(7, SecurityUtil.parseIntOrDefault("abc", 7));
    }

    @Test
    void parseBigDecimalOrDefaultAccepteLesMontants() {
        assertEquals(new BigDecimal("12.500"), SecurityUtil.parseBigDecimalOrDefault("12.500", BigDecimal.ZERO));
        assertEquals(BigDecimal.ZERO, SecurityUtil.parseBigDecimalOrDefault("n/a", BigDecimal.ZERO));
        assertEquals(BigDecimal.ZERO, SecurityUtil.parseBigDecimalOrDefault(null, BigDecimal.ZERO));
    }

    @Test
    void trimOrNullNettoieLesChaines() {
        assertNull(SecurityUtil.trimOrNull(null));
        assertNull(SecurityUtil.trimOrNull("   "));
        assertEquals("abc", SecurityUtil.trimOrNull("  abc  "));
    }
}

package com.isgt.app.commerciale.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordUtilTest {

    @Test
    void hashEtVerificationDunMotDePasse() {
        String hash = PasswordUtil.hashPassword("Admin123!");
        assertNotNull(hash);
        assertTrue(hash.startsWith("pbkdf2$"));
        assertTrue(PasswordUtil.verifyPassword("Admin123!", hash));
        assertFalse(PasswordUtil.verifyPassword("mauvais", hash));
    }

    @Test
    void selAleatoireProduitDesHashesDifferents() {
        String h1 = PasswordUtil.hashPassword("memeMotDePasse");
        String h2 = PasswordUtil.hashPassword("memeMotDePasse");
        assertNotEquals(h1, h2);
        assertTrue(PasswordUtil.verifyPassword("memeMotDePasse", h1));
        assertTrue(PasswordUtil.verifyPassword("memeMotDePasse", h2));
    }

    @Test
    void hashInvalideEstRefuse() {
        assertFalse(PasswordUtil.verifyPassword("x", null));
        assertFalse(PasswordUtil.verifyPassword("x", "clair$en$texte"));
        assertFalse(PasswordUtil.verifyPassword("x", "pbkdf2$invalide"));
    }

    @Test
    void sha256HexEstStable() {
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
                PasswordUtil.sha256Hex("abc"));
    }
}

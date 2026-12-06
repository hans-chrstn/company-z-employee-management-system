package com.companyz.ems.security;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

final class PasswordHasherTest {

  @Test
  void acceptsCorrectPassword() {
    var password = "TestPassword123!".toCharArray();

    var hash = PasswordHasher.hash(password);

    assertTrue(PasswordHasher.verify(password, hash));
  }

  @Test
  void rejectsIncorrectPassword() {
    var hash = PasswordHasher.hash("CorrectPassword123!".toCharArray());

    assertFalse(PasswordHasher.verify("WrongPassword123!".toCharArray(), hash));
  }

  @Test
  void generatesUniqueSalts() {
    var password = "TestPassword123!".toCharArray();

    var first = PasswordHasher.hash(password);

    var second = PasswordHasher.hash(password);

    assertNotEquals(first, second);

    assertTrue(PasswordHasher.verify(password, first));

    assertTrue(PasswordHasher.verify(password, second));
  }

  @Test
  void rejectsMalformedHashes() {
    var password = "TestPassword123!".toCharArray();

    assertFalse(PasswordHasher.verify(password, null));

    assertFalse(PasswordHasher.verify(password, ""));

    assertFalse(PasswordHasher.verify(password, "invalid"));

    assertFalse(PasswordHasher.verify(password, "pbkdf2-sha256$invalid$abc$def"));
  }

  @Test
  void rejectsEmptyPasswords() {
    assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash(new char[0]));
  }

  @Test
  void doesNotStorePlaintextPassword() {
    String password = "TestPassword123!";

    var hash = PasswordHasher.hash(password.toCharArray());

    assertFalse(hash.contains(password));
  }
}

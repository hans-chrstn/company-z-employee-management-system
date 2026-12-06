package com.companyz.ems.security;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.Objects;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordHasher {

  private static final String ALGORITHM = "PBKDF2WithHmacSHA256";

  private static final String VERSION = "pbkdf2-sha256";

  private static final int ITERATIONS = 600_000;

  private static final int SALT_BYTES = 16;

  private static final int KEY_BITS = 256;

  private static final SecureRandom RANDOM = new SecureRandom();

  private PasswordHasher() {}

  public static String hash(char[] password) {
    Objects.requireNonNull(password);

    if (password.length == 0) {
      throw new IllegalArgumentException("Password cannot be empty.");
    }

    var salt = new byte[SALT_BYTES];

    RANDOM.nextBytes(salt);

    var key = derive(password, salt, ITERATIONS);

    try {
      var encoder = Base64.getEncoder();

      return String.join(
          "$",
          VERSION,
          Integer.toString(ITERATIONS),
          encoder.encodeToString(salt),
          encoder.encodeToString(key));

    } finally {
      Arrays.fill(key, (byte) 0);
    }
  }

  public static boolean verify(char[] password, String encodedHash) {

    Objects.requireNonNull(password);

    if (encodedHash == null || encodedHash.isBlank()) {

      return false;
    }

    try {
      var parts = encodedHash.split("\\$", -1);

      if (parts.length != 4 || !VERSION.equals(parts[0])) {

        return false;
      }

      int iterations = Integer.parseInt(parts[1]);

      if (iterations != ITERATIONS) {
        return false;
      }

      var decoder = Base64.getDecoder();

      var salt = decoder.decode(parts[2]);

      var expected = decoder.decode(parts[3]);

      if (salt.length != SALT_BYTES || expected.length != KEY_BITS / 8) {

        return false;
      }

      var actual = derive(password, salt, iterations);

      try {
        return MessageDigest.isEqual(expected, actual);

      } finally {
        Arrays.fill(actual, (byte) 0);
        Arrays.fill(expected, (byte) 0);
      }

    } catch (IllegalArgumentException exception) {
      return false;
    }
  }

  private static byte[] derive(char[] password, byte[] salt, int iterations) {

    var specification = new PBEKeySpec(password, salt, iterations, KEY_BITS);

    try {
      var factory = SecretKeyFactory.getInstance(ALGORITHM);

      return factory.generateSecret(specification).getEncoded();

    } catch (GeneralSecurityException exception) {
      throw new IllegalStateException("Password hashing is unavailable.", exception);

    } finally {
      specification.clearPassword();
    }
  }
}

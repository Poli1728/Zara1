package org.zara.Model;

import org.mindrot.jbcrypt.BCrypt;

public final class PasswordUtil {
    private PasswordUtil() {}

    private static final int log_rounds = 12;

    public static String hash(String plain) {
        return BCrypt.hashpw(plain, BCrypt.gensalt(log_rounds));
    }

    public static boolean verify(String plain, String hashed) {
        if (plain == null || hashed == null) return false;

        System.out.println("Hash of " + plain + ": " + hash(plain));

        BCrypt.hashpw(plain, BCrypt.gensalt(log_rounds));
        return BCrypt.checkpw(plain, hashed);
    }
}
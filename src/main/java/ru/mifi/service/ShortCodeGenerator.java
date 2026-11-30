
package ru.mifi.service;

import java.security.SecureRandom;

public class ShortCodeGenerator {

    private static final String CHARACTERS =
            "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    private final SecureRandom random = new SecureRandom();
    private final int codeLength;

    public ShortCodeGenerator(int codeLength) {
        if (codeLength < 4) {
            throw new IllegalArgumentException(
                    "Длина короткого кода должна быть не менее 4 символов"
            );
        }

        this.codeLength = codeLength;
    }

    public String generate() {
        StringBuilder code = new StringBuilder(codeLength);

        for (int i = 0; i < codeLength; i++) {
            int index = random.nextInt(CHARACTERS.length());
            code.append(CHARACTERS.charAt(index));
        }

        return code.toString();
    }
}

package passwordgenerator;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Core engine for password generation.
 * Handles character selection and randomization.
 */
public class PasswordEngine {
    private static final String UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOWER = "abcdefghijklmnopqrstuvwxyz";
    private static final String DIGITS = "0123456789";
    private static final String SYMBOLS = "!@#$%^&*()-_=+[]{}|;:,.<>?";
    private static final String AMBIGUOUS = "Il1O0";

    private final SecureRandom random = new SecureRandom();

    public String generate(GenerationOptions options) {
        StringBuilder characterPool = new StringBuilder();
        List<Character> mandatoryChars = new ArrayList<>();

        String upperPool = options.isExcludeAmbiguous() ? filterAmbiguous(UPPER) : UPPER;
        String lowerPool = options.isExcludeAmbiguous() ? filterAmbiguous(LOWER) : LOWER;
        String digitsPool = options.isExcludeAmbiguous() ? filterAmbiguous(DIGITS) : DIGITS;
        String symbolsPool = options.isExcludeAmbiguous() ? filterAmbiguous(SYMBOLS) : SYMBOLS;

        if (options.isUseUpper()) {
            characterPool.append(upperPool);
            mandatoryChars.add(getRandomChar(upperPool));
        }
        if (options.isUseLower()) {
            characterPool.append(lowerPool);
            mandatoryChars.add(getRandomChar(lowerPool));
        }
        if (options.isUseDigits()) {
            characterPool.append(digitsPool);
            mandatoryChars.add(getRandomChar(digitsPool));
        }
        if (options.isUseSymbols()) {
            characterPool.append(symbolsPool);
            mandatoryChars.add(getRandomChar(symbolsPool));
        }

        String pool = characterPool.toString();
        if (pool.isEmpty()) {
            throw new IllegalArgumentException("No character types selected.");
        }

        StringBuilder result = new StringBuilder();
        for (char c : mandatoryChars) {
            result.append(c);
        }

        for (int i = mandatoryChars.size(); i < options.getLength(); i++) {
            result.append(pool.charAt(random.nextInt(pool.length())));
        }

        // Shuffle the result so mandatory characters aren't always at the beginning
        List<Character> shuffleList = new ArrayList<>();
        for (char c : result.toString().toCharArray()) {
            shuffleList.add(c);
        }
        Collections.shuffle(shuffleList, random);

        StringBuilder finalPassword = new StringBuilder();
        for (char c : shuffleList) {
            finalPassword.append(c);
        }

        return finalPassword.toString();
    }

    private char getRandomChar(String str) {
        return str.charAt(random.nextInt(str.length()));
    }

    private String filterAmbiguous(String input) {
        String output = input;
        for (char c : AMBIGUOUS.toCharArray()) {
            output = output.replace(String.valueOf(c), "");
        }
        return output;
    }

    public static class GenerationOptions {
        private final int length;
        private final boolean useUpper;
        private final boolean useLower;
        private final boolean useDigits;
        private final boolean useSymbols;
        private final boolean excludeAmbiguous;

        public GenerationOptions(int length, boolean useUpper, boolean useLower, boolean useDigits, boolean useSymbols, boolean excludeAmbiguous) {
            this.length = length;
            this.useUpper = useUpper;
            this.useLower = useLower;
            this.useDigits = useDigits;
            this.useSymbols = useSymbols;
            this.excludeAmbiguous = excludeAmbiguous;
        }

        public int getLength() { return length; }
        public boolean isUseUpper() { return useUpper; }
        public boolean isUseLower() { return useLower; }
        public boolean isUseDigits() { return useDigits; }
        public boolean isUseSymbols() { return useSymbols; }
        public boolean isExcludeAmbiguous() { return excludeAmbiguous; }
    }
}

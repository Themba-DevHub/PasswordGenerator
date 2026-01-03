package passwordgenerator;

public class PasswordStrength {
    public enum Strength {
        VERY_WEAK("Very Weak", 0.0, 0.2),
        WEAK("Weak", 0.2, 0.4),
        MEDIUM("Medium", 0.4, 0.6),
        STRONG("Strong", 0.6, 0.8),
        VERY_STRONG("Very Strong", 0.8, 1.0);

        private final String label;
        private final double min;
        private final double max;

        Strength(String label, double min, double max) {
            this.label = label;
            this.min = min;
            this.max = max;
        }

        public String getLabel() { return label; }
    }

    public static Strength evaluate(String password) {
        if (password == null || password.isEmpty()) return Strength.VERY_WEAK;

        int score = 0;
        int length = password.length();

        if (length >= 8) score++;
        if (length >= 12) score++;
        if (length >= 16) score++;
        
        if (password.matches(".*[A-Z].*")) score++;
        if (password.matches(".*[a-z].*")) score++;
        if (password.matches(".*[0-9].*")) score++;
        if (password.matches(".*[!@#$%^&*()-_=+].*")) score++;

        // Add variety bonus
        long uniqueChars = password.chars().distinct().count();
        if (uniqueChars >= length / 2.0) score++;

        if (score <= 2) return Strength.VERY_WEAK;
        if (score <= 4) return Strength.WEAK;
        if (score <= 6) return Strength.MEDIUM;
        if (score <= 8) return Strength.STRONG;
        return Strength.VERY_STRONG;
    }
}

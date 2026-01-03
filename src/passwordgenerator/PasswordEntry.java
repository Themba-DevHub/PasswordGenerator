package passwordgenerator;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class PasswordEntry {
    private final String password;
    private final PasswordStrength.Strength strength;
    private final LocalDateTime timestamp;

    public PasswordEntry(String password, PasswordStrength.Strength strength) {
        this.password = password;
        this.strength = strength;
        this.timestamp = LocalDateTime.now();
    }

    public PasswordEntry(String password, PasswordStrength.Strength strength, LocalDateTime timestamp) {
        this.password = password;
        this.strength = strength;
        this.timestamp = timestamp;
    }

    public String getPassword() { return password; }
    public PasswordStrength.Strength getStrength() { return strength; }
    public LocalDateTime getTimestamp() { return timestamp; }

    public String getFormattedTimestamp() {
        return timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s)", getFormattedTimestamp(), password, strength.getLabel());
    }
}

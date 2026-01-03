package passwordgenerator;

import java.util.ArrayList;
import java.util.List;

public class PasswordHistory {
    private final List<PasswordEntry> entries = new ArrayList<>();

    public void addEntry(PasswordEntry entry) {
        entries.add(0, entry); // Add to top
        if (entries.size() > 50) { // Keep last 50
            entries.remove(entries.size() - 1);
        }
    }

    public List<PasswordEntry> getEntries() {
        return new ArrayList<>(entries);
    }

    public void clear() {
        entries.clear();
    }
}

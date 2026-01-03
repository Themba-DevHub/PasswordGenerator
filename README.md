# SafePass - Advanced Password Generator

SafePass is a modern, secure, and intuitive password generation tool built with Java Swing. It provides a user-friendly interface to create high-entropy passwords with customizable complexity.

## Features

- **Customizable Length**: Generate passwords from 6 to 64 characters.
- **Complexity Controls**: Toggle uppercase, lowercase, numbers, and special symbols.
- **Ambiguous Character Exclusion**: Optionally exclude confusing characters like `O`, `0`, `I`, and `l`.
- **Real-time Strength Evaluation**: Instant visual feedback on password security levels.
- **Secure Handling**: Passwords are generated using `SecureRandom` for cryptographic strength.
- **Session History**: Keep track of recently generated passwords during your session.
- **Export Functionality**: Save your session history to a text file for backup.
- **Clipboard Integration**: One-click copying to the system clipboard.

## UI Design

SafePass features a premium dark-themed interface designed for focus and ease of use:
- **Consistent Layout**: Organized sections for settings, results, and history.
- **Visual Feedback**: Dynamic strength meter with color-coded alerts.
- **Professional Aesthetics**: Custom-styled components and modern typography.

## Getting Started

### Prerequisites
- Java JDK 22 or higher.

### Running the Application
1. Clone the repository.
2. Open the project in NetBeans (or any Java-compatible IDE).
3. Run `passwordgenerator.PasswordGenerator`.

Alternatively, run from the command line:
```bash
javac -d out src/passwordgenerator/*.java
java -cp out passwordgenerator.PasswordGenerator
```

## Project Structure

- `PasswordEngine`: core randomization and filtering logic.
- `MainFrame`: Swing-based GUI and event handling.
- `StorageManager`: Persistent history and export services.
- `PasswordStrength`: Comprehensive security evaluation.
- `PasswordEntry`: Data model for generated passwords.

## Security Note

SafePass uses `SecureRandom` for robust randomization. While history is kept locally for convenience, it is important to handle your passwords with care.

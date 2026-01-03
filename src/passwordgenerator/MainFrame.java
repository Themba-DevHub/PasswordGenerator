package passwordgenerator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;

public class MainFrame extends JFrame {
    private final PasswordEngine engine = new PasswordEngine();
    private final PasswordHistory history = new PasswordHistory();

    private JSlider lengthSlider;
    private JCheckBox upperCheck, lowerCheck, digitsCheck, symbolsCheck, ambiguousCheck;
    private JTextField passwordField;
    private JProgressBar strengthBar;
    private JTable historyTable;
    private DefaultTableModel tableModel;

    private static final Color BG_COLOR = new Color(18, 18, 22);
    private static final Color CARD_COLOR = new Color(30, 30, 36);
    private static final Color SECONDARY_COLOR = new Color(45, 45, 52);
    private static final Color ACCENT_COLOR = new Color(110, 168, 255);
    private static final Color TEXT_COLOR = new Color(240, 240, 245);
    private static final Color MUTED_TEXT = new Color(160, 160, 175);
    
    private JLabel lengthValueLabel;

    public MainFrame() {
        setTitle("SafePass - Advanced Password Generator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 750);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(450, 650));

        initComponents();
        setupLayout();
        
        // Load existing history
        StorageManager.loadHistory(history);
        refreshHistory();
    }

    private void initComponents() {
        lengthSlider = new JSlider(6, 64, 16);
        lengthSlider.setBackground(CARD_COLOR);
        lengthSlider.setForeground(ACCENT_COLOR);
        lengthSlider.setMajorTickSpacing(10);
        lengthSlider.setPaintTicks(false);
        lengthSlider.setPaintLabels(false);
        lengthSlider.addChangeListener(e -> lengthValueLabel.setText(String.valueOf(lengthSlider.getValue())));

        lengthValueLabel = new JLabel("16");
        lengthValueLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        lengthValueLabel.setForeground(ACCENT_COLOR);

        upperCheck = createCheckBox("Include Uppercase (A-Z)", true);
        lowerCheck = createCheckBox("Include Lowercase (a-z)", true);
        digitsCheck = createCheckBox("Include Digits (0-9)", true);
        symbolsCheck = createCheckBox("Include Symbols (!@#$)", true);
        ambiguousCheck = createCheckBox("Exclude Ambiguous (O, 0, I, l)", false);

        passwordField = new JTextField();
        passwordField.setEditable(false);
        passwordField.setFont(new Font("Monospaced", Font.BOLD, 22));
        passwordField.setHorizontalAlignment(JTextField.CENTER);
        passwordField.setBackground(SECONDARY_COLOR);
        passwordField.setForeground(ACCENT_COLOR);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SECONDARY_COLOR.brighter(), 1),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        strengthBar = new JProgressBar(0, 100) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(SECONDARY_COLOR);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                
                int width = (int) (getWidth() * (getValue() / 100.0));
                g2.setColor(getForeground());
                g2.fillRoundRect(0, 0, width, getHeight(), 10, 10);
                
                g2.dispose();
            }
        };
        strengthBar.setStringPainted(true);
        strengthBar.setBorderPainted(false);
        strengthBar.setFont(new Font("SansSerif", Font.BOLD, 10));
        strengthBar.setPreferredSize(new Dimension(0, 12));

        String[] cols = {"Time", "Password", "Strength"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        historyTable = new JTable(tableModel);
        historyTable.setBackground(SECONDARY_COLOR);
        historyTable.setForeground(TEXT_COLOR);
        historyTable.setRowHeight(30);
        historyTable.setShowGrid(false);
        historyTable.setIntercellSpacing(new Dimension(0, 0));
        historyTable.setSelectionBackground(new Color(60, 80, 120));
        historyTable.getTableHeader().setBackground(CARD_COLOR);
        historyTable.getTableHeader().setForeground(MUTED_TEXT);
        historyTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        historyTable.getTableHeader().setBorder(BorderFactory.createEmptyBorder());
        historyTable.setFont(new Font("Monospaced", Font.PLAIN, 12));
    }

    private JCheckBox createCheckBox(String text, boolean selected) {
        JCheckBox cb = new JCheckBox(text, selected);
        cb.setBackground(CARD_COLOR);
        cb.setForeground(TEXT_COLOR);
        cb.setFocusPainted(false);
        return cb;
    }

    private void setupLayout() {
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(BG_COLOR);
        mainPanel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_COLOR);
        header.setBorder(new EmptyBorder(0, 0, 10, 0));
        
        JLabel titleLabel = new JLabel("SafePass 🛡️", JLabel.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 32));
        titleLabel.setForeground(ACCENT_COLOR);
        header.add(titleLabel, BorderLayout.CENTER);
        
        JLabel subLabel = new JLabel("SECURE PASSWORD GENERATOR", JLabel.CENTER);
        subLabel.setFont(new Font("SansSerif", Font.BOLD, 10));
        subLabel.setForeground(MUTED_TEXT);
        header.add(subLabel, BorderLayout.SOUTH);
        
        mainPanel.add(header, BorderLayout.NORTH);

        // Content
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(BG_COLOR);

        contentPanel.add(createSection("CONFIGURATION 🛠️", createSettingsPanel()));
        contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        contentPanel.add(createSection("GENERATED OUTPUT ✨", createResultPanel()));
        contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        contentPanel.add(createSection("RECENT HISTORY 📜", createHistoryPanel()));

        mainPanel.add(contentPanel, BorderLayout.CENTER);
        add(mainPanel);
    }

    private JPanel createSettingsPanel() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        panel.setBackground(CARD_COLOR);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel lengthPanel = new JPanel(new BorderLayout());
        lengthPanel.setBackground(CARD_COLOR);
        JLabel lenLabel = new JLabel("Password Length");
        lenLabel.setForeground(TEXT_COLOR);
        lengthPanel.add(lenLabel, BorderLayout.WEST);
        lengthPanel.add(lengthValueLabel, BorderLayout.EAST);
        
        panel.add(lengthPanel);
        panel.add(lengthSlider);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        panel.add(upperCheck);
        panel.add(lowerCheck);
        panel.add(digitsCheck);
        panel.add(symbolsCheck);
        panel.add(ambiguousCheck);

        return panel;
    }

    private JPanel createResultPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(CARD_COLOR);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        panel.add(passwordField, BorderLayout.NORTH);
        panel.add(strengthBar, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        btnPanel.setBackground(CARD_COLOR);

        JButton genBtn = createStyledButton("Generate 🔄", new Color(70, 120, 220));
        genBtn.addActionListener(this::onGenerate);
        
        JButton copyBtn = createStyledButton("Copy 📋", new Color(60, 60, 65));
        copyBtn.setToolTipText("Copy password to clipboard");
        copyBtn.addActionListener(e -> {
            String pw = passwordField.getText();
            if (!pw.isEmpty()) {
                ClipboardUtils.copyToClipboard(pw);
                JOptionPane.showMessageDialog(this, "Password copied to clipboard!", "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        btnPanel.add(genBtn);
        btnPanel.add(copyBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(CARD_COLOR);
        panel.setBorder(new EmptyBorder(5, 5, 5, 5));
        
        JScrollPane scroll = new JScrollPane(historyTable);
        scroll.getViewport().setBackground(SECONDARY_COLOR);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        panel.add(scroll, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new GridLayout(1, 2, 5, 0));
        bottomPanel.setBackground(CARD_COLOR);

        JButton clearBtn = createStyledButton("Clear 🗑️", new Color(180, 70, 70));
        clearBtn.addActionListener(e -> {
            history.clear();
            refreshHistory();
            StorageManager.saveHistory(history);
        });

        JButton exportBtn = createStyledButton("Export 💾", new Color(50, 150, 100));
        exportBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                StorageManager.exportToText(history, chooser.getSelectedFile());
            }
        });

        bottomPanel.add(clearBtn);
        bottomPanel.add(exportBtn);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        panel.setPreferredSize(new Dimension(0, 300));
        return panel;
    }

    private JPanel createSection(String title, JPanel component) {
        JPanel section = new JPanel(new BorderLayout(8, 8));
        section.setBackground(BG_COLOR);
        JLabel lbl = new JLabel(title);
        lbl.setForeground(MUTED_TEXT);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 10));
        section.add(lbl, BorderLayout.NORTH);
        
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(CARD_COLOR);
        wrapper.setBorder(BorderFactory.createLineBorder(SECONDARY_COLOR, 1));
        wrapper.add(component);
        
        section.add(wrapper, BorderLayout.CENTER);
        return section;
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2.setColor(bg.darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(bg.brighter());
                } else {
                    g2.setColor(bg);
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                
                // Draw text manually for better control
                FontMetrics fm = g.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g.setColor(getForeground());
                g.setFont(getFont());
                g.drawString(getText(), x, y);
            }
        };
        btn.setContentAreaFilled(false);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(12, 20, 12, 20));
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }


    private void onGenerate(ActionEvent e) {
        try {
            PasswordEngine.GenerationOptions options = new PasswordEngine.GenerationOptions(
                    lengthSlider.getValue(),
                    upperCheck.isSelected(),
                    lowerCheck.isSelected(),
                    digitsCheck.isSelected(),
                    symbolsCheck.isSelected(),
                    ambiguousCheck.isSelected()
            );

            String password = engine.generate(options);
            passwordField.setText(password);

            PasswordStrength.Strength strength = PasswordStrength.evaluate(password);
            updateStrengthBar(strength);

            PasswordEntry entry = new PasswordEntry(password, strength);
            history.addEntry(entry);
            refreshHistory();
            StorageManager.saveHistory(history);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateStrengthBar(PasswordStrength.Strength strength) {
        int val = 0;
        Color color = Color.GRAY;
        switch (strength) {
            case VERY_WEAK -> { val = 20; color = new Color(255, 80, 80); }
            case WEAK -> { val = 40; color = new Color(255, 160, 60); }
            case MEDIUM -> { val = 60; color = new Color(255, 230, 80); }
            case STRONG -> { val = 80; color = new Color(130, 220, 100); }
            case VERY_STRONG -> { val = 100; color = new Color(80, 220, 255); }
        }
        strengthBar.setValue(val);
        strengthBar.setString(strength.getLabel());
        strengthBar.setForeground(color);
    }

    private void refreshHistory() {
        tableModel.setRowCount(0);
        for (PasswordEntry entry : history.getEntries()) {
            tableModel.addRow(new Object[]{
                    entry.getFormattedTimestamp(),
                    entry.getPassword(),
                    entry.getStrength().getLabel()
            });
        }
    }
}

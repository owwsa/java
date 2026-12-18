

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.JFileChooser;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * Graphical front end for the password vault. It reuses the whole backend
 * unchanged and adds: a styled window, live strength, copy/delete, breach
 * checking, and steganography (hide the vault in an image, plus a prank image).
 */
public class VaultGUI {

    private static final Color HEADER_BG = new Color(31, 41, 55);
    private static final Color HEADER_FG = Color.WHITE;
    private static final Color STRONG = new Color(0, 150, 0);
    private static final Color MEDIUM = new Color(200, 120, 0);
    private static final Color WEAK = new Color(200, 0, 0);
    private static final Color MUTED = new Color(120, 120, 120);

    // tags that mark what a hidden payload is
    private static final byte[] VAULT_TAG = "VAULT:".getBytes(StandardCharsets.UTF_8);
    private static final String SURPRISE_TAG = "SURPRISE:";

    private final Vault vault;
    private final VaultStorage storage;
    private final char[] master;
    private final PasswordGenerator generator = new PasswordGenerator();
    private final StrengthChecker strengthChecker = new StrengthChecker();

    private JTextField siteField;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel strengthLabel;
    private JLabel status;
    private JTable table;
    private DefaultTableModel tableModel;

    private VaultGUI(Vault vault, VaultStorage storage, char[] master) {
        this.vault = vault;
        this.storage = storage;
        this.master = master;
    }

    // ================= startup =================
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        Path file = Path.of("vault.dat");
        Encryptor encryptor = new AesEncryptor();
        VaultStorage storage = new VaultStorage(encryptor, file);

        char[] master = askMasterPassword();
        if (master == null) return;

        Vault vault;
        if (Files.exists(file)) {
            try {
                vault = storage.load(master);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Wrong master password or unreadable file.",
                        "Cannot unlock", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } else {
            vault = new Vault();
        }

        VaultGUI app = new VaultGUI(vault, storage, master);
        SwingUtilities.invokeLater(app::buildAndShow);
    }

    private static char[] askMasterPassword() {
        JPasswordField pwField = new JPasswordField();
        int result = JOptionPane.showConfirmDialog(null, pwField, "Enter master password",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return null;
        char[] pw = pwField.getPassword();
        return pw.length == 0 ? null : pw;
    }

    // ================= window =================
    private void buildAndShow() {
        JFrame window = new JFrame("Password Vault");
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setLayout(new BorderLayout());
        window.add(buildHeader(), BorderLayout.NORTH);
        window.add(buildCenter(), BorderLayout.CENTER);
        window.setSize(620, 580);
        window.setMinimumSize(new Dimension(520, 480));
        window.setLocationRelativeTo(null);
        refreshTable();
        window.setVisible(true);
    }

    private JPanel buildHeader() {
        JLabel title = new JLabel("Password Vault", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(HEADER_FG);
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(HEADER_BG);
        header.setBorder(BorderFactory.createEmptyBorder(14, 12, 14, 12));
        header.add(title, BorderLayout.CENTER);
        return header;
    }

    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        center.add(buildForm(), BorderLayout.NORTH);
        center.add(buildTable(), BorderLayout.CENTER);
        center.add(buildStatusBar(), BorderLayout.SOUTH);
        return center;
    }

    private JPanel buildForm() {
        siteField = new JTextField();
        usernameField = new JTextField();
        passwordField = new JPasswordField();
        strengthLabel = new JLabel("-");
        strengthLabel.setForeground(MUTED);

        JCheckBox showPw = new JCheckBox("Show");
        showPw.addActionListener(e ->
                passwordField.setEchoChar(showPw.isSelected() ? (char) 0 : '•'));

        passwordField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updateStrength(); }
            public void removeUpdate(DocumentEvent e) { updateStrength(); }
            public void changedUpdate(DocumentEvent e) { updateStrength(); }
        });

        JPanel pwRow = new JPanel(new BorderLayout(6, 0));
        pwRow.add(passwordField, BorderLayout.CENTER);
        pwRow.add(showPw, BorderLayout.EAST);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.fill = GridBagConstraints.HORIZONTAL;
        addRow(form, g, 0, "Site:", siteField);
        addRow(form, g, 1, "Username:", usernameField);
        addRow(form, g, 2, "Password:", pwRow);
        addRow(form, g, 3, "Strength:", strengthLabel);
        return form;
    }

    private void addRow(JPanel form, GridBagConstraints g, int row, String label, java.awt.Component field) {
        g.gridx = 0; g.gridy = row; g.weightx = 0;
        form.add(new JLabel(label), g);
        g.gridx = 1; g.weightx = 1;
        form.add(field, g);
    }

    private JPanel buildTable() {
        tableModel = new DefaultTableModel(new Object[]{"Site", "Username", "Strength"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));

        JPanel row1 = new JPanel(new GridLayout(1, 0, 8, 0));
        row1.add(makeButton("Generate", e -> onGenerate()));
        row1.add(makeButton("Add / Update", e -> onAdd()));
        row1.add(makeButton("Copy password", e -> onCopy()));
        row1.add(makeButton("Delete", e -> onDelete()));

        JPanel row2 = new JPanel(new GridLayout(1, 0, 8, 0));
        row2.add(makeButton("Check breaches", e -> onCheckBreaches()));
        row2.add(makeButton("Hide in image", e -> onHideInImage()));
        row2.add(makeButton("Load from image", e -> onLoadFromImage()));
        row2.add(makeButton("Make surprise", e -> onMakeSurprise()));

        JPanel buttons = new JPanel(new GridLayout(2, 1, 0, 6));
        buttons.add(row1);
        buttons.add(row2);

        JPanel wrap = new JPanel(new BorderLayout(0, 8));
        wrap.add(buttons, BorderLayout.NORTH);
        wrap.add(new JScrollPane(table), BorderLayout.CENTER);
        return wrap;
    }

    private JButton makeButton(String text, java.awt.event.ActionListener action) {
        JButton b = new JButton(text);
        b.addActionListener(action);
        return b;
    }

    private JPanel buildStatusBar() {
        status = new JLabel("Vault unlocked. " + vault.size() + " entr"
                + (vault.size() == 1 ? "y" : "ies") + " loaded.");
        JPanel bar = new JPanel(new BorderLayout());
        bar.add(status, BorderLayout.WEST);
        bar.add(Box.createVerticalStrut(4), BorderLayout.SOUTH);
        return bar;
    }

    // ================= actions =================
    private void updateStrength() {
        String pw = new String(passwordField.getPassword());
        if (pw.isEmpty()) {
            strengthLabel.setText("-");
            strengthLabel.setForeground(MUTED);
            return;
        }
        PasswordStrength s = strengthChecker.check(pw);
        strengthLabel.setText(s.toString());
        strengthLabel.setForeground(colorFor(s));
    }

    private Color colorFor(PasswordStrength s) {
        if (s == PasswordStrength.STRONG) return STRONG;
        if (s == PasswordStrength.MEDIUM) return MEDIUM;
        return WEAK;
    }

    private void onGenerate() {
        passwordField.setText(generator.generate(16));
    }

    private void onAdd() {
        String site = siteField.getText();
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        if (vault.contains(site, username)) {
            int ok = JOptionPane.showConfirmDialog(null, "This login already exists. Overwrite it?",
                    "Confirm overwrite", JOptionPane.YES_NO_OPTION);
            if (ok != JOptionPane.YES_OPTION) { status.setText("Cancelled."); return; }
        }
        try {
            boolean isNew = vault.add(new Credential(site, username, password));
            save();
            refreshTable();
            siteField.setText(""); usernameField.setText(""); passwordField.setText("");
            status.setText(isNew ? "Saved new entry." : "Updated existing entry.");
        } catch (IllegalArgumentException ex) {
            status.setText("Error: " + ex.getMessage());
        }
    }

    private void onCopy() {
        Credential c = selectedCredential();
        if (c == null) { status.setText("Select an entry first."); return; }
        Toolkit.getDefaultToolkit().getSystemClipboard()
                .setContents(new StringSelection(c.getPassword()), null);
        status.setText("Password for " + c.getSite() + " copied to clipboard.");
    }

    private void onDelete() {
        Credential c = selectedCredential();
        if (c == null) { status.setText("Select an entry first."); return; }
        int ok = JOptionPane.showConfirmDialog(null, "Delete the entry for " + c.getSite() + "?",
                "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        vault.remove(c.getSite(), c.getUsername());
        save();
        refreshTable();
        status.setText("Deleted " + c.getSite() + ".");
    }

    private void onCheckBreaches() {
        status.setText("Checking passwords against the breach database...");
        StringBuilder report = new StringBuilder();
        for (Credential c : vault.getAll()) {
            try {
                int count = BreachChecker.countBreaches(c.getPassword());
                report.append(c.getSite()).append(" (").append(c.getUsername()).append("): ")
                        .append(count > 0 ? "BREACHED " + count + " times" : "safe").append("\n");
            } catch (Exception ex) {
                report.append(c.getSite()).append(": could not check\n");
            }
        }
        JOptionPane.showMessageDialog(null,
                report.length() == 0 ? "No entries to check." : report.toString(),
                "Breach check", JOptionPane.INFORMATION_MESSAGE);
        status.setText("Breach check done.");
    }

    // ---- steganography ----
    private void onHideInImage() {
        File cover = chooseOpen("Choose a cover image (PNG)");
        if (cover == null) return;
        File out = chooseSavePng("Save vault image as (PNG)");
        if (out == null) return;
        try {
            byte[] payload = concat(VAULT_TAG, storage.encryptVault(vault, master));
            Steganography.hide(payload, ImageIO.read(cover), out);
            status.setText("Vault hidden inside " + out.getName());
        } catch (Exception ex) {
            status.setText("Hide failed: " + ex.getMessage());
        }
    }

    private void onMakeSurprise() {
        String msg = JOptionPane.showInputDialog("Surprise message:");
        if (msg == null || msg.isBlank()) return;
        File cover = chooseOpen("Choose a cover image (PNG)");
        if (cover == null) return;
        File out = chooseSavePng("Save surprise image as (PNG)");
        if (out == null) return;
        try {
            byte[] payload = (SURPRISE_TAG + msg).getBytes(StandardCharsets.UTF_8);
            Steganography.hide(payload, ImageIO.read(cover), out);
            status.setText("Surprise image saved: " + out.getName());
        } catch (Exception ex) {
            status.setText("Failed: " + ex.getMessage());
        }
    }

    private void onLoadFromImage() {
        File imgFile = chooseOpen("Choose an image");
        if (imgFile == null) return;
        try {
            byte[] payload = Steganography.extract(ImageIO.read(imgFile));
            String asText = new String(payload, StandardCharsets.UTF_8);

            if (asText.startsWith(SURPRISE_TAG)) {                       // a prank image
                SurpriseAnimation.show(asText.substring(SURPRISE_TAG.length()));
                status.setText("Surprise!");
            } else if (startsWith(payload, VAULT_TAG)) {                 // a vault image
                byte[] enc = Arrays.copyOfRange(payload, VAULT_TAG.length, payload.length);
                Vault loaded = storage.decryptVault(enc, master);
                for (Credential c : loaded.getAll()) vault.add(c);
                refreshTable();
                status.setText("Loaded " + loaded.size() + " entries from " + imgFile.getName());
            } else {                                                     // nothing of ours
                status.setText("This image does not contain a hidden vault.");
            }
        } catch (WrongMasterPasswordException ex) {
            status.setText("Wrong master password for this image.");
        } catch (Exception ex) {
            status.setText("This image does not contain a hidden vault.");
        }
    }

    // ================= helpers =================
    private Credential selectedCredential() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        try {
            return vault.find((String) tableModel.getValueAt(row, 0),
                    (String) tableModel.getValueAt(row, 1));
        } catch (EntryNotFoundException e) {
            return null;
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Credential c : vault.getAll()) {
            PasswordStrength s = strengthChecker.check(c.getPassword());
            tableModel.addRow(new Object[]{c.getSite(), c.getUsername(), s.toString()});
        }
    }

    private void save() {
        try {
            storage.save(vault, master);
        } catch (Exception e) {
            status.setText("Saved in memory, but writing the file failed.");
        }
    }

    private File chooseOpen(String title) {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle(title);
        return fc.showOpenDialog(null) == JFileChooser.APPROVE_OPTION ? fc.getSelectedFile() : null;
    }

    private File chooseSavePng(String title) {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle(title);
        if (fc.showSaveDialog(null) != JFileChooser.APPROVE_OPTION) return null;
        File f = fc.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(".png"))
            f = new File(f.getParentFile(), f.getName() + ".png");
        return f;
    }

    private static boolean startsWith(byte[] data, byte[] prefix) {
        if (data.length < prefix.length) return false;
        for (int i = 0; i < prefix.length; i++)
            if (data[i] != prefix[i]) return false;
        return true;
    }

    private static byte[] concat(byte[] a, byte[] b) {
        byte[] r = new byte[a.length + b.length];
        System.arraycopy(a, 0, r, 0, a.length);
        System.arraycopy(b, 0, r, a.length, b.length);
        return r;
    }
}
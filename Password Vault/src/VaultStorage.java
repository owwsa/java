import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;

public class VaultStorage {
    private final Encryptor encryptor;
    private final Path file;

    public VaultStorage(Encryptor encryptor, Path file) {
        this.encryptor = encryptor;
        this.file = file;
    }

    private static byte[] toBytes(Vault vault) {
        StringBuilder sb = new StringBuilder();
        for (Credential c : vault.getAll())
            sb.append(c.getSite()).append(";").append(c.getUsername()).append(";")
                    .append(c.getPassword()).append("\n");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private static Vault fromBytes(byte[] plain) {
        Vault vault = new Vault();
        for (String line : new String(plain, StandardCharsets.UTF_8).split("\n")) {
            if (line.isBlank()) continue;
            String[] p = line.split(";");
            vault.add(new Credential(p[0], p[1], p[2]));
        }
        return vault;
    }

    public void save(Vault vault, char[] master) throws GeneralSecurityException, IOException {
        Files.write(file, encryptor.encrypt(toBytes(vault), master));
    }

    public Vault load(char[] master) throws IOException, WrongMasterPasswordException {
        try {
            return fromBytes(encryptor.decrypt(Files.readAllBytes(file), master));
        } catch (GeneralSecurityException e) {
            throw new WrongMasterPasswordException("Wrong master password", e);
        }
    }

    // raw encrypt/decrypt so the GUI can hide/extract in images
    public byte[] encryptVault(Vault vault, char[] master) throws GeneralSecurityException {
        return encryptor.encrypt(toBytes(vault), master);
    }

    public Vault decryptVault(byte[] encrypted, char[] master) throws WrongMasterPasswordException {
        try {
            return fromBytes(encryptor.decrypt(encrypted, master));
        } catch (GeneralSecurityException e) {
            throw new WrongMasterPasswordException("Wrong master password", e);
        }
    }
}
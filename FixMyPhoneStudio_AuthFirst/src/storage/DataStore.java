package storage;

import repair.RepairShop;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

// DataStore saves the whole shop to a file and loads it again (object serialization).
public class DataStore {
    private static final File FOLDER = new File(System.getProperty("user.home"), ".fixmyphone");
    private static final File FILE = new File(FOLDER, "shop.dat");

    // Turns a password into a long code (SHA-256) so the real password is not stored
    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            String hex = "";
            for (byte b : bytes) {
                hex = hex + String.format("%02x", b);
            }
            return hex;
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public static RepairShop load() throws IOException, ClassNotFoundException {
        if (!FILE.exists()) {
            return new RepairShop();   // first run: start with an empty shop
        }
        ObjectInputStream in = new ObjectInputStream(new FileInputStream(FILE));
        try {
            return (RepairShop) in.readObject();
        } finally {
            in.close();
        }
    }

    public static void save(RepairShop shop) throws IOException {
        FOLDER.mkdirs();
        File temp = new File(FOLDER, "shop.tmp");
        try {
            // write to a temporary file first, then replace the real file
            ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(temp));
            out.writeObject(shop);
            out.close();
            Files.move(temp.toPath(), FILE.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } finally {
            // finally always runs: remove the temporary file if it is still there
            temp.delete();
        }
    }
}

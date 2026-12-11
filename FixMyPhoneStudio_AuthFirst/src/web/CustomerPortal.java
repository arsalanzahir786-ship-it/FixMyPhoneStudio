
package web;

import com.sun.net.httpserver.*;
import repair.*;
import devices.Phone;
import customers.CustomerManager;
import notifications.Notifier;
import storage.DataStore;
import storage.PhotoStore;

import javax.swing.SwingUtilities;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import java.io.*;

public class CustomerPortal {

    private final RepairShop shop;

    private final Properties accounts = new Properties();

    private final Map<String, String> sessions = new HashMap<>();

    private final Path folder = Path.of(
            System.getProperty("user.home"),
            ".fixmyphone", "portal");

    private final SecureRandom random = new SecureRandom();

    private static int port = 8080;

    private static final String[][] PHONES = {

        // Samsung
        {"Samsung", "A05", "3500"},
        {"Samsung", "A05s", "4200"},
        {"Samsung", "A06", "3800"},
        {"Samsung", "A12", "3500"},
        {"Samsung", "A13", "4000"},
        {"Samsung", "A14", "4500"},
        {"Samsung", "A15", "7500"},
        {"Samsung", "A16", "8500"},
        {"Samsung", "A24", "9500"},
        {"Samsung", "A25", "11000"},
        {"Samsung", "A32", "9500"},
        {"Samsung", "A54", "16000"},
        {"Samsung", "S21", "22000"},
        {"Samsung", "S22", "28000"},
        {"Samsung", "S23", "35000"},

        // Vivo
        {"Vivo", "Y02", "2500"},
        {"Vivo", "Y03", "2800"},
        {"Vivo", "Y16", "3000"},
        {"Vivo", "Y17s", "3200"},
        {"Vivo", "Y18", "3500"},
        {"Vivo", "Y19", "3500"},
        {"Vivo", "Y20", "3000"},
        {"Vivo", "Y21", "3200"},
        {"Vivo", "Y22", "3500"},
        {"Vivo", "Y27", "4000"},
        {"Vivo", "Y28", "4200"},
        {"Vivo", "Y36", "4500"},
        {"Vivo", "V40 Lite", "8500"},
        {"Vivo", "V50 Lite", "9500"},
        {"Vivo", "V60 Lite", "10000"},

        // Oppo
        {"Oppo", "A12", "2800"},
        {"Oppo", "A15", "3000"},
        {"Oppo", "A16", "3200"},
        {"Oppo", "A17", "3500"},
        {"Oppo", "A18", "3500"},
        {"Oppo", "A31", "3800"},
        {"Oppo", "A38", "4000"},
        {"Oppo", "A54", "4000"},
        {"Oppo", "A57", "4200"},
        {"Oppo", "A58", "4500"},
        {"Oppo", "A60", "4800"},
        {"Oppo", "A78", "8500"},
        {"Oppo", "A79", "5500"},
        {"Oppo", "Reno 11", "14000"},
        {"Oppo", "Reno 12", "16000"},

        // Infinix
        {"Infinix", "Smart 6", "2500"},
        {"Infinix", "Smart 7", "2800"},
        {"Infinix", "Smart 8", "3000"},
        {"Infinix", "Smart 9", "3200"},
        {"Infinix", "Hot 10", "3000"},
        {"Infinix", "Hot 11", "3200"},
        {"Infinix", "Hot 12", "3500"},
        {"Infinix", "Hot 20", "3800"},
        {"Infinix", "Hot 30", "4000"},
        {"Infinix", "Hot 40", "4500"},
        {"Infinix", "Hot 50", "5000"},
        {"Infinix", "Note 40", "9500"},

        // Tecno
        {"Tecno", "Spark 6", "2500"},
        {"Tecno", "Spark 7", "2800"},
        {"Tecno", "Spark 8", "3000"},
        {"Tecno", "Spark 9", "3200"},
        {"Tecno", "Spark 10", "3500"},
        {"Tecno", "Spark 20", "4000"},
        {"Tecno", "Spark 30", "4500"},
        {"Tecno", "Pop 5", "2200"},
        {"Tecno", "Pop 7", "2600"},
        {"Tecno", "Pop 8", "2800"},
        {"Tecno", "Camon 20", "8500"},
        {"Tecno", "Camon 30", "10000"},

        // Redmi
        {"Redmi", "9", "3000"},
        {"Redmi", "10", "3500"},
        {"Redmi", "12", "4000"},
        {"Redmi", "13", "4500"},
        {"Redmi", "Note 9", "4000"},
        {"Redmi", "Note 10", "8000"},
        {"Redmi", "Note 11", "8500"},
        {"Redmi", "Note 12", "9500"},
        {"Redmi", "Note 13", "10500"},
        {"Redmi", "Note 14", "12000"},

        // Apple
        {"Apple", "iPhone 7", "4500"},
        {"Apple", "iPhone 8", "5000"},
        {"Apple", "iPhone X", "9000"},
        {"Apple", "iPhone XR", "7500"},
        {"Apple", "iPhone XS", "10000"},
        {"Apple", "iPhone 11", "9500"},
        {"Apple", "iPhone 12", "18000"},
        {"Apple", "iPhone 13", "22000"},
        {"Apple", "iPhone 14", "28000"},
        {"Apple", "iPhone 15", "35000"},

        // Realme
        {"Realme", "C11", "2800"},
        {"Realme", "C21", "3000"},
        {"Realme", "C25", "3500"},
        {"Realme", "C35", "4000"},
        {"Realme", "C53", "4500"},
        {"Realme", "C55", "4800"},
        {"Realme", "C67", "5500"},

        // Xiaomi
        {"Xiaomi", "Mi 11", "18000"},
        {"Xiaomi", "12", "22000"},
        {"Xiaomi", "13", "28000"},
        {"Xiaomi", "14", "35000"}
    };

    public CustomerPortal(RepairShop shop) {
        this.shop = shop;
    }

    public static String getUrl() {
        return "http://127.0.0.1:" + port;
    }

    public static void main(String[] args) throws Exception {
        new CustomerPortal(DataStore.load()).start();
    }

    public void start() throws Exception {

        Files.createDirectories(folder);

        Path accountFile = folder.resolve("accounts.properties");

        if (Files.exists(accountFile)) {

            try (InputStream in = Files.newInputStream(accountFile)) {
                accounts.load(in);
            }
        }

        HttpServer server;

        try {

            server = HttpServer.create(
                    new InetSocketAddress("127.0.0.1", 8080), 0);

        } catch (BindException e) {

            server = HttpServer.create(
                    new InetSocketAddress("127.0.0.1", 0), 0);
        }

        port = server.getAddress().getPort();

        server.createContext("/", this::handle);

        server.start();

        System.out.println("Customer website: " + getUrl());
    }

    private String token() {

        byte[] bytes = new byte[32];

        random.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    private String hash(String password, String salt)
            throws Exception {

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt.getBytes(StandardCharsets.UTF_8),
                120000,
                256);

        try {

            byte[] result = SecretKeyFactory
                    .getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec)
                    .getEncoded();

            return Base64.getEncoder().encodeToString(result);

        } finally {

            spec.clearPassword();
        }
    }

    private void persist() throws IOException {

        try (OutputStream out = Files.newOutputStream(
                folder.resolve("accounts.properties"))) {

            accounts.store(out, "Customer accounts");
        }
    }

    private Map<String, String> form(HttpExchange exchange)
            throws IOException {

        byte[] bytes = exchange.getRequestBody()
                .readNBytes(8_000_001);

        if (bytes.length > 8_000_000) {
            throw new IllegalArgumentException("Upload too large.");
        }

        Map<String, String> data = new HashMap<>();

        String body = new String(bytes, StandardCharsets.UTF_8);

        for (String item : body.split("&")) {

            String[] pair = item.split("=", 2);

            if (pair.length == 2) {

                data.put(
                    URLDecoder.decode(pair[0], StandardCharsets.UTF_8),
                    URLDecoder.decode(pair[1], StandardCharsets.UTF_8)
                );
            }
        }

        return data;
    }

    private String user(HttpExchange exchange) {

        String cookie = exchange.getRequestHeaders()
                .getFirst("Cookie");

        if (cookie != null) {

            for (String item : cookie.split(";")) {

                if (item.trim().startsWith("sid=")) {

                    return sessions.get(
                            item.trim().substring(4));
                }
            }
        }

        return null;
    }

    private void reply(HttpExchange exchange, int status,
                       String type, String body)
            throws IOException {

        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type", type + "; charset=utf-8");

        exchange.getResponseHeaders().set(
                "Cache-Control", "no-store");

        exchange.getResponseHeaders().set(
                "X-Content-Type-Options", "nosniff");

        exchange.sendResponseHeaders(status, bytes.length);

        try (OutputStream out = exchange.getResponseBody()) {

            out.write(bytes);
        }
    }

    private void handle(HttpExchange exchange)
            throws IOException {

        try {

            String path = exchange.getRequestURI().getPath();

            String method = exchange.getRequestMethod();

            String currentUser = user(exchange);

            if (path.equals("/") && method.equals("GET")) {

                try (InputStream in = getClass()
                        .getResourceAsStream("/web/index.html")) {

                    if (in == null) {

                        reply(exchange, 500, "text/plain",
                                "index.html not found.");

                        return;
                    }

                    String html = new String(
                            in.readAllBytes(),
                            StandardCharsets.UTF_8);

                    if (currentUser == null) {

                        html = html.replaceAll(
                            "(?s)<!--PRIVATE_START-->.*?<!--PRIVATE_END-->",
                            "");

                    } else {

                        html = html.replace(
                                "class=\"card auth\"",
                                "class=\"card auth\" hidden")
                                .replace("hidden hidden", "hidden");
                    }

                    reply(exchange, 200, "text/html", html);
                }

                return;
            }

            if (path.equals("/session") && method.equals("GET")) {

                reply(exchange,
                        currentUser == null ? 401 : 200,
                        "text/plain",
                        currentUser == null ? "" :
                            accounts.getProperty(
                                "name." + currentUser, "Customer"));

                return;
            }

            if (path.equals("/orders") && method.equals("GET")) {

                if (currentUser == null) {

                    reply(exchange, 401, "text/plain",
                            "Sign in first.");

                    return;
                }

                StringBuilder orders = new StringBuilder();

                SwingUtilities.invokeAndWait(() -> {

                    for (RepairJob job : shop.getJobs()) {

                        String owner = job.getPortalEmail();

                        if (owner == null) {

                            // jobs booked before accounts were linked
                            owner = accounts.getProperty(
                                    "job." + job.getJobId());
                        }

                        if (currentUser.equals(owner)) {

                            String amount = "awaiting estimate";

                            if (!job.getStatus().equals("Opened")) {

                                amount = "PKR " + String.format(
                                        "%.2f", job.getBill());
                            }

                            String payment = "";

                            if (job.getStatus().equals("Done")) {

                                payment = job.isPaid()
                                        ? " | Paid" : " | Unpaid";
                            }

                            orders.append("#")
                                  .append(job.getJobId())
                                  .append(" | ")
                                  .append(job.getDevice().getName())
                                  .append(" | ")
                                  .append(job.getStatus())
                                  .append(" | registered ")
                                  .append(job.getRegistrationDate())
                                  .append(job.getCompletionDate() == null
                                          ? "" : " | completed "
                                          + job.getCompletionDate())
                                  .append(" | ")
                                  .append(amount)
                                  .append(payment)
                                  .append("\n");
                        }
                    }
                });

                reply(exchange, 200, "text/plain",
                        orders.length() == 0
                        ? "No bookings yet."
                        : orders.toString());

                return;
            }

            if (path.equals("/notifications") && method.equals("GET")) {

                if (currentUser == null) {

                    reply(exchange, 401, "text/plain",
                            "Sign in first.");

                    return;
                }

                String myContact = accounts.getProperty(
                        "contact." + currentUser, "");

                List<String> messages =
                        new Notifier().historyFor(myContact);

                StringBuilder text = new StringBuilder();

                // newest message first
                for (int i = messages.size() - 1; i >= 0; i--) {

                    text.append(messages.get(i)).append("\n\n");
                }

                reply(exchange, 200, "text/plain",
                        text.length() == 0
                        ? "No messages yet."
                        : text.toString().trim());

                return;
            }

            if (!method.equals("POST")) {

                reply(exchange, 404, "text/plain", "Not found.");

                return;
            }

            String origin = exchange.getRequestHeaders()
                    .getFirst("Origin");

            if (origin != null
                    && !origin.equals("http://localhost:" + port)
                    && !origin.equals(getUrl())) {

                reply(exchange, 403, "text/plain",
                        "Invalid origin.");

                return;
            }

            Map<String, String> data = form(exchange);

            String email = data.getOrDefault("email", "")
                    .trim().toLowerCase(Locale.ROOT);

            String password = data.getOrDefault("password", "");

            if (path.equals("/register")) {

                String name = data.getOrDefault("name", "").trim();

                String contact = data.getOrDefault("contact", "").trim();

                if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")
                        || password.length() < 8
                        || name.isBlank()
                        || contact.isBlank()
                        || accounts.containsKey("hash." + email)) {

                    throw new IllegalArgumentException(
                            "Enter valid details, a unique email "
                            + "and a password of at least 8 characters.");
                }

                // Link the website account to a Customer record of the shop.
                // An existing customer with the same contact number is reused.
                Exception[] linkError = {null};

                SwingUtilities.invokeAndWait(() -> {

                    try {

                        new CustomerManager(shop)
                                .linkWebAccount(name, contact, email);

                        DataStore.save(shop);

                    } catch (Exception e) {

                        linkError[0] = e;
                    }
                });

                if (linkError[0] != null) {

                    throw linkError[0];
                }

                String salt = token();

                accounts.setProperty("salt." + email, salt);

                accounts.setProperty(
                        "hash." + email, hash(password, salt));

                accounts.setProperty("name." + email, name);

                accounts.setProperty("contact." + email, contact);

                persist();

                reply(exchange, 200, "text/plain",
                        "Account created successfully. Sign in now.");

                return;
            }

            if (path.equals("/login")) {

                String salt = accounts.getProperty("salt." + email);

                String savedHash = accounts.getProperty("hash." + email);

                if (salt == null || savedHash == null
                        || !MessageDigest.isEqual(
                            hash(password, salt).getBytes(
                                    StandardCharsets.UTF_8),
                            savedHash.getBytes(StandardCharsets.UTF_8))) {

                    reply(exchange, 401, "text/plain",
                            "Invalid email or password.");

                    return;
                }

                String session = token();

                sessions.put(session, email);

                exchange.getResponseHeaders().add(
                        "Set-Cookie",
                        "sid=" + session
                        + "; HttpOnly; SameSite=Strict; Path=/");

                reply(exchange, 200, "text/plain",
                        "Signed in successfully.");

                return;
            }

            if (currentUser == null) {

                reply(exchange, 401, "text/plain", "Sign in first.");

                return;
            }

            if (path.equals("/logout")) {

                sessions.values().removeIf(currentUser::equals);

                exchange.getResponseHeaders().add(
                        "Set-Cookie",
                        "sid=; Max-Age=0; Path=/; HttpOnly; SameSite=Strict");

                reply(exchange, 200, "text/plain", "Signed out.");

                return;
            }

            String brand = data.getOrDefault("brand", "").trim();

            String model = data.getOrDefault("model", "").trim();

            String fault = data.getOrDefault("fault", "").trim();

            String photo = data.getOrDefault("photo", "");

            if (brand.isBlank() || model.isBlank() || fault.isBlank()) {

                throw new IllegalArgumentException(
                        "Please enter complete phone details.");
            }

            if (!photo.isEmpty()) {

                byte[] image = Base64.getDecoder().decode(photo);

                if (image.length > 4_000_000
                        || image.length < 3
                        || image[0] != (byte) 255
                        || image[1] != (byte) 216
                        || image[2] != (byte) 255) {

                    throw new IllegalArgumentException(
                            "Choose a JPEG photo under 4 MB.");
                }
            }

            if (path.equals("/diagnose")) {

                reply(exchange, 200, "text/plain",
                        diagnose(brand, model, fault, photo));

                return;
            }

            if (path.equals("/book")) {

                int[] jobId = {0};

                Exception[] error = {null};

                SwingUtilities.invokeAndWait(() -> {

                    try {

                        if (shop.getTechnicians().isEmpty()) {

                            throw new IllegalArgumentException(
                                    "No technician available.");
                        }

                        String name = accounts.getProperty(
                                "name." + currentUser);

                        String contact = accounts.getProperty(
                                "contact." + currentUser);

                        Phone device = new Phone(brand, model, name);

                        device.setFault(fault);

                        RepairJob job = new RepairJob(
                                shop.nextId(),
                                device,
                                shop.getTechnicians().get(0),
                                contact);

                        new CustomerManager(shop)
                                .linkWebAccount(name, contact, currentUser);

                        job.setPortalEmail(currentUser);

                        PhotoStore.delete(job.getJobId());

                        shop.addJob(job);

                        jobId[0] = job.getJobId();

                        DataStore.save(shop);

                        try {

                            new Notifier().sendReceived(job);

                        } catch (IOException notifyError) {

                            // the booking is saved even if the message is not
                            notifyError.printStackTrace();
                        }

                    } catch (Exception e) {

                        error[0] = e;
                    }
                });

                if (error[0] != null) {

                    throw error[0];
                }

                accounts.setProperty(
                        "job." + jobId[0], currentUser);

                if (!photo.isEmpty()) {

                    PhotoStore.save(
                            jobId[0],
                            Base64.getDecoder().decode(photo));
                }

                persist();

                reply(exchange, 200, "text/plain",
                        "Booking #" + jobId[0]
                        + " created successfully. "
                        + "Technician inspection pending. "
                        + "We have sent you a confirmation message.");

                return;
            }

            reply(exchange, 404, "text/plain", "Not found.");

        } catch (Exception e) {

            reply(exchange, 400, "text/plain",
                    e instanceof IllegalArgumentException
                    ? e.getMessage()
                    : "Request failed. Check server configuration.");
        }
    }

    private String normalize(String value) {

        return value.toLowerCase(Locale.ROOT)
                    .replaceAll("[^a-z0-9]", "");
    }

    private String phoneKey(String brand, String model) {

        String b = normalize(brand);

        String m = normalize(model);

        if (b.equals("iphone")) {

            b = "apple";
        }

        if (b.equals("apple") && !m.startsWith("iphone")) {

            m = "iphone" + m;
        }

        if (b.equals("xiaomi") && m.startsWith("redmi")) {

            b = "redmi";
        }

        if (b.equals("samsung") && m.startsWith("galaxy")) {

            m = m.substring(6);
        }

        if (m.startsWith(b)) {

            m = m.substring(b.length());
        }

        return b + ":" + m;
    }

    private String partType(String fault) {

        String text = fault.toLowerCase(Locale.ROOT);

        if (text.matches(".*(screen|display|lcd|touch|glass).*"))
            return "Screen replacement";

        if (text.matches(".*(charging port|charging jack|charging socket).*"))
            return "Charging port";

        if (text.contains("battery"))
            return "Battery replacement";

        if (text.matches(".*(back cover|housing|frame|body).*"))
            return "Back cover";

        if (text.contains("camera"))
            return "Camera replacement";

        if (text.contains("speaker"))
            return "Speaker replacement";

        return fault.replaceAll("[\\r\\n]", " ");
    }

    private Map<String, Integer> getEstimatedParts(
            String brand, String model) {

        Map<String, Integer> prices = new LinkedHashMap<>();

        String key = phoneKey(brand, model);

        for (String[] phone : PHONES) {

            if (phoneKey(phone[0], phone[1]).equals(key)) {

                int screen = Integer.parseInt(phone[2]);

                prices.put("Screen replacement", screen);

                prices.put("Battery replacement",
                        Math.max(1500, screen / 4));

                prices.put("Charging port",
                        Math.max(700, screen / 10));

                prices.put("Back cover",
                        Math.max(800, screen / 8));

                prices.put("Camera replacement",
                        Math.max(1200, screen / 5));

                prices.put("Speaker replacement",
                        Math.max(600, screen / 12));

                break;
            }
        }

        return prices;
    }

    private String diagnose(String brand, String model,
                            String fault, String photo)
            throws Exception {

        Map<String, Integer> estimates =
                getEstimatedParts(brand, model);

        Map<String, Double> inventory = new LinkedHashMap<>();

        String key = phoneKey(brand, model);

        SwingUtilities.invokeAndWait(() -> {

            for (var part : shop.getParts()) {

                if (phoneKey(part.brand, part.model).equals(key)) {

                    inventory.put(
                            partType(part.fault),
                            (double) part.price);
                }
            }
        });

        StringBuilder catalogue = new StringBuilder();

        for (Map.Entry<String, Double> entry : inventory.entrySet()) {

            catalogue.append(entry.getKey())
                     .append(": PKR ")
                     .append(entry.getValue())
                     .append(" (shop inventory)\n");
        }

        for (Map.Entry<String, Integer> entry : estimates.entrySet()) {

            if (!inventory.containsKey(entry.getKey())) {

                catalogue.append(entry.getKey())
                         .append(": PKR ")
                         .append(entry.getValue())
                         .append(" (sample estimate)\n");
            }
        }

        if (catalogue.length() == 0) {

            catalogue.append("No matching parts; request a quote.\n");
        }

        return "Preliminary repair assessment.\n"
                + "Phone: " + brand + " " + model + "\n"
                + "Reported fault: " + fault + "\n"
                + "Repair catalogue:\n"
                + catalogue
                + "Technician inspection required.";
    }
}

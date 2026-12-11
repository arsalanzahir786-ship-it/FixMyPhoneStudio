package notifications;

import repair.RepairJob;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Sends messages to the customer at three stages of a repair:
//   1. phone received (intake)   2. estimate ready   3. phone repaired, ready to collect
// No real SMS / email service is used (classroom project), so every message is
// saved in a text file: ~/.fixmyphone/notifications.txt
// The customer website reads the same file to show the messages of a customer.
public class Notifier {
    private static final File FOLDER = new File(System.getProperty("user.home"), ".fixmyphone");
    private static final File LOG_FILE = new File(FOLDER, "notifications.txt");
    private static final String LINE = "----------------------------------------";

    // ---------- Message texts ----------
    public String receivedMessage(RepairJob job) {
        String nl = System.lineSeparator();
        String message = "Dear " + job.getDevice().getOwnerName() + "," + nl;
        message = message + "We have received your " + job.getDevice().getName() + " at FixMyPhone." + nl;
        message = message + "Job number: #" + String.format("%04d", job.getJobId()) + nl;
        message = message + "Reported fault: " + job.getDevice().getFault() + nl;
        message = message + "Technician: " + job.getTechnician().getName() + nl;
        message = message + "We will send you the estimate after the inspection.";
        return message;
    }

    public String estimateMessage(RepairJob job) {
        String nl = System.lineSeparator();
        String message = "Dear " + job.getDevice().getOwnerName() + "," + nl;
        message = message + "The estimate for your " + job.getDevice().getName() + " is ready." + nl;
        message = message + "Job number: #" + String.format("%04d", job.getJobId()) + nl;
        message = message + "Parts: PKR " + String.format("%.2f", job.getQuotedParts()) + nl;
        message = message + "Labour: PKR " + String.format("%.2f", job.getQuotedLabour()) + nl;
        message = message + "Tax: " + String.format("%.2f", job.getTax()) + "%" + nl;
        message = message + "Total to pay: PKR " + String.format("%.2f", job.getBill()) + nl;
        message = message + "We will tell you when the phone is ready.";
        return message;
    }

    public String readyMessage(RepairJob job) {
        String nl = System.lineSeparator();
        String message = "Dear " + job.getDevice().getOwnerName() + "," + nl;
        message = message + "Good news! Your " + job.getDevice().getName() + " has been repaired." + nl;
        message = message + "It is ready to collect from FixMyPhone." + nl;
        message = message + "Job number: #" + String.format("%04d", job.getJobId()) + nl;
        if (job.getCompletionDate() != null) {
            message = message + "Repair completed on: " + job.getCompletionDate() + nl;
        }
        if (job.isPaid()) {
            message = message + "Payment: already paid." + nl;
        } else {
            message = message + "Amount to pay: PKR " + String.format("%.2f", job.getBill()) + nl;
        }
        message = message + "Thank you for choosing FixMyPhone.";
        return message;
    }

    // ---------- Sending ----------
    public String sendReceived(RepairJob job) throws IOException {
        return send(job, receivedMessage(job));
    }

    public String sendEstimate(RepairJob job) throws IOException {
        return send(job, estimateMessage(job));
    }

    public String sendReady(RepairJob job) throws IOException {
        return send(job, readyMessage(job));
    }

    // "Sends" the message: adds it to the notifications file and returns the text
    private String send(RepairJob job, String message) throws IOException {
        FOLDER.mkdirs();
        BufferedWriter out = null;
        try {
            out = new BufferedWriter(new FileWriter(LOG_FILE, true));   // true = add to the end
            out.write("[" + LocalDateTime.now().withNano(0) + "] To: " + job.getContact().trim());
            out.newLine();
            out.write(message);
            out.newLine();
            out.write(LINE);
            out.newLine();
        } finally {
            if (out != null) {
                out.close();
            }
        }
        return message;
    }

    // ---------- Reading ----------
    // All messages that were sent to one contact number (oldest first).
    // Each item has the date line, then the message.
    public List<String> historyFor(String contact) {
        List<String> found = new ArrayList<>();
        if (!LOG_FILE.exists()) {
            return found;
        }
        String wanted = "] To: " + contact.trim();
        BufferedReader in = null;
        try {
            in = new BufferedReader(new FileReader(LOG_FILE));
            String nl = System.lineSeparator();
            StringBuilder current = null;
            String line = in.readLine();
            while (line != null) {
                if (line.startsWith("[") && line.contains("] To: ")) {
                    // a new message starts here
                    if (line.endsWith(wanted)) {
                        current = new StringBuilder();
                        current.append(line.substring(1, line.indexOf("]")).replace("T", " ")).append(nl);
                    } else {
                        current = null;
                    }
                } else if (line.equals(LINE)) {
                    if (current != null) {
                        found.add(current.toString().trim());
                    }
                    current = null;
                } else if (current != null) {
                    current.append(line).append(nl);
                }
                line = in.readLine();
            }
        } catch (IOException e) {
            // if the file cannot be read, the customer simply sees no messages
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException e) {
                    // nothing more to do
                }
            }
        }
        return found;
    }
}

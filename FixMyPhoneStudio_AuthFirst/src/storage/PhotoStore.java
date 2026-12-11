package storage;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

// Keeps the photo that a customer uploads on the website.
// One photo per repair job: ~/.fixmyphone/portal/job-ID.jpg
// The website saves the photo here and the desktop app reads it from here.
public class PhotoStore {
    private static final File FOLDER = new File(System.getProperty("user.home"), ".fixmyphone/portal");

    public static File fileFor(int jobId) {
        return new File(FOLDER, "job-" + jobId + ".jpg");
    }

    public static boolean exists(int jobId) {
        return fileFor(jobId).exists();
    }

    public static void save(int jobId, byte[] image) throws IOException {
        FOLDER.mkdirs();
        FileOutputStream out = null;
        try {
            out = new FileOutputStream(fileFor(jobId));
            out.write(image);
        } finally {
            if (out != null) {
                out.close();
            }
        }
    }

    // Removes the photo of a job (used when a job is deleted or a new job reuses an id)
    public static void delete(int jobId) {
        File file = fileFor(jobId);
        if (file.exists()) {
            file.delete();
        }
    }
}

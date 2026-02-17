package nodomain.freeyourgadget.gadgetbridge.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Fire-and-forget POST to ntfy.sh for heartbeat/sync notifications.
 * Topic is SHA-256 of "im.qcic" (quis custodiet ipsos custodes).
 */
public class NtfyHelper {
    private static final Logger LOG = LoggerFactory.getLogger(NtfyHelper.class);
    private static final String TOPIC = "e18fb432047e65a45bafb9f0606118dc4624e20b6af8e980b95a70e2e7b46f09";
    private static final String BASE_URL = "https://ntfy.sh/" + TOPIC;

    public static void post(String title, String body, String tags) {
        new Thread(() -> {
            try {
                URL url = new URL(BASE_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Title", title);
                conn.setRequestProperty("Tags", tags);
                conn.setRequestProperty("Markdown", "yes");
                conn.setConnectTimeout(10_000);
                conn.setReadTimeout(10_000);
                conn.setDoOutput(true);
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(body.getBytes(StandardCharsets.UTF_8));
                }
                int code = conn.getResponseCode();
                LOG.info("ntfy POST {}: {}", code, title);
                conn.disconnect();
            } catch (Exception e) {
                LOG.warn("ntfy POST failed: {}", e.getMessage());
            }
        }, "ntfy-post").start();
    }
}

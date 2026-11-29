package de.art.jarvis.neubau;

import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** OpenAI-compatible server on the same phone only. No fallback or API key. */
final class LocalClient {
    private final URL endpoint;
    private final String model;
    private volatile HttpURLConnection connection;
    private volatile boolean cancelled;
    LocalClient(int port, String model) throws IOException {
        if (port &lt; 1 || port &gt; 65535 || model.trim().isEmpty()) throw new IOException("Port oder Modell ungültig.");
 endpoint = new URL("http://127.0.0.1:" + port + "/v1/chat/completions");
        this.model = model.trim();
    }
    void cancel() {
 cancelled = true;
        HttpURLConnection c = connection;
        if (c != null) c.disconnect();
    }
    String reply(List&lt;Dialogue.Message&gt; messages) throws Exception {
        if (cancelled) throw new IOException("Abgebrochen.");
        JSONArray array = new JSONArray();
 array.put(new JSONObject().put("role", "system").put("content", "Du bist JARVIS, ein hilfreicher deutscher Sprachassistent. Antworte natürlich, kurz und ehrlich. Erfinde keine Bildschirmdaten, Live-Daten oder ausgeführten Aktionen."));
        for (Dialogue.Message m : messages) array.put(new JSONObject().put("role", m.role).put("content", m.content));
        byte[] body = new JSONObject().put("model", model).put("messages", array).put("stream", false).put("max_tokens", 180).toString().getBytes(StandardCharsets.UTF_8);
        HttpURLConnection c = (HttpURLConnection) endpoint.openConnection(Proxy.NO_PROXY);
        connection = c;
        try {
            if (cancelled) throw new IOException("Abgebrochen.");
 c.setInstanceFollowRedirects(false);
 c.setConnectTimeout(2500);
 c.setReadTimeout(45000);
 c.setRequestMethod("POST");
 c.setDoOutput(true);
 c.setRequestProperty("Content-Type", "application/json; charset=utf-8");
 c.setFixedLengthStreamingMode(body.length);
            try (OutputStream out = c.getOutputStream()) { out.write(body); }
            int status = c.getResponseCode();
            if (status != 200) throw new IOException("Lokale KI: HTTP " + status);
            try (InputStream in = c.getInputStream(); ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[4096]; int n;
                while (( = in.read(buffer)) != -1) {
                    if (cancelled || bytes.size() + n &gt; 262144) throw new IOException("Antwort abgebrochen oder zu groß.");
 bytes.write(buffer, 0, n);
                }
                String answer = new JSONObject(new String(bytes.toByteArray(), StandardCharsets.UTF_8))
 .getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content").trim();
                if (answer.isEmpty() || answer.equals("null")) throw new IOException("Leere KI-Antwort.");
                return answer;
            }
        } finally { connection = null; c.disconnect(); }
    }
}

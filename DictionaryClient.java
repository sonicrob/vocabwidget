package com.example.vocabdaily;

import android.net.Uri;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public final class DictionaryClient {
    private DictionaryClient() {}

    public static DictionaryEntry fetch(String word) {
        HttpURLConnection connection = null;
        try {
            String encoded = Uri.encode(word);
            URL url = new URL("https://api.dictionaryapi.dev/api/v2/entries/en/" + encoded);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(6000);
            connection.setReadTimeout(6000);
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "VocabDaily/1.0 Android");

            if (connection.getResponseCode() != 200) {
                return fallback(word);
            }

            StringBuilder body = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) body.append(line);
            }

            JSONArray entries = new JSONArray(body.toString());
            if (entries.length() == 0) return fallback(word);
            JSONObject entry = entries.getJSONObject(0);
            JSONArray meanings = entry.optJSONArray("meanings");
            if (meanings == null || meanings.length() == 0) return fallback(word);

            String pos = "word";
            String definition = "Definition unavailable.";
            String example = "Tap ↻ for another word if this one is already familiar.";

            outer:
            for (int i = 0; i < meanings.length(); i++) {
                JSONObject meaning = meanings.getJSONObject(i);
                String candidatePos = meaning.optString("partOfSpeech", "word");
                JSONArray defs = meaning.optJSONArray("definitions");
                if (defs == null) continue;
                for (int j = 0; j < defs.length(); j++) {
                    JSONObject d = defs.getJSONObject(j);
                    String candidateDef = d.optString("definition", "").trim();
                    if (!candidateDef.isEmpty()) {
                        pos = candidatePos;
                        definition = candidateDef;
                        String candidateExample = d.optString("example", "").trim();
                        if (!candidateExample.isEmpty()) example = candidateExample;
                        break outer;
                    }
                }
            }

            if (example.startsWith("Tap ↻")) {
                example = "Try using “" + word + "” in a sentence of your own today.";
            }
            return new DictionaryEntry(word, pos, definition, example);
        } catch (Exception ignored) {
            return fallback(word);
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private static DictionaryEntry fallback(String word) {
        return new DictionaryEntry(
                word,
                "word",
                "Connect to the internet to load this word’s dictionary definition.",
                "Try using “" + word + "” in a sentence of your own today."
        );
    }
}

package com.example.catatanmeeting;

import com.google.gson.*;
import org.junit.Test;
import java.io.*;
import static org.junit.Assert.*;

public class OpenRouterClientTest {
    @Test public void sendsDiscussionToFreeRouter() {
        String text = "Rapat \"Tim\"\nBudi membuat desain.";
        JsonObject body = JsonParser.parseString(OpenRouterClient.requestBody(text)).getAsJsonObject();
        assertEquals("openrouter/free", body.get("model").getAsString());
        JsonArray messages = body.getAsJsonArray("messages");
        assertEquals(2, messages.size());
        assertEquals(text, messages.get(1).getAsJsonObject().get("content").getAsString());
    }

    @Test public void readsText() throws IOException {
        assertEquals("Hasil", OpenRouterClient.readSummary(new StringReader(
                "{choices:[{message:{content:' Hasil '}}]}")));
    }

    @Test public void rejectsInvalidResponses() {
        for (String raw : new String[]{"{}", "{choices:[]}", "{choices:[{message:{content:null}}]}",
                "{choices:[{message:{content:' '}}]}", "{choices:[{finish_reason:'length',message:{content:'x'}}]}"}) {
            assertThrows(IOException.class, () -> OpenRouterClient.readSummary(new StringReader(raw)));
        }
    }

    @Test public void explainsCommonFailures() {
        assertTrue(OpenRouterClient.error(401).contains("API key"));
        assertTrue(OpenRouterClient.error(429).contains("Batas"));
        assertTrue(OpenRouterClient.error(503).contains("503"));
    }
}

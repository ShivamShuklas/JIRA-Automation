package com.hexaware;

import okhttp3.*;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Base64;

public class JiraDescriptionFetcher {
    private static final String EMAIL = "JIRA_EMAIL";
    private static final String API_TOKEN = "JIRA_API_TOKEN";
    private static final String DOMAIN = "JIRA_DOMAIN";


    public static String fetchIssueDescription(String issueKey) throws IOException {
        OkHttpClient client = new OkHttpClient();
        String credentials = EMAIL + ":" + API_TOKEN;
        String encoded = Base64.getEncoder().encodeToString(credentials.getBytes());

        String url = "https://" + DOMAIN + "/rest/api/3/issue/" + issueKey;

        Request request = new Request.Builder()
                .url(url)
                .get()
                .addHeader("Authorization", "Basic " + encoded)
                .addHeader("Accept", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) throw new IOException("Unexpected code " + response.code());
            assert response.body() != null;
            String responseBody = response.body().string();
            JSONObject json = new JSONObject(responseBody);
            JSONObject fields = json.getJSONObject("fields");
            JSONObject descJson = fields.optJSONObject("description");
            if (descJson == null) return "No description found";

            StringBuilder description = new StringBuilder();
            JSONArray content = descJson.optJSONArray("content");
            if (content != null) {
                for (int i = 0; i < content.length(); i++) {
                    JSONObject block = content.getJSONObject(i);
                    JSONArray innerContent = block.optJSONArray("content");
                    if (innerContent != null) {
                        for (int j = 0; j < innerContent.length(); j++) {
                            JSONObject textObj = innerContent.getJSONObject(j);
                            String text = textObj.optString("text");
                            description.append(text).append("\n");
                        }
                    }
                }
            }
            return description.toString().trim();
        }
    }

    public static void addCommentToIssue(String issueKey, String comment) throws IOException {
        OkHttpClient client = new OkHttpClient();
        String credentials = EMAIL + ":" + API_TOKEN;
        String encoded = Base64.getEncoder().encodeToString(credentials.getBytes());
        String url = "https://" + DOMAIN + "/rest/api/3/issue/" + issueKey + "/comment";

        // Build the correct Jira Cloud comment body
        JSONObject textContent = new JSONObject();
        textContent.put("type", "text");
        textContent.put("text", comment);

        JSONObject paragraph = new JSONObject();
        paragraph.put("type", "paragraph");
        paragraph.put("content", new JSONArray().put(textContent));

        JSONObject bodyContent = new JSONObject();
        bodyContent.put("type", "doc");
        bodyContent.put("version", 1);
        bodyContent.put("content", new JSONArray().put(paragraph));

        JSONObject body = new JSONObject();
        body.put("body", bodyContent);

        Request request = new Request.Builder()
                .url(url)
                .post(RequestBody.create(body.toString(), MediaType.parse("application/json")))
                .addHeader("Authorization", "Basic " + encoded)
                .addHeader("Accept", "application/json")
                .addHeader("Content-Type", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Failed to add comment: " + response.code() + " " + response.message());
            }
        }
    }
}

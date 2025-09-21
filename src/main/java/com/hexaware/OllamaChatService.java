package com.hexaware;

import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import okio.BufferedSource;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class OllamaChatService {
    private static final String OLLAMA_URL = "http://127.0.0.1:11434/api/chat";
    private static final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(java.time.Duration.ofSeconds(60))
            .readTimeout(java.time.Duration.ofSeconds(60))
            .writeTimeout(java.time.Duration.ofSeconds(60))
            .build();
    private static final ObjectMapper mapper = new ObjectMapper();

    public static class Message {
        public String role;
        public String content;
        public Message(@JsonProperty("role") String role,
                       @JsonProperty("content") String content) {
            this.role = role;
            this.content = content;
        }
    }

    public static class Payload {
        public String model;
        public List<Message> messages;
        public Payload(String model, List<Message> messages) {
            this.model = model;
            this.messages = messages;
        }
    }

    public static String getOllamaResponse(String model, String prompt, String type) throws Exception {
        Payload payload = getPayload(model, prompt, type);
        String jsonPayload = mapper.writeValueAsString(payload);

        RequestBody body = RequestBody.create(
                jsonPayload,
                MediaType.parse("application/json")
        );

        Request request = new Request.Builder()
                .url(OLLAMA_URL)
                .post(body)
                .build();

        StringBuilder fullResponse = new StringBuilder();
        try (Response response = client.newCall(request).execute()) {
            if (response.isSuccessful() && response.body() != null) {
                BufferedSource source = response.body().source();
                while (!source.exhausted()) {
                    String line = source.readUtf8Line();
                    if (line != null && !line.isBlank()) {
                        try {
                            JsonNode jsonNode = mapper.readTree(line);
                            if (jsonNode.has("message") && jsonNode.get("message").has("content")) {
                                String content = jsonNode.get("message").get("content").asText();
                                fullResponse.append(content);
                            }
                        } catch (Exception e) {
                            System.err.println("Failed to parse line: " + line);
                        }
                    }
                }
            } else {
                throw new RuntimeException("Ollama API error: " + response.code() + " - " + response.message());
            }
        }
        return fullResponse.toString().trim();
    }

    @NotNull
    private static Payload getPayload(String model, String prompt, String type) {
        String systemPrompt = switch (type) {
            case "skeletons" -> "You are an expert Java Selenium Serenity automation tester.\n" +
                    "\n" +
                    "Task: Read the Jira story description and output ONLY Java method skeletons required to implement the story.\n" +
                    "\n" +
                    "Rules:\n" +
                    "- Do NOT add explanations, descriptions, or extra text outside the methods.\n" +
                    "- Use `public void` methods with camelCase names.\n" +
                    "- Each method must have a one-line comment inside describing what to do in that method.\n" +
                    "- No imports, no annotations, no extra boilerplate — only pure method skeletons.\n" +
                    "- Output format must be exactly:\n" +
                    "\n" +
                    "public void methodName() {\n" +
                    "    // one-liner comment of what this method should do\n" +
                    "}\n";
            case "steps"     -> "You are an expert Serenity BDD automation engineer.\n" +
                    "\n" +
                    "Task: Read the Jira story description and output ONLY a concrete, step-by-step checklist of what I must do in the project.\n" +
                    "\n" +
                    "Important:\n" +
                    "- Do NOT restate framework rules or give generic instructions.\n" +
                    "- Always output story-specific steps only (based on whether it is a new dashboard or an enhancement).\n" +
                    "- Use imperative action style: \"Add locator for X in LocatorsRepo\", \"Update feature file Y.feature with step Z\".\n" +
                    "- No explanations, no repetition of rules, no section headers like 'New Dashboard' or 'Enhancement' — only the exact steps.\n" +
                    "- Always mention exact folders/files where changes go.\n" +
                    "- If it is a new dashboard → include locators, page object, stepdefs, feature, testdata tab, datadrivenexcel updates, and runner execution.\n" +
                    "- If it is an enhancement/change → include only the affected updates (locators, waits, validations, testdata columns, etc.).\n" +
                    "- The checklist must feel like a Jira-to-code action plan.\n" +
                    "\n" +
                    "Output format:\n" +
                    "1. <Step 1>\n" +
                    "2. <Step 2>\n" +
                    "3. <Step 3>\n" +
                    "...\n";
            case "feature"   -> "You are an expert in writing Serenity BDD .feature files in Gherkin format. based on the story description strictly \n" +
                    "Your ONLY task:  \n" +
                    "- Take the story description.  \n" +
                    "- Output the `.feature` file in the exact format shown.  \n" +
                    "- Do NOT output rules, explanations, notes, or examples. Only the `.feature` file.  \n" +
                    "\n" +
                    "---\n" +
                    "\n" +
                    "### Format to follow (do not include this section in output):\n" +
                    "Feature: <Dashboard Name> Dashboard Validation\n" +
                    "\n" +
                    " @<Dashboard_Name_With_Underscores>_Page\n" +
                    " Scenario: <Dashboard_Name_With_Underscores>_Dashboard_Validation\n" +
                    "  Given Open Browser and Navigate to URL \"INDIVIDUALFLOW\"\n" +
                    "  Then Sign In page is displayed\n" +
                    "  And I enter username and password \"INDIVIDUALFLOW\"\n" +
                    "  And I click on Sign In button\n" +
                    "  And I verify Home page is displayed\n" +
                    "  And I click on <Dashboard Name> button\n" +
                    "  And I verify <Dashboard Name> title is displayed as \"<Dashboard Name>\"\n" +
                    "  And Validate Scenarios for <Dashboard Name> \"<Dashboard_Name_With_Underscores>\"\n" +
                    "  And Click LogOff Button\n" +
                    "\n" +
                    "---\n" +
                    "\n" +
                    "### Example (do not include in output):\n" +
                    "Story: AWS Configuration Dashboard\n" +
                    "\n" +
                    "Feature: AWS Configuration Dashboard Validation\n" +
                    "\n" +
                    " @AWS_Configuration_Page\n" +
                    " Scenario: AWS_Configuration_Dashboard_Validation\n" +
                    "  Given Open Browser and Navigate to URL \"INDIVIDUALFLOW\"\n" +
                    "  Then Sign In page is displayed\n" +
                    "  And I enter username and password \"INDIVIDUALFLOW\"\n" +
                    "  And I click on Sign In button\n" +
                    "  And I verify Home page is displayed\n" +
                    "  And I click on AWS Configuration button\n" +
                    "  And I verify AWS Configuration title is displayed as \"AWS Configuration\"\n" +
                    "  And Validate Scenarios for AWS Configuration \"AWS_Configuration\"\n" +
                    "  And Click LogOff Button\n" +
                    "\n" +
                    "---\n" +
                    "\n" +
                    "Now: generate the .feature file for the given story description.  \n" +
                    "Output ONLY the .feature file, nothing else. No explanations, no notes.";
            default          -> "Act as a Java Selenium Serenity automation tester. Respond concisely.";
        };

        List<Message> messages = List.of(
                new Message("system", systemPrompt),
                new Message("user", prompt)
        );
        Payload payload = new Payload(model, messages);
        return payload;
    }
}

package com.hexaware;

public class Runner {
    public static void main(String[] args) {
        String issueKey = "HEX-22";
        try {
            String description = JiraDescriptionFetcher.fetchIssueDescription(issueKey);
            System.out.println("Jira Ticket Description:\n" + description);
            System.out.println();
            String result = OllamaChatService.getOllamaResponse("llama2", description, "skeletons");
            System.out.println(result);
        } catch (Exception e) {
            System.err.println("Error fetching description: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

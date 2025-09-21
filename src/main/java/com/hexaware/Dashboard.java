package com.hexaware;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Dashboard extends JFrame {
    private JTextField issueKeyField;
    private JTextArea descriptionArea;
    private JTextArea resultArea;
    private JLabel errorLabel;
    private JButton fetchButton;
    private JButton skeletonsButton;
    private JButton stepsButton;
    private JButton featureButton;

    public Dashboard() {
        setTitle("Jira & Ollama Dashboard");
        setSize(700, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));

        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        inputPanel.add(new JLabel("Jira Issue Key:"));
        issueKeyField = new JTextField(15);
        inputPanel.add(issueKeyField);
        fetchButton = new JButton("Fetch Description");
        inputPanel.add(fetchButton);
        topPanel.add(inputPanel);

        JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        typePanel.add(new JLabel("Output Type:"));
        skeletonsButton = new JButton("Get Skeletons");
        stepsButton = new JButton("Get Steps");
        featureButton = new JButton("Get Feature");
        typePanel.add(skeletonsButton);
        typePanel.add(stepsButton);
        typePanel.add(featureButton);
        topPanel.add(typePanel);

        add(topPanel, BorderLayout.NORTH);

        descriptionArea = new JTextArea(10, 50);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setEditable(false);
        JScrollPane descScroll = new JScrollPane(descriptionArea);
        descScroll.setBorder(BorderFactory.createTitledBorder("Jira Description"));
        add(descScroll, BorderLayout.CENTER);

        resultArea = new JTextArea(8, 50);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setEditable(false);
        JScrollPane resultScroll = new JScrollPane(resultArea);
        resultScroll.setBorder(BorderFactory.createTitledBorder("Ollama Result"));
        add(resultScroll, BorderLayout.SOUTH);

        errorLabel = new JLabel("");
        errorLabel.setForeground(Color.RED);
        add(errorLabel, BorderLayout.WEST);

        fetchButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String issueKey = issueKeyField.getText().trim();
                if (issueKey.isEmpty()) {
                    errorLabel.setText("Please enter a Jira issue key.");
                    return;
                }
                try {
                    String description = JiraDescriptionFetcher.fetchIssueDescription(issueKey);
                    descriptionArea.setText(description);
                    errorLabel.setText("");
                } catch (Exception ex) {
                    errorLabel.setText("Error: " + ex.getMessage());
                    descriptionArea.setText("");
                }
            }
        });

        skeletonsButton.addActionListener(e -> {
            String description = descriptionArea.getText();
            String issueKey = issueKeyField.getText().trim();
            if (description.isEmpty()) {
                errorLabel.setText("No description to send.");
                return;
            }
            if (issueKey.isEmpty()) {
                errorLabel.setText("Please enter a Jira issue key.");
                return;
            }
            try {
                String result = OllamaChatService.getOllamaResponse("llama2", description, "skeletons");
                resultArea.setText(result);
                errorLabel.setText("");
                // Add AI response as comment to Jira
                JiraDescriptionFetcher.addCommentToIssue(issueKey, result);
            } catch (Exception ex) {
                errorLabel.setText("Error: " + ex.getMessage());
                resultArea.setText("");
            }
        });
        stepsButton.addActionListener(e -> {
            String description = descriptionArea.getText();
            String issueKey = issueKeyField.getText().trim();
            if (description.isEmpty()) {
                errorLabel.setText("No description to send.");
                return;
            }
            if (issueKey.isEmpty()) {
                errorLabel.setText("Please enter a Jira issue key.");
                return;
            }
            try {
                String result = OllamaChatService.getOllamaResponse("llama2", description, "steps");
                resultArea.setText(result);
                errorLabel.setText("");
                // Add AI response as comment to Jira
                JiraDescriptionFetcher.addCommentToIssue(issueKey, result);
            } catch (Exception ex) {
                errorLabel.setText("Error: " + ex.getMessage());
                resultArea.setText("");
            }
        });
        featureButton.addActionListener(e -> {
            String description = descriptionArea.getText();
            String issueKey = issueKeyField.getText().trim();
            if (description.isEmpty()) {
                errorLabel.setText("No description to send.");
                return;
            }
            if (issueKey.isEmpty()) {
                errorLabel.setText("Please enter a Jira issue key.");
                return;
            }
            try {
                String result = OllamaChatService.getOllamaResponse("llama3.1", description, "feature");
                resultArea.setText(result);
                errorLabel.setText("");
                // Create .feature file with AI response in src/test/resources/features
                java.nio.file.Path dirPath = java.nio.file.Paths.get("src/test/resources/features");
                java.nio.file.Files.createDirectories(dirPath);
                String fileName = issueKey + ".feature";
                java.nio.file.Path filePath = dirPath.resolve(fileName);
                java.nio.file.Files.write(filePath, result.getBytes());
            } catch (Exception ex) {
                errorLabel.setText("Error: " + ex.getMessage());
                resultArea.setText("");
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new Dashboard().setVisible(true);
        });
    }
}

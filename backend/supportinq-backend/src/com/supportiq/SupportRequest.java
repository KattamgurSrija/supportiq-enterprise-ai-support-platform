package com.supportiq;

public abstract class SupportRequest {

    private String issueDescription;

    public SupportRequest(String issueDescription) {
        this.issueDescription = issueDescription;
    }

    public String getIssueDescription() {
        return issueDescription;
    }

    // Abstract method
    public abstract void resolveIssue();

    // Regular method
    public void displayIssue() {
        System.out.println("Issue: " + issueDescription);
    }
}
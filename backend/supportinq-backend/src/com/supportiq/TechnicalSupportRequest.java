package com.supportiq;

public class TechnicalSupportRequest extends SupportRequest {

    public TechnicalSupportRequest(String issueDescription) {
        super(issueDescription);
    }

    @Override
    public void resolveIssue() {
        System.out.println("Technical team is resolving the issue.");
    }
}
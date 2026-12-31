package com.supportiq;

public class VIPCustomer extends Customer {

    private String membershipLevel;

    public VIPCustomer(int customerId, String customerName, String email, String membershipLevel) {
        super(customerId, customerName, email);
        this.membershipLevel = membershipLevel;
    }

    public String getMembershipLevel() {
        return membershipLevel;
    }

    public void displayCustomer() {
        super.displayCustomer();
        System.out.println("Membership Level: " + membershipLevel);
    }
}
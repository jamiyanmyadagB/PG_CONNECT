package com.pgconnect.api.caretaker.model;

/** One item in the today's priority list */
public class PriorityItem {

    public String id; // complaint/payment/task id
    public String type; // "complaint" | "payment" | "task"
    public String title;
    public String reason;
    public String urgency; // "low" | "medium" | "high"
    public String createdAt;

    public PriorityItem() {}
}
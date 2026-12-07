package com.pgconnect.api.caretaker.model;

import java.util.List;

/** Metrics returned by GET /dashboard/caretaker */
public class CaretakerDashboardMetrics {

    public int residentsCount;
    public int occupiedRooms;
    public int vacantBeds;
    public int pendingComplaints;
    public int overduePayments;
    public int cleaningTasks;
    public List<PriorityItem> todayPriority;

    public CaretakerDashboardMetrics() {}
}
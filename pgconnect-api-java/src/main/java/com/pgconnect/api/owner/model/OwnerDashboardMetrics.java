package com.pgconnect.api.owner.model;

import java.util.List;

/** Metrics returned by GET /dashboard/owner */
public class OwnerDashboardMetrics {

    public double occupancyPct; // round to 1 dp
    public long monthlyRevenuePaise; // exact integer paise
    public double monthlyRevenuePctChange; // round to 1 dp, 0 if no prior month
    public long pendingRentCount;
    public long openComplaints;
    public long caretakerActivityScore; // 0-100, round to 0 dp
    public long avgResponseTimeHours; // rounded
    public List<RevenueSeriesEntry> revenueSeries; // 12 months

    public OwnerDashboardMetrics() {}
}
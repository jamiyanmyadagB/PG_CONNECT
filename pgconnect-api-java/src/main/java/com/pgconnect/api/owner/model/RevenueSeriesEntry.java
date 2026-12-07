package com.pgconnect.api.owner.model;

/** One entry in the 12-month revenue series */
public class RevenueSeriesEntry {

    public String monthLabel; // e.g. "Jan 2026"
    public long revenuePaise;
    public double pctChange; // round to 1 dp

    public RevenueSeriesEntry() {}
}
package com.pgconnect.api.common;

/**
 * SLA configuration per PG.
 * Defaults: critical 1 hour, high 4 hours, medium 24 hours, low 72 hours.
 * Editable by owner. Warning at 75% of SLA. Escalation on breach.
 */
public class SlaConfig {

    public enum Urgency { LOW, MEDIUM, HIGH, CRITICAL }

    private String pgId;
    private Urgency urgency;
    private int slaHours; // SLA in hours for this urgency level
    private int warningPercent = 75; // percentage of SLA to trigger warning
    private boolean active = true;

    public SlaConfig() {}

    public SlaConfig(String pgId, Urgency urgency, int slaHours) {
        this.pgId = pgId;
        this.urgency = urgency;
        this.slaHours = slaHours;
    }

    public String getPgId() { return pgId; }
    public void setPgId(String pgId) { this.pgId = pgId; }
    public Urgency getUrgency() { return urgency; }
    public void setUrgency(Urgency urgency) { this.urgency = urgency; }
    public int getSlaHours() { return slaHours; }
    public void setSlaHours(int slaHours) { this.slaHours = slaHours; }
    public int getWarningPercent() { return warningPercent; }
    public void setWarningPercent(int warningPercent) { this.warningPercent = warningPercent; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
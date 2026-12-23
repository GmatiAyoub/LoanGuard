package isetkebili.soa.loan.model;

/** Résultat de l'évaluation des règles métier. */
public class LoanDecision {
    private final boolean accepted;
    private final String reason;
    private final double limit;

    public LoanDecision(boolean accepted, String reason, double limit) {
        this.accepted = accepted;
        this.reason = reason;
        this.limit = limit;
    }

    public boolean isAccepted() { return accepted; }
    public String getReason() { return reason; }
    public double getLimit() { return limit; }
}

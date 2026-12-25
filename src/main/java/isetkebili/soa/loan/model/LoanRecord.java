package isetkebili.soa.loan.model;

/** Une ligne de la table loan_requests, renvoyée en JSON. */
public class LoanRecord {
    public long id;
    public String nom;
    public String prenom;
    public String sexe;
    public int age;
    public double salaire;
    public double montant;
    public String typePret;
    public int dureeMois;
    public double mensualite;
    public String statut;
    public boolean accepted;
    public String reason;
    public double limit;
    public double exchangeRate;   // 1 DT = exchangeRate EUR
    public boolean rateFallback;  // true si l'API de change était indisponible
    public String createdAt;      // UTC, format ISO 8601
}

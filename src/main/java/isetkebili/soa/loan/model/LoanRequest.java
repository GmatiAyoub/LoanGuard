package isetkebili.soa.loan.model;

/** Données envoyées par le client. Les types objets permettent de détecter un champ absent. */
public class LoanRequest {
    private String nom;
    private String prenom;
    private String sexe;     // "M" ou "F"
    private Integer age;
    private Double salaire;  // salaire mensuel en DT
    private Double montant;  // montant demandé en DT
    private String typePret;
    private Integer dureeMois;

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getSexe() { return sexe; }
    public void setSexe(String sexe) { this.sexe = sexe; }
    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
    public Double getSalaire() { return salaire; }
    public void setSalaire(Double salaire) { this.salaire = salaire; }
    public Double getMontant() { return montant; }
    public void setMontant(Double montant) { this.montant = montant; }
    public String getTypePret() { return typePret; }
    public void setTypePret(String typePret) { this.typePret = typePret; }
    public Integer getDureeMois() { return dureeMois; }
    public void setDureeMois(Integer dureeMois) { this.dureeMois = dureeMois; }
}

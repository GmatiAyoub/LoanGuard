package isetkebili.soa.loan.service;

import isetkebili.soa.loan.model.LoanDecision;
import isetkebili.soa.loan.model.LoanRequest;

/** Règles d'éligibilité. Aucune dépendance HTTP ni base de données. */
public class LoanEvaluator {
    static final int AGE_MIN = 18;
    static final int AGE_MAX = 65;
    static final double SALAIRE_MIN = 600;

    public LoanDecision evaluate(LoanRequest r) {
        String refus = checkAge(r.getAge());
        if (refus == null) {
            refus = checkSalaire(r.getSalaire());
        }
        if (refus != null) {
            return new LoanDecision(false, refus, 0);
        }
        double limite = computeLimit(r.getSalaire(), r.getAge());
        if (r.getMontant() > limite) {
            return new LoanDecision(false, "Le montant demandé dépasse votre capacité de remboursement ("
                    + Math.round(limite) + " DT maximum).", limite);
        }
        return new LoanDecision(true, "Toutes les conditions d'éligibilité sont remplies.", limite);
    }

    private String checkAge(int age) {
        if (age < AGE_MIN) return "Vous n'avez pas l'âge minimal requis (18 ans).";
        if (age > AGE_MAX) return "Vous avez dépassé la limite d'âge autorisée (65 ans).";
        return null;
    }

    private String checkSalaire(double salaire) {
        return salaire > SALAIRE_MIN ? null : "Votre salaire doit être supérieur à 600 DT.";
    }

    /** limite = salaire annuel x (70 - âge) x 0,5 */
    double computeLimit(double salaireMensuel, int age) {
        return salaireMensuel * 12 * (70 - age) * 0.5;
    }
}

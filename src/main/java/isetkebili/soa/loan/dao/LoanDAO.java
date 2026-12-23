package isetkebili.soa.loan.dao;

import isetkebili.soa.loan.model.LoanRecord;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Accès JDBC à SQLite. Toutes les ressources sont fermées par try-with-resources. */
public class LoanDAO {
    // Par défaut : <dossier utilisateur>/loanguard/loan.db (modifiable avec -Dloanguard.db=...)
    private static final String DB_FILE = System.getProperty("loanguard.db",
            System.getProperty("user.home") + File.separator + "loanguard" + File.separator + "loan.db");

    public static void init() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC"); // nécessaire sous Tomcat
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver SQLite introuvable", e);
        }
        File parent = new File(DB_FILE).getAbsoluteFile().getParentFile();
        parent.mkdirs();
        try (Connection c = connect(); Statement s = c.createStatement()) {
            s.execute("CREATE TABLE IF NOT EXISTS loan_requests ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "nom TEXT NOT NULL, prenom TEXT NOT NULL, sexe TEXT NOT NULL,"
                    + "age INTEGER NOT NULL, salaire REAL NOT NULL, montant REAL NOT NULL,"
                    + "accepted INTEGER NOT NULL, reason TEXT NOT NULL, loan_limit REAL NOT NULL,"
                    + "exchange_rate REAL NOT NULL, rate_fallback INTEGER NOT NULL,"
                    + "created_at TEXT NOT NULL DEFAULT (strftime('%Y-%m-%dT%H:%M:%SZ','now')))");
        }
    }

    private static Connection connect() throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite:" + DB_FILE);
    }

    /** Insère la demande et retourne la ligne enregistrée (avec id et date). */
    public LoanRecord save(LoanRecord r) throws SQLException {
        String sql = "INSERT INTO loan_requests (nom, prenom, sexe, age, salaire, montant, accepted,"
                + " reason, loan_limit, exchange_rate, rate_fallback) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection c = connect();
             PreparedStatement p = c.prepareStatement(sql)) { // requête préparée : pas d'injection SQL
            p.setString(1, r.nom);
            p.setString(2, r.prenom);
            p.setString(3, r.sexe);
            p.setInt(4, r.age);
            p.setDouble(5, r.salaire);
            p.setDouble(6, r.montant);
            p.setBoolean(7, r.accepted);
            p.setString(8, r.reason);
            p.setDouble(9, r.limit);
            p.setDouble(10, r.exchangeRate);
            p.setBoolean(11, r.rateFallback);
            p.executeUpdate();
            try (Statement s = c.createStatement();
                 ResultSet rs = s.executeQuery("SELECT * FROM loan_requests WHERE id = last_insert_rowid()")) {
                rs.next();
                return map(rs);
            }
        }
    }

    public List<LoanRecord> findAll() throws SQLException {
        try (Connection c = connect();
             PreparedStatement p = c.prepareStatement("SELECT * FROM loan_requests ORDER BY id DESC");
             ResultSet rs = p.executeQuery()) {
            List<LoanRecord> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;
        }
    }

    public LoanRecord findById(long id) throws SQLException {
        try (Connection c = connect();
             PreparedStatement p = c.prepareStatement("SELECT * FROM loan_requests WHERE id = ?")) {
            p.setLong(1, id);
            try (ResultSet rs = p.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public Map<String, Object> stats() throws SQLException {
        try (Connection c = connect();
             PreparedStatement p = c.prepareStatement(
                     "SELECT COUNT(*), COALESCE(SUM(accepted), 0) FROM loan_requests");
             ResultSet rs = p.executeQuery()) {
            rs.next();
            int total = rs.getInt(1);
            int accepted = rs.getInt(2);
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("total", total);
            m.put("accepted", accepted);
            m.put("rejected", total - accepted);
            m.put("acceptanceRate", total == 0 ? 0 : Math.round(1000.0 * accepted / total) / 10.0);
            return m;
        }
    }

    private LoanRecord map(ResultSet rs) throws SQLException {
        LoanRecord r = new LoanRecord();
        r.id = rs.getLong("id");
        r.nom = rs.getString("nom");
        r.prenom = rs.getString("prenom");
        r.sexe = rs.getString("sexe");
        r.age = rs.getInt("age");
        r.salaire = rs.getDouble("salaire");
        r.montant = rs.getDouble("montant");
        r.accepted = rs.getBoolean("accepted");
        r.reason = rs.getString("reason");
        r.limit = rs.getDouble("loan_limit");
        r.exchangeRate = rs.getDouble("exchange_rate");
        r.rateFallback = rs.getBoolean("rate_fallback");
        r.createdAt = rs.getString("created_at");
        return r;
    }
}

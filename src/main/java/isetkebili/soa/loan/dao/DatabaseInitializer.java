package isetkebili.soa.loan.dao;

import java.sql.SQLException;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

/** Crée la base au démarrage de Tomcat. */
@WebListener
public class DatabaseInitializer implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent event) {
        try {
            LoanDAO.init();
        } catch (SQLException e) {
            throw new IllegalStateException("Impossible d'initialiser la base", e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        // rien à libérer : chaque requête ferme sa connexion
    }
}

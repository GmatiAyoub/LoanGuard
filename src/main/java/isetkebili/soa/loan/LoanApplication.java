package isetkebili.soa.loan;

import javax.ws.rs.ApplicationPath;
import org.glassfish.jersey.server.ResourceConfig;

/** Configuration JAX-RS : toutes les URL de l'API commencent par /api. */
@ApplicationPath("/api")
public class LoanApplication extends ResourceConfig {
    public LoanApplication() {
        packages("isetkebili.soa.loan.resource",
                 "io.swagger.v3.jaxrs2.integration.resources"); // expose /api/openapi.json
    }
}

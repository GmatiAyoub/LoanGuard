package isetkebili.soa.loan.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** Invocation du service externe de taux de change (base TND). */
public class ExchangeRateService {
    private static final Logger LOG = Logger.getLogger(ExchangeRateService.class.getName());
    private static final String API_URL = "https://open.er-api.com/v6/latest/TND";
    private static final Pattern EUR = Pattern.compile("\"EUR\"\\s*:\\s*([0-9.]+)");
    private static final int TIMEOUT_MS = 3000;

    public static class Rate {
        public final double value;
        public final boolean fallback;
        Rate(double value, boolean fallback) {
            this.value = value;
            this.fallback = fallback;
        }
    }

    public Rate getRate() {
        HttpURLConnection con = null;
        try {
            con = (HttpURLConnection) new URL(API_URL).openConnection();
            con.setConnectTimeout(TIMEOUT_MS);
            con.setReadTimeout(TIMEOUT_MS);
            if (con.getResponseCode() != 200) {
                throw new IOException("HTTP " + con.getResponseCode());
            }
            try (BufferedReader in = new BufferedReader(
                    new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8))) {
                Matcher m = EUR.matcher(in.lines().collect(Collectors.joining()));
                if (!m.find()) {
                    throw new IOException("taux EUR absent de la réponse");
                }
                return new Rate(Double.parseDouble(m.group(1)), false);
            }
        } catch (IOException | NumberFormatException e) {
            // Le prêt reste évalué même si le service externe est en panne
            LOG.warning("API de change indisponible, taux par défaut 1.0 : " + e.getMessage());
            return new Rate(1.0, true);
        } finally {
            if (con != null) con.disconnect();
        }
    }
}

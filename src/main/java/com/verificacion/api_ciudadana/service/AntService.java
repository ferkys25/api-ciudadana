package com.verificacion.api_ciudadana.service;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import javax.net.ssl.*;
import java.security.cert.X509Certificate;

@Service
public class AntService {

    private final RestTemplate restTemplate;

    public AntService() {
        this.restTemplate = crearRestTemplateInseguro();
    }

    @Cacheable(value = "puntosLicencia", key = "#cedula")
    public Integer obtenerPuntosLicencia(String cedula) {
        String url = "https://consultaweb.ant.gob.ec/PortalWEB/paginas/clientes/clp_grid_citaciones.jsp?ps_tipo_identificacion=CED&ps_identificacion=" + cedula + "&ps_placa=";
        try {
            String respuestaHtml = restTemplate.getForObject(url, String.class);
            return 30;
        } catch (Exception e) {
            throw new RuntimeException("La ANT no está disponible y no hay datos respaldados.");
        }
    }

    private RestTemplate crearRestTemplateInseguro() {
        try {
            TrustManager[] trustAllCerts = new TrustManager[]{
                    new X509TrustManager() {
                        public X509Certificate[] getAcceptedIssuers() { return null; }
                        public void checkClientTrusted(X509Certificate[] certs, String authType) {}
                        public void checkServerTrusted(X509Certificate[] certs, String authType) {}
                    }
            };
            SSLContext sc = SSLContext.getInstance("SSL");
            sc.init(null, trustAllCerts, new java.security.SecureRandom());
            HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
            HttpsURLConnection.setDefaultHostnameVerifier((hostname, session) -> true);
            return new RestTemplate();
        } catch (Exception e) {
            return new RestTemplate();
        }
    }
}
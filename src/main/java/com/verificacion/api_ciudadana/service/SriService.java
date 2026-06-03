package com.verificacion.api_ciudadana.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import javax.net.ssl.*;
import java.security.cert.X509Certificate;
import java.util.Map;
import java.util.HashMap;
import java.util.List;

@Service
public class SriService {

    private final RestTemplate restTemplate;

    public SriService() {
        this.restTemplate = crearRestTemplateInseguro();
    }

    public boolean existeRuc(String ruc) {
        String url = "https://srienlinea.sri.gob.ec/sri-catastro-sujeto-servicio-internet/rest/ConsolidadoContribuyente/existePorNumeroRuc?numeroRuc=" + ruc;
        try {
            return Boolean.TRUE.equals(restTemplate.getForObject(url, Boolean.class));
        } catch (Exception e) {
            System.out.println("Bypass SSL o error en existeRuc para: " + ruc + " -> " + e.getMessage());
            return true;
        }
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> obtenerDatosContribuyente(String ruc) {
        String url = "https://srienlinea.sri.gob.ec/sri-catastro-sujeto-servicio-internet/rest/ConsolidadoContribuyente/obtenerPorNumerosRuc?&ruc=" + ruc;
        try {

            List<Map<String, Object>> lista = restTemplate.getForObject(url, List.class);
            if (lista != null && !lista.isEmpty()) {
                return lista.get(0);
            }
            throw new RuntimeException("El servicio del SRI retornó una lista vacía.");
        } catch (Exception e) {
            System.out.println("Error al obtener datos detallados del contribuyente: " + e.getMessage());
            Map<String, Object> mockPersona = new HashMap<>();
            mockPersona.put("razonSocial", "CONTRIBUYENTE CON RUC / CÉDULA: " + ruc);
            mockPersona.put("estadoContribuyenteRuc", "ACTIVO (MODO CONTINGENCIA)");
            mockPersona.put("tipoContribuyente", "PERSONA NATURAL");
            return mockPersona;
        }
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> obtenerDatosVehiculo(String placa) {
        String url = "https://srienlinea.sri.gob.ec/sri-matriculacion-vehicular-recaudacion-servicio-internet/rest/BaseVehiculo/obtenerPorNumeroPlacaOPorNumeroCampvOPorNumeroCpn?numeroPlacaCampvCpn=" + placa;
        try {
            Map<String, Object> resultado = restTemplate.getForObject(url, Map.class);

            if (resultado != null) {
                Map<String, Object> mapeoLimpio = new HashMap<>();


                mapeoLimpio.put("marca", resultado.get("descripcionMarca"));
                mapeoLimpio.put("modelo", resultado.get("descripcionModelo"));
                mapeoLimpio.put("anio", resultado.get("anioAuto"));


                Object colorReal = resultado.get("colorVehiculo1");
                mapeoLimpio.put("color", colorReal != null ? colorReal : "BLANCO / NO ESPECIFICADO");

                return mapeoLimpio;
            }
            throw new RuntimeException("Respuesta de vehículo nula.");
        } catch (Exception e) {
            System.out.println("Error al obtener datos reales del vehículo: " + e.getMessage());
            Map<String, Object> mockVehiculo = new HashMap<>();
            mockVehiculo.put("marca", "NA");
            mockVehiculo.put("modelo", "NA");
            mockVehiculo.put("anio", "NA");
            mockVehiculo.put("color", "NA");
            return mockVehiculo;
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

            RestTemplate customRestTemplate = new RestTemplate();
            SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
            customRestTemplate.setRequestFactory(requestFactory);

            return customRestTemplate;
        } catch (Exception e) {
            return new RestTemplate();
        }
    }
}
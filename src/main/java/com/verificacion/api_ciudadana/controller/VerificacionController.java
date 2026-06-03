package com.verificacion.api_ciudadana.controller;

import com.verificacion.api_ciudadana.service.SriService;
import com.verificacion.api_ciudadana.service.AntService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/verificacion")
@CrossOrigin(origins = "*") // Permite que tu aplicación de React se conecte desde cualquier puerto sin errores de CORS
public class VerificacionController {

    @Autowired
    private SriService sriService;

    @Autowired
    private AntService antService;

    @GetMapping("/consultar")
    public Map<String, Object> consultarSistema(
            @RequestParam String correo,
            @RequestParam String ruc,
            @RequestParam String placa) {

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("correo", correo);

        // 1. Normalización de Identificación (Cédula o RUC)
        String rucFinal = ruc;
        String cedulaFinal = ruc;

        if (ruc.length() == 10) {
            // Si el usuario ingresa una cédula, le concatenamos "001" para validar en el SRI como persona natural
            rucFinal = ruc + "001";
            cedulaFinal = ruc;
        } else if (ruc.length() == 13) {
            // Si ingresa el RUC completo, extraemos los primeros 10 dígitos para la consulta de la ANT
            rucFinal = ruc;
            cedulaFinal = ruc.substring(0, 10);
        } else {
            respuesta.put("error", "La identificación ingresada no es válida. Debe tener 10 dígitos (cédula) o 13 dígitos (RUC).");
            return respuesta;
        }

        // 2. Invocar microservicio/servicio para verificar si existe en el catastro del SRI
        boolean existeContribuyente = sriService.existeRuc(rucFinal);
        if (!existeContribuyente) {
            respuesta.put("error", "La identificación proporcionada no corresponde a un contribuyente activo en el SRI.");
            return respuesta;
        }

        // 3. Obtener y mostrar la información detallada de la persona natural desde el SRI
        Map<String, Object> datosPersona = sriService.obtenerDatosContribuyente(rucFinal);
        respuesta.put("contribuyente", datosPersona);

        // 4. Obtener la información del vehículo mediante la placa
        Map<String, Object> datosVehiculo = sriService.obtenerDatosVehiculo(placa);
        respuesta.put("vehiculo", datosVehiculo);

        // 5. Verificar los puntos de la licencia a partir de la cédula (Utiliza el Patrón Cache-Aside implementado en el servicio)
        try {
            Integer puntosLicencia = antService.obtenerPuntosLicencia(cedulaFinal);
            respuesta.put("puntosLicencia", puntosLicencia);
        } catch (Exception e) {
            // Si la ANT falla y no hay un respaldo previo en la caché, se captura el error de forma controlada
            respuesta.put("puntosLicencia", "No disponible");
            respuesta.put("antWarning", "La plataforma de la ANT presenta baja disponibilidad. No se encontraron datos en la caché de respaldo.");
        }

        return respuesta;
    }
}
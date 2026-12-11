package org.example.service;

import org.example.models.Cita;
import org.example.models.Cliente;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FicheroService {

    private static final String RESOURCE_CLIENTES = "/clientes.json";

    /**
     * H1. Carga clientes.json en memoria y devuelve la lista de Cliente.
     */
    public List<Cliente> leerClientes() {
        String contenido = leerContenidoClientesJson();
        List<Cliente> clientes = new ArrayList<>();

        // Separa cada objeto {...} dentro del array JSON
        Matcher objetoMatcher = Pattern.compile("\\{[^{}]*\\}").matcher(contenido);
        while (objetoMatcher.find()) {
            String bloque = objetoMatcher.group();
            Cliente cliente = new Cliente();

            String idStr = extraerValor(bloque, "id");
            if (idStr != null && !idStr.isBlank() && !"null".equalsIgnoreCase(idStr)) {
                cliente.setId(Integer.parseInt(idStr.trim()));
            }

            cliente.setNombre(extraerTexto(bloque, "nombre"));
            cliente.setTipo(extraerTexto(bloque, "tipo"));

            String fechaAltaStr = extraerTexto(bloque, "fecha_alta");
            if (fechaAltaStr != null && !fechaAltaStr.isBlank()) {
                cliente.setFechaAlta(LocalDate.parse(fechaAltaStr));
            }

            cliente.setPersonaContacto(extraerTexto(bloque, "persona_contacto"));
            cliente.setTelefonoContacto(extraerTexto(bloque, "telefono_contacto"));

            String ultimaCitaStr = extraerTexto(bloque, "ultima_cita");
            if (ultimaCitaStr != null && !ultimaCitaStr.isBlank()) {
                cliente.setUltimaCita(LocalDate.parse(ultimaCitaStr));
            }

            clientes.add(cliente);
        }

        return clientes;
    }



    private String leerContenidoClientesJson() {
        try (InputStream is = FicheroService.class.getResourceAsStream(RESOURCE_CLIENTES)) {
            if (is != null) {
                return new String(is.readAllBytes(), StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            throw new RuntimeException("Error al leer " + RESOURCE_CLIENTES + " desde resources", e);
        }

        Path rutaLocal = Path.of("src/main/resources/clientes.json");
        if (Files.exists(rutaLocal)) {
            try {
                return Files.readString(rutaLocal, StandardCharsets.UTF_8);
            } catch (IOException e) {
                throw new RuntimeException("Error al leer " + rutaLocal, e);
            }
        }

        throw new RuntimeException("No se ha encontrado clientes.json en src/main/resources/");
    }

    private String extraerTexto(String bloque, String campo) {
        Matcher m = Pattern.compile("\"" + campo + "\"\\s*:\\s*(null|\"([^\"]*)\")").matcher(bloque);
        if (!m.find()) {
            return null;
        }
        if ("null".equalsIgnoreCase(m.group(1))) {
            return null;
        }
        return m.group(2);
    }

    private String extraerValor(String bloque, String campo) {
        Matcher m = Pattern.compile("\"" + campo + "\"\\s*:\\s*([^,\\s}]+)").matcher(bloque);
        if (!m.find()) {
            return null;
        }
        return m.group(1).replace("\"", "");
    }


}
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
        List<String> bloquesObjetos = extraerObjetosJson(contenido);
        List<Cliente> clientes = new ArrayList<>();

        for (String bloque : bloquesObjetos) {
            // Ignora bloques que no correspondan a un cliente (por ejemplo si el JSON tiene objetos anidados)
            String nombre = extraerTexto(bloque, "nombre");
            String personaContacto = extraerTexto(bloque, "persona_contacto");
            if (nombre == null && personaContacto == null && extraerTexto(bloque, "tipo") == null) {
                continue;
            }

            Cliente cliente = new Cliente();

            String idStr = extraerValor(bloque, "id");
            if (idStr != null && !idStr.isBlank() && !"null".equalsIgnoreCase(idStr)) {
                cliente.setId(Integer.parseInt(idStr.trim()));
            }

            cliente.setNombre(nombre);
            cliente.setTipo(extraerTexto(bloque, "tipo"));

            String fechaAltaStr = extraerTexto(bloque, "fecha_alta");
            if (fechaAltaStr != null && !fechaAltaStr.isBlank()) {
                cliente.setFechaAlta(LocalDate.parse(fechaAltaStr));
            }

            cliente.setPersonaContacto(personaContacto);
            cliente.setTelefonoContacto(extraerTexto(bloque, "telefono_contacto"));

            String ultimaCitaStr = extraerTexto(bloque, "ultima_cita");
            if (ultimaCitaStr != null && !ultimaCitaStr.isBlank()) {
                cliente.setUltimaCita(LocalDate.parse(ultimaCitaStr));
            }

            clientes.add(cliente);
        }

        return clientes;
    }

    /**
     * H2. Genera un fichero de texto con la agenda de la fecha indicada,
     * ordenada por nombre de cliente (nombre - motivo) y con el total de citas.
     */
    public void generarAgenda(LocalDate fecha, List<Cita> citas, Path rutaSalida) {
        List<Cita> citasDelDia = new ArrayList<>();

        if (citas != null) {
            for (Cita cita : citas) {
                if (cita != null && fecha.equals(cita.getFecha())) {
                    citasDelDia.add(cita);
                }
            }
        }

        citasDelDia.sort(Comparator.comparing(
                cita -> cita.getCliente() != null && cita.getCliente().getNombre() != null
                        ? cita.getCliente().getNombre()
                        : "",
                String.CASE_INSENSITIVE_ORDER
        ));

        Path parent = rutaSalida.getParent();
        try {
            if (parent != null) {
                Files.createDirectories(parent);
            }

            try (BufferedWriter writer = Files.newBufferedWriter(rutaSalida, StandardCharsets.UTF_8)) {
                writer.write("AGENDA DEL \"" + fecha + "\"");
                writer.newLine();
                writer.write("=".repeat(22));
                writer.newLine();

                if (citasDelDia.isEmpty()) {
                    writer.write("No hay citas para esta fecha.");
                    writer.newLine();
                } else {
                    for (Cita cita : citasDelDia) {
                        String nombreCliente = (cita.getCliente() != null && cita.getCliente().getNombre() != null)
                                ? cita.getCliente().getNombre()
                                : "Sin cliente";
                        String motivo = (cita.getMotivo() != null) ? cita.getMotivo() : "";
                        writer.write(nombreCliente + " - " + motivo);
                        writer.newLine();
                    }
                }

                writer.newLine();
                writer.write("Total de citas: " + citasDelDia.size());
                writer.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException("Error al generar el fichero de agenda en " + rutaSalida, e);
        }
    }

    private List<String> extraerObjetosJson(String texto) {
        List<String> objetos = new ArrayList<>();
        int profundidad = 0;
        int inicio = -1;
        boolean dentroComillas = false;
        boolean escape = false;

        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);

            if (escape) {
                escape = false;
                continue;
            }

            if (c == '\\' && dentroComillas) {
                escape = true;
                continue;
            }

            if (c == '"') {
                dentroComillas = !dentroComillas;
                continue;
            }

            if (dentroComillas) {
                continue;
            }

            if (c == '{') {
                if (profundidad == 0) {
                    inicio = i;
                }
                profundidad++;
            } else if (c == '}') {
                profundidad--;
                if (profundidad == 0 && inicio != -1) {
                    objetos.add(texto.substring(inicio, i + 1));
                    inicio = -1;
                }
            }
        }

        return objetos;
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
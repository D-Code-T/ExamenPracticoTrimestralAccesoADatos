package org.example.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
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

public class FicheroService {

    private static final String RESOURCE_CLIENTES = "/clientes.json";

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

    /**
     * H1. Carga clientes.json en memoria y devuelve la lista de Cliente.
     */
    public List<Cliente> leerClientes() {
        String contenido = leerContenidoClientesJson();

        try {
            List<Cliente> clientes = MAPPER.readValue(contenido, new TypeReference<List<Cliente>>() {});
            for (Cliente cliente : clientes) {
                for (Cita cita : cliente.getCitas()) {
                    cita.setCliente(cliente);
                }
            }
            return clientes;
        } catch (IOException e) {
            throw new RuntimeException("Error al parsear " + RESOURCE_CLIENTES + " con Jackson", e);
        }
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
}
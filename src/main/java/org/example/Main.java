package org.example;

import org.example.models.Cita;
import org.example.models.Cliente;
import org.example.service.FicheroService;
import org.example.service.HibernateService;
import org.example.service.JdbcService;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class Main {

    public static void main(String[] args) {
        FicheroService ficheroService = new FicheroService();
        JdbcService jdbcService = new JdbcService();
        HibernateService hibernateService = new HibernateService();

        System.out.println("-".repeat(80));
        System.out.println("H1 leerClientes");
        List<Cliente> clientesJson = ficheroService.leerClientes();
        System.out.println("Clientes leídos desde JSON: " + clientesJson.size());
        clientesJson.forEach(System.out::println);

        System.out.println("-".repeat(80));
        System.out.println("H3 importarClientes (primera y segunda ejecución)");
        int insertadosPrimera = jdbcService.importarClientes(clientesJson);
        int insertadosSegunda = jdbcService.importarClientes(clientesJson);
        System.out.println("Insertados 1ª vez: " + insertadosPrimera);
        System.out.println("Insertados 2ª vez: " + insertadosSegunda);

        System.out.println("-".repeat(80));
        System.out.println("H4 registrarCita");
        Integer idClienteExistente = (clientesJson.isEmpty() || clientesJson.get(0).getId() == null)
                ? 1
                : clientesJson.get(0).getId();

        Cita citaJdbc = new Cita();
        citaJdbc.setFecha(LocalDate.of(2025, 3, 5));
        citaJdbc.setMotivo("Cambio de aceite");
        citaJdbc.setImporte(new BigDecimal("85.50"));
        jdbcService.registrarCita(idClienteExistente, citaJdbc);
        System.out.println("Cita registrada por JDBC para cliente id=" + idClienteExistente);

        System.out.println("-".repeat(80));
        System.out.println("H5 facturacionPorCliente");
        Map<Integer, BigDecimal> facturacion = jdbcService.facturacionPorCliente();
        facturacion.forEach((idCli, total) ->
                System.out.println("Cliente id=" + idCli + " -> Total facturado: " + total)
        );

        System.out.println("-".repeat(80));
        System.out.println("H6 guardarClientesConCitas");
        Cliente nuevoCliente = new Cliente();
        nuevoCliente.setNombre("Transportes Lara");
        nuevoCliente.setTipo("Empresa");
        nuevoCliente.setFechaAlta(LocalDate.of(2025, 1, 15));
        nuevoCliente.setPersonaContacto("Carlos Lara");
        nuevoCliente.setTelefonoContacto("600999888");
        nuevoCliente.setUltimaCita(LocalDate.of(2025, 3, 5));

        Cita cita1 = new Cita();
        cita1.setFecha(LocalDate.of(2025, 3, 5));
        cita1.setMotivo("Revisión de frenos");
        cita1.setImporte(new BigDecimal("240.00"));
        nuevoCliente.addCita(cita1);

        Cita cita2 = new Cita();
        cita2.setFecha(LocalDate.of(2025, 3, 6));
        cita2.setMotivo("Alineación dirección");
        cita2.setImporte(new BigDecimal("65.00"));
        nuevoCliente.addCita(cita2);

        hibernateService.guardarClientesConCitas(nuevoCliente);
        System.out.println("Guardado con Hibernate -> " + nuevoCliente);

        System.out.println("-".repeat(80));
        System.out.println("H7 buscarFichaCompleta");
        Cliente ficha = hibernateService.buscarFichaCompleta(nuevoCliente.getId());
        System.out.println("Ficha completa: " + ficha);
        if (ficha != null) {
            System.out.println("Citas asociadas: " + ficha.getCitas());
        }

        System.out.println("-".repeat(80));
        System.out.println("H8 moverCita");
        hibernateService.moverCita(cita2.getId(), idClienteExistente);
        System.out.println("Cita id=" + cita2.getId() + " movida a cliente id=" + idClienteExistente);
        System.out.println("Ficha tras mover cita: " + hibernateService.buscarFichaCompleta(nuevoCliente.getId()));

        System.out.println("-".repeat(80));
        System.out.println("H9 citasCaras");
        List<Cita> caras = hibernateService.citasCaras(new BigDecimal("100.00"));
        caras.forEach(System.out::println);

        System.out.println("-".repeat(80));
        System.out.println("H2 generarAgenda");
        List<Cita> todasLasCitas = List.of(citaJdbc, cita1, cita2);
        Path salidaAgenda = Path.of("agenda_2025-03-05.txt");
        ficheroService.generarAgenda(LocalDate.of(2025, 3, 5), todasLasCitas, salidaAgenda);
        System.out.println("Agenda generada en: " + salidaAgenda.toAbsolutePath());
    }
}
package org.example.service;

import org.example.models.Cita;
import org.example.models.Cliente;
import org.example.repository.CitaDAO;
import org.example.repository.ClienteDAO;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class JdbcService {

    private static final String URL = "jdbc:mysql://localhost:3306/taller_clientes";
    private static final String USER = "root";
    private static final String PASSWORD = "pwd";

    private final ClienteDAO clienteDao;
    private final CitaDAO citaDao;

    public JdbcService() {
        this.clienteDao = new ClienteDAO();
        this.citaDao = new CitaDAO();
    }

    /**
     * H3. Inserta en la tabla cliente solo los clientes que no existan
     * (mismo nombre y misma persona_contacto).
     */
    public int importarClientes(List<Cliente> clientes) {
        if (clientes == null || clientes.isEmpty()) {
            return 0;
        }

        int insertados = 0;

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            conn.setAutoCommit(false);
            try {
                for (Cliente c : clientes) {
                    if (!clienteDao.existePorNombreYContacto(conn, c.getNombre(), c.getPersonaContacto())) {
                        insertados += clienteDao.insertar(conn, c);
                    }
                }
                conn.commit();
                return insertados;
            } catch (SQLException ex) {
                conn.rollback();
                throw new RuntimeException("Error al importar clientes; se hizo rollback", ex);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error de conexión JDBC en importarClientes", e);
        }
    }

    /**
     * H4. Registra una cita para un cliente existente y actualiza su ultima_cita
     * dentro de la misma transacción (todo o nada).
     */
    public void registrarCita(Integer idCliente, Cita cita) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            conn.setAutoCommit(false);
            try {
                if (!clienteDao.existePorId(conn, idCliente)) {
                    conn.rollback();
                    throw new IllegalArgumentException("No existe el cliente con id " + idCliente);
                }

                citaDao.insertar(conn, idCliente, cita);

                Optional<LocalDate> ultimaCitaOpt = clienteDao.buscarUltimaCitaPorId(conn, idCliente);
                LocalDate nuevaUltimaCita = cita.getFecha();
                if (ultimaCitaOpt.isPresent() && ultimaCitaOpt.get().isAfter(nuevaUltimaCita)) {
                    nuevaUltimaCita = ultimaCitaOpt.get();
                }

                clienteDao.actualizarUltimaCita(conn, idCliente, nuevaUltimaCita);

                conn.commit();
            } catch (Exception ex) {
                conn.rollback();
                throw new RuntimeException("Error al registrar cita para cliente " + idCliente + "; se hizo rollback", ex);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error de conexión JDBC en registrarCita", e);
        }
    }
    /**
     * H5. Devuelve el importe total facturado por cada cliente, identificado por su id.
     */
    public Map<Integer, BigDecimal> facturacionPorCliente() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            return clienteDao.obtenerFacturacionPorCliente(conn);
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar facturación por cliente", e);
        }
    }
}


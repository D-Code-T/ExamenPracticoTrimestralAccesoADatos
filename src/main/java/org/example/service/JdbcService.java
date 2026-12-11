package org.example.service;

import org.example.models.Cita;
import org.example.models.Cliente;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JdbcService {

    private static final String URL = "jdbc:mysql://localhost:3306/taller_clientes";
    private static final String USER = "root";
    private static final String PASSWORD = "pwd";

    /**
     * H3. Inserta en la tabla cliente solo los clientes que no existan
     * (comprobando mismo nombre y misma persona_contacto).
     * Devuelve cuántos clientes se han insertado realmente.
     */
    public int importarClientes(List<Cliente> clientes) {
        if (clientes == null || clientes.isEmpty()) {
            return 0;
        }

        String sqlExiste = """
                SELECT COUNT(*)
                FROM cliente
                WHERE nombre = ? AND persona_contacto = ?
                """;

        String sqlInsertar = """
                INSERT INTO cliente (nombre, tipo, fecha_alta, persona_contacto, telefono_contacto, ultima_cita)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        int insertados = 0;

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement psExiste = conn.prepareStatement(sqlExiste);
             PreparedStatement psInsertar = conn.prepareStatement(sqlInsertar)) {

            conn.setAutoCommit(false);

            try {
                for (Cliente c : clientes) {
                    psExiste.setString(1, c.getNombre());
                    psExiste.setString(2, c.getPersonaContacto());

                    boolean existe = false;
                    try (ResultSet rs = psExiste.executeQuery()) {
                        if (rs.next() && rs.getInt(1) > 0) {
                            existe = true;
                        }
                    }

                    if (!existe) {
                        psInsertar.setString(1, c.getNombre());
                        psInsertar.setString(2, c.getTipo());

                        if (c.getFechaAlta() != null) {
                            psInsertar.setDate(3, Date.valueOf(c.getFechaAlta()));
                        } else {
                            psInsertar.setNull(3, Types.DATE);
                        }

                        psInsertar.setString(4, c.getPersonaContacto());

                        if (c.getTelefonoContacto() != null) {
                            psInsertar.setString(5, c.getTelefonoContacto());
                        } else {
                            psInsertar.setNull(5, Types.VARCHAR);
                        }

                        if (c.getUltimaCita() != null) {
                            psInsertar.setDate(6, Date.valueOf(c.getUltimaCita()));
                        } else {
                            psInsertar.setNull(6, Types.DATE);
                        }

                        insertados += psInsertar.executeUpdate();
                    }
                }

                conn.commit();
                return insertados;
            } catch (SQLException ex) {
                conn.rollback();
                throw new RuntimeException("Error al importar clientes; se hizo rollback", ex);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error de conexión o sentencia JDBC en importarClientes", e);
        }
    }
    /**
     * H4. Registra una cita para un cliente existente y actualiza su ultima_cita
     * dentro de la misma transacción .
     */
    public void registrarCita(Integer idCliente, Cita cita) {
        String sqlExisteCliente = "SELECT ultima_cita FROM cliente WHERE id = ?";
        String sqlInsertarCita = """
                INSERT INTO cita (fecha, motivo, importe, cliente_id)
                VALUES (?, ?, ?, ?)
                """;
        String sqlActualizarCliente = "UPDATE cliente SET ultima_cita = ? WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement psBuscar = conn.prepareStatement(sqlExisteCliente);
             PreparedStatement psInsertar = conn.prepareStatement(sqlInsertarCita);
             PreparedStatement psActualizar = conn.prepareStatement(sqlActualizarCliente)) {

            conn.setAutoCommit(false);

            try {
                LocalDate ultimaCitaActual = null;
                boolean clienteExiste = false;

                psBuscar.setInt(1, idCliente);
                try (ResultSet rs = psBuscar.executeQuery()) {
                    if (rs.next()) {
                        clienteExiste = true;
                        Date d = rs.getDate("ultima_cita");
                        if (d != null) {
                            ultimaCitaActual = d.toLocalDate();
                        }
                    }
                }

                if (!clienteExiste) {
                    conn.rollback();
                    throw new IllegalArgumentException("No existe el cliente con id " + idCliente);
                }

                psInsertar.setDate(1, Date.valueOf(cita.getFecha()));
                if (cita.getMotivo() != null) {
                    psInsertar.setString(2, cita.getMotivo());
                } else {
                    psInsertar.setNull(2, Types.VARCHAR);
                }
                psInsertar.setBigDecimal(3, cita.getImporte());
                psInsertar.setInt(4, idCliente);
                psInsertar.executeUpdate();

                LocalDate nuevaUltimaCita = cita.getFecha();
                if (ultimaCitaActual != null && ultimaCitaActual.isAfter(nuevaUltimaCita)) {
                    nuevaUltimaCita = ultimaCitaActual;
                }

                psActualizar.setDate(1, Date.valueOf(nuevaUltimaCita));
                psActualizar.setInt(2, idCliente);
                psActualizar.executeUpdate();

                conn.commit();
            } catch (Exception ex) {
                conn.rollback();
                throw new RuntimeException("Error al registrar cita para cliente " + idCliente + "; se hizo rollback", ex);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error de conexión JDBC en registrarCita", e);
        }
    }


}


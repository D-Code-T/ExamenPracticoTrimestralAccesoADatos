package org.example.repository;

import org.example.models.Cliente;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class ClienteDAO {

    public boolean existePorNombreYContacto(Connection conn, String nombre, String personaContacto) throws SQLException {
        String sql = "SELECT COUNT(*) FROM cliente WHERE nombre = ? AND persona_contacto = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setString(2, personaContacto);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public int insertar(Connection conn, Cliente cliente) throws SQLException {
        String sql = """
                INSERT INTO cliente (nombre, tipo, fecha_alta, persona_contacto, telefono_contacto, ultima_cita)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getTipo());

            if (cliente.getFechaAlta() != null) {
                ps.setDate(3, Date.valueOf(cliente.getFechaAlta()));
            } else {
                ps.setNull(3, Types.DATE);
            }

            ps.setString(4, cliente.getPersonaContacto());

            if (cliente.getTelefonoContacto() != null) {
                ps.setString(5, cliente.getTelefonoContacto());
            } else {
                ps.setNull(5, Types.VARCHAR);
            }

            if (cliente.getUltimaCita() != null) {
                ps.setDate(6, Date.valueOf(cliente.getUltimaCita()));
            } else {
                ps.setNull(6, Types.DATE);
            }

            return ps.executeUpdate();
        }
    }

    public Optional<LocalDate> buscarUltimaCitaPorId(Connection conn, Integer idCliente) throws SQLException {
        String sql = "SELECT ultima_cita FROM cliente WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                Date fecha = rs.getDate("ultima_cita");
                return Optional.ofNullable(fecha != null ? fecha.toLocalDate() : null);
            }
        }
    }

    public boolean existePorId(Connection conn, Integer idCliente) throws SQLException {
        String sql = "SELECT 1 FROM cliente WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int actualizarUltimaCita(Connection conn, Integer idCliente, LocalDate nuevaFecha) throws SQLException {
        String sql = "UPDATE cliente SET ultima_cita = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(nuevaFecha));
            ps.setInt(2, idCliente);
            return ps.executeUpdate();
        }
    }

    public Map<Integer, BigDecimal> obtenerFacturacionPorCliente(Connection conn) throws SQLException {
        String sql = """
                SELECT c.id, COALESCE(SUM(ci.importe), 0.00) AS total_facturado
                FROM cliente c
                LEFT JOIN cita ci ON c.id = ci.cliente_id
                GROUP BY c.id
                ORDER BY c.id ASC
                """;
        Map<Integer, BigDecimal> facturacion = new LinkedHashMap<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                facturacion.put(rs.getInt("id"), rs.getBigDecimal("total_facturado"));
            }
        }
        return facturacion;
    }
}
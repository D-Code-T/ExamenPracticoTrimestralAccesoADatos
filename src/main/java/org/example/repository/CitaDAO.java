package org.example.repository;

import org.example.models.Cita;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;

public class CitaDAO {

    public int insertar(Connection conn, Integer idCliente, Cita cita) throws SQLException {
        String sql = """
                INSERT INTO cita (fecha, motivo, importe, cliente_id)
                VALUES (?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(cita.getFecha()));
            if (cita.getMotivo() != null) {
                ps.setString(2, cita.getMotivo());
            } else {
                ps.setNull(2, Types.VARCHAR);
            }
            ps.setBigDecimal(3, cita.getImporte());
            ps.setInt(4, idCliente);
            return ps.executeUpdate();
        }
    }
}
package org.example.models;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "cita")
public class Cita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "motivo", length = 100)
    private String motivo;

    @Column(name = "importe", precision = 8, scale = 2, nullable = false)
    private BigDecimal importe;

    @ManyToOne(
            fetch = FetchType.EAGER,
            optional = false
    )
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @Override
    public String toString() {
        String nombreCliente = (cliente != null) ? cliente.getNombre() : null;
        String personaContacto = (cliente != null) ? cliente.getPersonaContacto() : null;
        return "Cita{" +
                "id=" + id +
                ", fecha=" + fecha +
                ", motivo='" + motivo + '\'' +
                ", importe=" + importe +
                ", cliente=" + nombreCliente +
                ", personaContacto=" + personaContacto +
                '}';
    }
}
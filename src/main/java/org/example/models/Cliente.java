package org.example.models;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Data
@Entity
@Table(name = "cliente")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "nombre", length = 80, nullable = false)
    private String nombre;

    @Column(name = "tipo", length = 30, nullable = false)
    private String tipo;

    @Column(name = "fecha_alta")
    private LocalDate fechaAlta;

    @Column(name = "persona_contacto", length = 80, nullable = false)
    private String personaContacto;

    @Column(name = "telefono_contacto", length = 20)
    private String telefonoContacto;

    @Column(name = "ultima_cita")
    private LocalDate ultimaCita;

    @OneToMany(
            mappedBy = "cliente",
            fetch = FetchType.LAZY,
            cascade = CascadeType.PERSIST
    )
    private List<Cita> citas = new ArrayList<>();

    public void addCita(Cita cita) {
        cita.setCliente(this);
        this.citas.add(cita);
    }

    public void removeCita(Cita cita) {
        this.citas.remove(cita);
        cita.setCliente(null);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Cliente cliente = (Cliente) o;
        return Objects.equals(id, cliente.id)
                && Objects.equals(nombre, cliente.nombre)
                && Objects.equals(tipo, cliente.tipo)
                && Objects.equals(fechaAlta, cliente.fechaAlta)
                && Objects.equals(personaContacto, cliente.personaContacto)
                && Objects.equals(telefonoContacto, cliente.telefonoContacto)
                && Objects.equals(ultimaCita, cliente.ultimaCita);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nombre, tipo, fechaAlta, personaContacto, telefonoContacto, ultimaCita);
    }
}
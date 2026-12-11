package org.example.service;

import org.example.SessionFactoryProvider;
import org.example.models.Cita;
import org.example.models.Cliente;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.math.BigDecimal;
import java.util.List;

public class HibernateService {

    private final SessionFactory sf;

    public HibernateService() {
        this.sf = SessionFactoryProvider.getSessionFactory();
    }

    /**
     * H6. Guarda un cliente nuevo junto con sus citas en una sola operación.
     * Como citas tiene cascade = CascadeType.PERSIST, al hacer persist del cliente
     * se guardan también sus citas asociadas.
     */
    public Cliente guardarClientesConCitas(Cliente cliente) {
        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            session.persist(cliente);
            tx.commit();
            return cliente;
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    /**
     * H7. Busca la ficha completa de un cliente con todas sus citas.
     * Usa LEFT JOIN FETCH para traer cliente y citas en una sola consulta
     * (y que siga devolviendo el cliente aunque no tenga citas).
     */
    public Cliente buscarFichaCompleta(Integer idCliente) {
        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            Cliente cliente = session.createQuery(
                            "SELECT DISTINCT c FROM Cliente c LEFT JOIN FETCH c.citas WHERE c.id = :id",
                            Cliente.class)
                    .setParameter("id", idCliente)
                    .uniqueResult();
            tx.commit();
            return cliente;
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    /**
     * H8. Mueve una cita de su cliente actual a otro cliente de destino,
     * conservando fecha, motivo e importe. Si alguno no existe, no cambia nada.
     */
    public void moverCita(Integer idCita, Integer idClienteDestino) {
        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            Cita cita = session.find(Cita.class, idCita);
            Cliente destino = session.find(Cliente.class, idClienteDestino);

            if (cita == null || destino == null) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                return;
            }

            if (cita.getCliente() != null) {
                cita.getCliente().removeCita(cita);
            }
            destino.addCita(cita);

            tx.commit();
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    /**
     * H9. Lista las citas con importe mayor al indicado, ordenadas de mayor a menor importe.
     * Como Cita.cliente es EAGER, al hacer toString() de Cita se muestran fecha, motivo,
     * importe, nombre del cliente y persona de contacto.
     */
    public List<Cita> citasCaras(BigDecimal importeMinimo) {
        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            List<Cita> citas = session.createQuery(
                            "FROM Cita ci WHERE ci.importe > :importe ORDER BY ci.importe DESC",
                            Cita.class)
                    .setParameter("importe", importeMinimo)
                    .getResultList();
            tx.commit();
            return citas;
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }
}
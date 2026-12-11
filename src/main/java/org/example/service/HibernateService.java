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


}
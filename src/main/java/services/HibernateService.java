package services;

import models.Mascota;
import models.Visita;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.List;

public class HibernateService {

    private final SessionFactory sessionFactory;

    public HibernateService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public void guardarMascotaConVisitas(Mascota mascota) {
        Transaction tx = null;

        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();

            session.persist(mascota);

            if (mascota.getVisitas() != null) {
                for (Visita visita : mascota.getVisitas()) {
                    visita.setMascota_id(mascota);
                    session.persist(visita);
                }
            }

            tx.commit();
        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }
            throw e;
        }
    }

    public List<Mascota> buscarFichaCompleta() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                    "SELECT DISTINCT m FROM Mascota m LEFT JOIN FETCH m.visitas",
                    Mascota.class
            ).list();
        }
    }
}
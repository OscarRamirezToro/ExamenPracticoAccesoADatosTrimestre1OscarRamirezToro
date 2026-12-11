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

    public void moverVisita(long visitaId, long mascotaOrigenId, long mascotaDestinoId) {
        Transaction tx = null;

        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();

            Visita visita = session.get(Visita.class, visitaId);
            Mascota destino = session.get(Mascota.class, mascotaDestinoId);

            if (visita == null || destino == null || visita.getMascota_id() == null
                    || visita.getMascota_id().getId() != mascotaOrigenId) {
                throw new IllegalArgumentException("Datos de visita o mascotas no válidos para el traslado.");
            }

            visita.setMascota_id(destino);

            tx.commit();
        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }
            throw e;
        }
    }

    public List<Object[]> visitasCaras(double importeMinimo) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                            """
                            SELECT v.fecha, v.motivo, v.importe, m.nombre, m.nombre_dueno
                            FROM Visita v
                            JOIN v.mascota_id m
                            WHERE v.importe > :importeMinimo
                            ORDER BY v.importe DESC
                            """,
                            Object[].class
                    )
                    .setParameter("importeMinimo", importeMinimo)
                    .list();
        }
    }
}
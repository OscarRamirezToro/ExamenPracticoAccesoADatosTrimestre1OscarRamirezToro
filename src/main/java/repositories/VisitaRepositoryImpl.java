package repositories;

import models.Visita;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

public class VisitaRepositoryImpl implements VisitaRepository{
    private SessionFactory sf;
    public VisitaRepositoryImpl() {}
    public VisitaRepositoryImpl(SessionFactory sessionFactory) {
        this.sf = sessionFactory;
    }

    @Override
    public Visita save (Visita visita) {
        sf.inTransaction(session ->
        {if (visita.getId() == null) {
            session.persist(visita);
        } else {
            session.merge(visita);
        }
        });

        return visita;
    }

    @Override
    public Optional<Visita> findById(Long id) {
        return Optional.ofNullable(sf.fromSession(s -> s.find(Visita.class, id)));
    }

    @Override
    public List<Visita> findAll() {
        return sf.fromSession(s -> s.createQuery("from Mascota", Visita.class).list());
    }

    @Override
    public void delete(Visita visita) {
        sf.inTransaction(session -> session.remove(session.merge(visita)));
    }
}
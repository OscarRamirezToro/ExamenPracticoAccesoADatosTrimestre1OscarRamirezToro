package repositories;

import models.Mascota;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

public class MascotaRepositoryImpl implements MascotaRepository{
    private SessionFactory sf;
    public MascotaRepositoryImpl() {}
    public MascotaRepositoryImpl(SessionFactory sessionFactory) {
        this.sf = sessionFactory;
    }

    @Override
    public Mascota save (Mascota mascota) {
        sf.inTransaction(session ->
        {if (mascota.getId() == null) {
            session.persist(mascota);
        } else {
            session.merge(mascota);
        }
        });

        return mascota;
    }

    @Override
    public Optional<Mascota> findById(Long id) {
        return Optional.ofNullable(sf.fromSession(s -> s.find(Mascota.class, id)));
    }

    @Override
    public List<Mascota> findAll() {
        return sf.fromSession(s -> s.createQuery("from Mascota", Mascota.class).list());
    }

    @Override
    public List<Mascota> findByName(String name) {
        return sf.fromSession(s -> s.createQuery("from Mascota s where s.nombre = :name", Mascota.class).setParameter("nombre", name).list());
    }

    @Override
    public void delete(Mascota mascota) {
        sf.inTransaction(session -> session.remove(session.merge(mascota)));
    }
}
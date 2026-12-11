package repositories;

import models.Mascota;
import java.util.List;
import java.util.Optional;

public interface MascotaRepository {
    Mascota save(Mascota mascota);
    Optional<Mascota> findById(Long id);
    List<Mascota> findAll();
    List<Mascota> findByName(String name);
    void delete(Mascota mascota);
}
package repositories;

import models.Visita;
import java.util.List;
import java.util.Optional;

public interface VisitaRepository {
    Visita save(Visita visita);
    Optional<Visita> findById(Visita visita);
    List<Visita> findAll();
    void delete(Visita visita);
}
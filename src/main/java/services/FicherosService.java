package services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import models.Mascota;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class FicherosService {

    private final Path rutaArchivo;
    private final ObjectMapper objectMapper;
    private final List<Mascota> mascotasEnMemoria;

    public FicherosService(Path rutaArchivo, ObjectMapper objectMapper) throws IOException {
        this.rutaArchivo = rutaArchivo;
        this.objectMapper = objectMapper;
        this.mascotasEnMemoria = cargarDesdeDisco();
    }

    private List<Mascota> cargarDesdeDisco() throws IOException {
        if (Files.notExists(rutaArchivo) || Files.size(rutaArchivo) == 0) {
            return new ArrayList<>();
        }

        return objectMapper.readValue(
                rutaArchivo.toFile(),
                new TypeReference<ArrayList<Mascota>>() {}
        );
    }

    public List<Mascota> leerMascotas() {
        return Collections.unmodifiableList(mascotasEnMemoria);
    }

    public void agregarMascota(Mascota mascota) {
        mascotasEnMemoria.add(mascota);
    }

    public boolean eliminarMascota(Mascota mascota) {
        return mascotasEnMemoria.remove(mascota);
    }

    public void guardarCambios() throws IOException {
        objectMapper.writerWithDefaultPrettyPrinter()
                .writeValue(rutaArchivo.toFile(), mascotasEnMemoria);
    }


    public void generarAgenda(LocalDate fecha, Path rutaDestino) throws IOException {
        List<String> lineas = mascotasEnMemoria.stream()
                .sorted(Comparator.comparing(Mascota::getNombre, String.CASE_INSENSITIVE_ORDER))
                .flatMap(mascota -> mascota.getVisitas().stream()
                        .filter(visita -> fecha.equals(visita.getFecha()))
                        .map(visita -> String.format(
                                "Mascota: %s | Motivo: %s",
                                mascota.getNombre(),
                                visita.getMotivo()
                        ))
                )
                .collect(Collectors.toList());

        Files.write(rutaDestino, lineas, StandardCharsets.UTF_8);
    }
}
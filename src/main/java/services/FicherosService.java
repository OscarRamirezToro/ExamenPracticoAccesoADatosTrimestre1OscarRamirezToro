package services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import models.Mascota;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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


}
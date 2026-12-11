package models;

import java.time.LocalDate;

public class Mascota {
    private Long id;
    private String nombre;
    private String especie;
    private LocalDate fecha_nacimiento;
    private String nombre_dueno;
    private String telefono_dueno;
    private LocalDate ultima_visita;

    public Mascota(Long id, String nombre, String especie, LocalDate fecha_nacimiento, String nombre_dueno, String telefono_dueno, LocalDate ultima_visita) {
        this.id = id;
        this.nombre = nombre;
        this.especie = especie;
        this.fecha_nacimiento = fecha_nacimiento;
        this.nombre_dueno = nombre_dueno;
        this.telefono_dueno = telefono_dueno;
        this.ultima_visita = ultima_visita;
    }
}
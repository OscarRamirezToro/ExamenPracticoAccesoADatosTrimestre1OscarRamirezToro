package models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import models.Visita;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name="Mascota")
public class Mascota {

    @OneToMany(mappedBy="Mascota")
    private List<Visita> visitas = new ArrayList<Visita>();

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="nombre", nullable = false, length=50)
    private String nombre;

    @Column(name="especie", nullable = false, length=30)
    private String especie;

    @Column(name="fecha_nacimiento")
    private LocalDate fecha_nacimiento;

    @Column(name="nombre_dueno", nullable = false, length=80)
    private String nombre_dueno;

    @Column(name="telefono_dueno", length=20)
    private String telefono_dueno;

    @Column(name="ultima_visita")
    private LocalDate ultima_visita;

}
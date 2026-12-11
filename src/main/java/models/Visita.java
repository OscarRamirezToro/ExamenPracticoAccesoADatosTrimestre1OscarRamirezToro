package models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import models.Mascota;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name="Visita")
public class Visita {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="fecha", nullable = false)
    private LocalDate fecha;

    @Column(name="motivo", length = 100)
    private String motivo;

    @Column(name="importe", precision = 10, scale = 2)
    private Double importe;

    @ManyToOne
    @JoinColumn(name="mascota_id")
    private Mascota mascota_id;
}
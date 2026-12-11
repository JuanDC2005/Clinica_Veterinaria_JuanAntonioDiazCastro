package org.example.models;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Data
@Entity
@Table(name = "mascota")
public class Mascota {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @Column(name = "especie", nullable = false)
    private String especie;

    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    @Column(name = "nombre_dueno", nullable = false)
    private String nombreDueno;

    @Column(name = "telefono_dueno")
    private String telefonoDueno;

    @Column(name = "ultima_visita")
    private LocalDate ultimaVisita;

    @OneToMany(mappedBy = "mascota",
            fetch = FetchType.LAZY,
            cascade = CascadeType.PERSIST)
    private List<Visita> visitas = new ArrayList<>();

    public void addVisita(Visita v) {
        v.setMascota(this);
        this.visitas.add(v);
    }

    public void removeVisita(Visita v) {
        this.visitas.remove(v);
        v.setMascota(null);
    }

    // equals sin la lista de visitas, para no entrar en bucle con Visita
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Mascota mascota = (Mascota) o;
        return Objects.equals(id, mascota.id) && Objects.equals(nombre, mascota.nombre) && Objects.equals(nombreDueno, mascota.nombreDueno);
    }
}

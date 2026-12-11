package org.example.services;

import org.example.models.Mascota;
import org.example.models.Visita;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import java.math.BigDecimal;
import java.util.List;

public class HibernateService {

    private final SessionFactory sf;

    public HibernateService() {
        var cfg = new Configuration().configure();
        this.sf = cfg.buildSessionFactory();
    }

    // H6: guarda una mascota nueva junto con sus visitas en una sola operación.
    public Mascota guardarMascotaConVisitas(Mascota mascota) {
        sf.inTransaction((session) -> {
            session.persist(mascota);
        });
        return mascota;
    }

    // H7: devuelve la mascota con todas sus visitas, o null si no existe.
    public Mascota buscarFichaCompleta(Integer idMascota) {
        return sf.fromTransaction((session) -> {
            return session.createQuery(
                            "FROM Mascota m LEFT JOIN FETCH m.visitas WHERE m.id = :id",
                            Mascota.class)
                    .setParameter("id", idMascota)
                    .uniqueResult();
        });
    }

    // H8: pasa una visita de su mascota a otra mascota, conservando fecha, motivo e importe.
    public void moverVisita(Integer idVisita, Integer idMascotaDestino) {
        sf.inTransaction((session) -> {
            Visita visita = session.find(Visita.class, idVisita);
            Mascota destino = session.find(Mascota.class, idMascotaDestino);

            if (visita == null || destino == null) { return; }

            visita.getMascota().removeVisita(visita);
            destino.addVisita(visita);
        });
    }

    // H9: visitas con importe mayor que el mínimo, ordenadas de mayor a menor importe
    public List<Visita> visitasCaras(BigDecimal importeMinimo) {
        return sf.fromTransaction((session) -> {
            return session.createQuery(
                            "FROM Visita v WHERE v.importe > :importe ORDER BY v.importe DESC",
                            Visita.class)
                    .setParameter("importe", importeMinimo)
                    .getResultList();
        });
    }
}

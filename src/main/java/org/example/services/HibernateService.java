package org.example.services;

import org.example.models.Mascota;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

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
}

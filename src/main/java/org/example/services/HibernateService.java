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
}

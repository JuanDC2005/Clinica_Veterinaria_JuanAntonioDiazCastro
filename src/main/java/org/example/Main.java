package org.example;

import org.example.models.Mascota;
import org.example.models.MascotaRecord;
import org.example.models.Visita;
import org.example.services.FicherosService;
import org.example.services.HibernateService;
import org.example.services.JdbcService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class Main {
    static void main() {
        FicherosService ficherosService = new FicherosService();

        // ---------- H1 leerMascotas ----------
        System.out.println("----- H1 leerMascotas -----");
        List<MascotaRecord> mascotas = ficherosService.leerMascotas("mascotas.json");
        for (MascotaRecord m : mascotas) {
            System.out.println(m.nombre() + " (" + m.especie() + ") - dueño: " + m.nombreDueno()
                    + " - visitas: " + m.visitas().size());
        }

        // ---------- H2 generarAgenda ----------
        System.out.println("----- H2 generarAgenda -----");
        ficherosService.generarAgenda(mascotas, LocalDate.of(2026, 5, 18), "agenda_2026-05-18.txt");
        System.out.println("Generado agenda_2026-05-18.txt");
        ficherosService.generarAgenda(mascotas, LocalDate.of(2025, 1, 1), "agenda_2025-01-01.txt");
        System.out.println("Generado agenda_2025-01-01.txt (día sin visitas)");

        // ---------- H3 importarMascotas ----------
        System.out.println("----- H3 importarMascotas -----");
        JdbcService jdbcService = new JdbcService();
        System.out.println("Importación hecha, mascotas insertadas: " + jdbcService.importarMascotas(mascotas));

        // ---------- H4 registrarVisita ----------
        System.out.println("----- H4 registrarVisita -----");
        boolean registrada = jdbcService.registrarVisita(1, LocalDate.of(2026, 10, 30), "Vacunación", new BigDecimal("30.00"));
        System.out.println("Visita para la mascota 1: " + registrada);
        boolean noRegistrada = jdbcService.registrarVisita(67, LocalDate.of(2026, 10, 30), "Revisión general", new BigDecimal("45.00"));
        System.out.println("Visita para la mascota 67 (no existe): " + noRegistrada);

        // ---------- H5 facturacionPorMascota ----------
        System.out.println("----- H5 facturacionPorMascota -----");
        Map<Integer, BigDecimal> facturacion = jdbcService.facturacionPorMascota();
        for (Integer id : facturacion.keySet()) {
            System.out.println("Mascota " + id + ": " + facturacion.get(id) + " €");
        }

        // ---------- H6 guardarMascotaConVisitas ----------
        System.out.println("----- H6 guardarMascotaConVisitas -----");
        HibernateService hibernateService = new HibernateService();

        Mascota coco = new Mascota();
        coco.setNombre("Coco");
        coco.setEspecie("Perro");
        coco.setFechaNacimiento(LocalDate.of(2022, 6, 1));
        coco.setNombreDueno("Marta Ruiz");
        coco.setTelefonoDueno("600111222");

        Visita v1 = new Visita();
        v1.setFecha(LocalDate.of(2026, 11, 3));
        v1.setMotivo("Revisión");
        v1.setImporte(new BigDecimal("25.00"));
        coco.addVisita(v1);

        Visita v2 = new Visita();
        v2.setFecha(LocalDate.of(2026, 12, 1));
        v2.setMotivo("Vacunación");
        v2.setImporte(new BigDecimal("60.00"));
        coco.addVisita(v2);

        hibernateService.guardarMascotaConVisitas(coco);
        System.out.println(coco);

        // ---------- H7 buscarFichaCompleta ----------
        System.out.println("----- H7 buscarFichaCompleta -----");
        System.out.println(hibernateService.buscarFichaCompleta(coco.getId()));
        System.out.println(hibernateService.buscarFichaCompleta(67));

        // ---------- H8 moverVisita ----------
        System.out.println("----- H8 moverVisita -----");
        hibernateService.moverVisita(v2.getId(), 1);
        System.out.println(hibernateService.buscarFichaCompleta(coco.getId()));
        System.out.println(hibernateService.buscarFichaCompleta(1));

        hibernateService.moverVisita(67, 1);
        hibernateService.moverVisita(v1.getId(), 67);
        System.out.println(hibernateService.buscarFichaCompleta(coco.getId()));

        // ---------- H9 visitasCaras ----------
        System.out.println("----- H9 visitasCaras (importe > 40) -----");
        for (Visita v : hibernateService.visitasCaras(new BigDecimal("40"))) {
            System.out.println(v.getFecha() + " | " + v.getMotivo() + " | " + v.getImporte()
                    + " | " + v.getMascota().getNombre() + " | " + v.getMascota().getNombreDueno());
        }
    }
}

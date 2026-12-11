package org.example;

import org.example.models.MascotaRecord;
import org.example.services.FicherosService;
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
    }
}

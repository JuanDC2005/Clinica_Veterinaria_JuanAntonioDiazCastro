package org.example;

import org.example.models.MascotaRecord;
import org.example.services.FicherosService;

import java.time.LocalDate;
import java.util.List;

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
    }
}

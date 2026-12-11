package org.example;

import org.example.models.MascotaRecord;
import org.example.services.FicherosService;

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
    }
}

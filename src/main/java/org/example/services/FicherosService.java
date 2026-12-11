package org.example.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.example.models.MascotaRecord;
import org.example.models.VisitaRecord;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FicherosService {

    private final ObjectMapper mapper = new ObjectMapper();

    public FicherosService() {
        mapper.registerModule(new JavaTimeModule());
    }

    // H1: carga mascotas.json en memoria
    public List<MascotaRecord> leerMascotas(String ruta) {
        try {
            return mapper.readValue(new File(ruta), new TypeReference<List<MascotaRecord>>() {
            });
        } catch (IOException e) {
            throw new RuntimeException("Error al leer " + ruta, e);
        }
    }

    // H2: guarda en un fichero de texto las visitas de un día, ordenadas por nombre de mascota
    public void generarAgenda(List<MascotaRecord> mascotas, LocalDate fecha, String ruta) {
        List<String> visitasDelDia = new ArrayList<>();
        for (MascotaRecord m : mascotas) {
            for (VisitaRecord v : m.visitas()) {
                if (v.fecha().equals(fecha)) {
                    visitasDelDia.add(m.nombre() + " - " + v.motivo());
                }
            }
        }

        Collections.sort(visitasDelDia);

        List<String> lineas = new ArrayList<>();
        lineas.add("AGENDA DEL " + fecha);
        lineas.add("--------------------");
        lineas.add("--------------------");
        if (visitasDelDia.isEmpty()) {
            lineas.add("No hay visitas este día");
        } else {
            lineas.addAll(visitasDelDia);
        }
        lineas.add("");
        lineas.add("Total de visitas: " + visitasDelDia.size());

        try {
            Files.write(Path.of(ruta), lineas);
        } catch (IOException e) {
            throw new RuntimeException("Error al escribir " + ruta, e);
        }
    }
}

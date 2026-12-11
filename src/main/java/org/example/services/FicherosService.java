package org.example.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.example.models.MascotaRecord;

import java.io.File;
import java.io.IOException;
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
}

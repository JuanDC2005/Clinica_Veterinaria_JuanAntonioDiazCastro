package org.example.services;

import org.example.models.MascotaRecord;
import org.example.models.VisitaRecord;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JdbcService {

    private static final String URL = "jdbc:mysql://localhost:3307/veterinaria";
    private static final String USER = "user";
    private static final String PASSWORD = "pwd";

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public int importarMascotas(List<MascotaRecord> mascotas) {
        String sqlMascota = "INSERT INTO mascota (nombre, especie, fecha_nacimiento, nombre_dueno, telefono_dueno, ultima_visita) " +
                "VALUES (?,?,?,?,?,?)";
        String sqlVisita = "INSERT INTO visita (fecha, motivo, importe, mascota_id) VALUES (?,?,?,?)";
        int insertadas = 0;

        try (Connection conn = getConnection()) {
            for (MascotaRecord m : mascotas) {
                if (existeMascota(conn, m.nombre(), m.nombreDueno())) {
                    continue;
                }

                int idMascota = 0;
                try (PreparedStatement pst = conn.prepareStatement(sqlMascota, Statement.RETURN_GENERATED_KEYS)) {
                    pst.setString(1, m.nombre());
                    pst.setString(2, m.especie());
                    pst.setObject(3, m.fechaNacimiento());
                    pst.setString(4, m.nombreDueno());
                    pst.setString(5, m.telefonoDueno());
                    pst.setObject(6, m.ultimaVisita());
                    pst.executeUpdate();

                    try (ResultSet rs = pst.getGeneratedKeys()) {
                        if (rs.next()) {
                            idMascota = rs.getInt(1);
                        }
                    }
                }

                for (VisitaRecord v : m.visitas()) {
                    try (PreparedStatement pst = conn.prepareStatement(sqlVisita)) {
                        pst.setObject(1, v.fecha());
                        pst.setString(2, v.motivo());
                        pst.setBigDecimal(3, v.importe());
                        pst.setInt(4, idMascota);
                        pst.executeUpdate();
                    }
                }

                insertadas++;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return insertadas;
    }

    // H4: inserta la visita y actualiza ultima_visita de la mascota en una transacción.
    public boolean registrarVisita(int idMascota, LocalDate fecha, String motivo, BigDecimal importe) {
        String sqlVisita = "INSERT INTO visita (fecha, motivo, importe, mascota_id) VALUES (?,?,?,?)";
        String sqlMascota = "UPDATE mascota SET ultima_visita = ? WHERE id = ?";

        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement pst = conn.prepareStatement(sqlVisita)) {
                    pst.setObject(1, fecha);
                    pst.setString(2, motivo);
                    pst.setBigDecimal(3, importe);
                    pst.setInt(4, idMascota);
                    pst.executeUpdate();
                }

                int filas;
                try (PreparedStatement pst = conn.prepareStatement(sqlMascota)) {
                    pst.setObject(1, fecha);
                    pst.setInt(2, idMascota);
                    filas = pst.executeUpdate();
                }

                if (filas == 0) {
                    conn.rollback();
                    return false;
                }

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // H5: importe total facturado por cada mascota (id de la mascota -> total)
    public Map<Integer, BigDecimal> facturacionPorMascota() {
        String sql = "SELECT mascota_id, SUM(importe) AS total FROM visita GROUP BY mascota_id";
        Map<Integer, BigDecimal> facturacion = new HashMap<>();

        try (Connection conn = getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                facturacion.put(rs.getInt("mascota_id"), rs.getBigDecimal("total"));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return facturacion;
    }

    private boolean existeMascota(Connection conn, String nombre, String nombreDueno) throws SQLException {
        String sql = "SELECT COUNT(*) FROM mascota WHERE nombre = ? AND nombre_dueno = ?";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, nombre);
            pst.setString(2, nombreDueno);
            try (ResultSet rs = pst.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }
}

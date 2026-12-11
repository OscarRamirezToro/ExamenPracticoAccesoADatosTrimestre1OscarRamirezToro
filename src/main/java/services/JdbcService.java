package services;

import models.Mascota;
import models.Visita;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.List;

public class JdbcService {

    private final Connection connection;

    public JdbcService(Connection connection) {
        this.connection = connection;
    }

    public int importarMascotas(List<Mascota> mascotas) throws SQLException {
        String sqlExiste = "SELECT 1 FROM Mascota WHERE nombre = ? AND especie = ? AND nombre_dueno = ?";
        String sqlInsert = "INSERT INTO Mascota (nombre, especie, fecha_nacimiento, nombre_dueno, telefono_dueno, ultima_visita) VALUES (?, ?, ?, ?, ?, ?)";

        int insertadas = 0;

        try (PreparedStatement psExiste = connection.prepareStatement(sqlExiste);
             PreparedStatement psInsert = connection.prepareStatement(sqlInsert)) {

            for (Mascota m : mascotas) {
                psExiste.setString(1, m.getNombre());
                psExiste.setString(2, m.getEspecie());
                psExiste.setString(3, m.getNombre_dueno());

                try (ResultSet rs = psExiste.executeQuery()) {
                    if (!rs.next()) {
                        psInsert.setString(1, m.getNombre());
                        psInsert.setString(2, m.getEspecie());
                        psInsert.setObject(3, m.getFecha_nacimiento() != null ? Date.valueOf(m.getFecha_nacimiento()) : null, Types.DATE);
                        psInsert.setString(4, m.getNombre_dueno());
                        psInsert.setString(5, m.getTelefono_dueno());
                        psInsert.setObject(6, m.getUltima_visita() != null ? Date.valueOf(m.getUltima_visita()) : null, Types.DATE);
                        psInsert.executeUpdate();
                        insertadas++;
                    }
                }
            }
        }

        return insertadas;
    }

    public void registrarVisita(Visita visita) throws SQLException {
        String sqlInsert = "INSERT INTO Visita (fecha, motivo, importe, mascota_id) VALUES (?, ?, ?, ?)";
        String sqlUpdate = "UPDATE Mascota SET ultima_visita = ? WHERE id = ?";

        long mascotaId = visita.getMascota_id().getId();
        Date fechaSql = Date.valueOf(visita.getFecha());

        try (PreparedStatement psInsert = connection.prepareStatement(sqlInsert);
             PreparedStatement psUpdate = connection.prepareStatement(sqlUpdate)) {

            psInsert.setDate(1, fechaSql);
            psInsert.setString(2, visita.getMotivo());
            psInsert.setObject(3, visita.getImporte(), Types.DOUBLE);
            psInsert.setLong(4, mascotaId);
            psInsert.executeUpdate();

            psUpdate.setDate(1, fechaSql);
            psUpdate.setLong(2, mascotaId);
            psUpdate.executeUpdate();
        }
    }

    public double facturacionPorMascota(long mascotaId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(importe), 0) FROM Visita WHERE mascota_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, mascotaId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0.0;
            }
        }
    }
}
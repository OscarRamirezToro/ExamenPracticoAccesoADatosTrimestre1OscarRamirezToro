package services;

import models.Mascota;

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
}
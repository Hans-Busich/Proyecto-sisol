package dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.CallableStatementCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** DAO web de órdenes; utiliza el DataSource administrado por Spring. */
@Repository
public class OrdenDAO {
    private final JdbcTemplate jdbc;

    // Compatibilidad temporal con los controladores Java antiguos todavía existentes.
    public OrdenDAO() { this(new JdbcTemplate(DBConnection.createDataSource())); }

    @Autowired
    public OrdenDAO(JdbcTemplate jdbc) {
        this.jdbc = Objects.requireNonNull(jdbc, "jdbc");
    }

    public int registrarOrden(int idPaciente, int idMedico, String tipoExamen) {
        if (idPaciente <= 0 || idMedico <= 0 || tipoExamen == null || tipoExamen.isBlank()
                || tipoExamen.trim().length() > 100) {
            throw new IllegalArgumentException("Comprueba paciente, médico y tipo de examen.");
        }
        Integer id = jdbc.execute("{CALL sp_registrar_orden(?,?,?)}",
                (CallableStatementCallback<Integer>) cs -> {
            cs.setInt(1, idPaciente);
            cs.setInt(2, idMedico);
            cs.setString(3, tipoExamen.trim());
            boolean hayResultado = cs.execute();
            while (true) {
                if (hayResultado) {
                    try (ResultSet rs = cs.getResultSet()) {
                        if (rs != null && rs.next()) {
                            int nuevoId = rs.getInt(1);
                            if (!rs.wasNull() && nuevoId > 0) return nuevoId;
                        }
                    }
                } else if (cs.getUpdateCount() == -1) break;
                hayResultado = cs.getMoreResults();
            }
            throw new SQLException("El procedimiento no devolvió un ID de orden válido.");
        });
        if (id == null || id <= 0) throw new IllegalStateException("Registro sin confirmación.");
        return id;
    }

    public boolean existePaciente(int id) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM Paciente WHERE idPaciente=?", Integer.class, id);
        return n != null && n > 0;
    }

    public boolean existeMedico(int id) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM Medico WHERE idMedico=?", Integer.class, id);
        return n != null && n > 0;
    }

    public List<Map<String,Object>> listarOrdenes() {
        return jdbc.queryForList("SELECT idOrden, idPaciente, idMedico, tipoExamen FROM OrdenLaboratorio ORDER BY idOrden DESC LIMIT 100");
    }

    public Map<String,Object> obtenerEstadisticas() {
        return jdbc.execute("{CALL sp_reporte_estadisticas()}",
                (CallableStatementCallback<Map<String,Object>>) cs -> {
            java.util.Map<String,Object> reporte = new java.util.HashMap<>();
            boolean has = cs.execute();
            if (has) {
                java.util.List<java.util.Map<String,Object>> filas = new java.util.ArrayList<>();
                try (ResultSet rs = cs.getResultSet()) {
                    while (rs.next()) {
                        filas.add(java.util.Map.of("tipoExamen", rs.getString("tipoExamen"),
                                                  "cantidad", rs.getInt("cantidad")));
                    }
                }
                reporte.put("examenes", filas);
            }
            if (cs.getMoreResults()) {
                try (ResultSet rs = cs.getResultSet()) {
                    reporte.put("horas_promedio", rs.next() ? rs.getDouble("horas_promedio") : 0d);
                }
            }
            if (cs.getMoreResults()) {
                java.util.List<java.util.Map<String,Object>> filas = new java.util.ArrayList<>();
                try (ResultSet rs = cs.getResultSet()) {
                    while (rs.next()) {
                        filas.add(java.util.Map.of("tipoExamen", rs.getString("tipoExamen"),
                                                  "cnt", rs.getInt("cnt")));
                    }
                }
                reporte.put("top5", filas);
            }
            return reporte;
        });
    }
}

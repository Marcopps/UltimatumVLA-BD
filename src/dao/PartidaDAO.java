package dao;

import db.ConexionDB;

import java.sql.*;

public class PartidaDAO {

    private final Connection conn;

    public PartidaDAO() throws SQLException {
        this.conn = ConexionDB.getInstance().getConexion();
    }

    public int nuevaPartida() throws SQLException {
        String sql = "INSERT INTO partidas (estado) VALUES ('en_curso')";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        }
        throw new SQLException("No se pudo crear la partida.");
    }

    public void terminarPartida(int partidaId, int ganadorJugadorId) throws SQLException {
        String sql = "UPDATE partidas SET estado='terminada', ganador_id=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ganadorJugadorId);
            ps.setInt(2, partidaId);
            ps.executeUpdate();
        }
    }

    public void registrarRonda(int partidaId, int jugadorId, int preguntaId,
                               int numeroRonda, String respuestaDada,
                               boolean fueCorrecta, int tiempoUsado,
                               String comodinUsado, int rebotadaA) throws SQLException {
        String sql = "INSERT INTO rondas "
                + "(partida_id, jugador_id, pregunta_id, numero_ronda, "
                + " respuesta_dada, fue_correcta, tiempo_usado, comodin_usado, rebotada_a) "
                + "VALUES (?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1,    partidaId);
            ps.setInt(2,    jugadorId);
            ps.setInt(3,    preguntaId);
            ps.setInt(4,    numeroRonda);
            ps.setString(5, respuestaDada);
            ps.setBoolean(6, fueCorrecta);
            ps.setInt(7,    tiempoUsado);
            ps.setString(8, comodinUsado);
            if (rebotadaA > 0) ps.setInt(9, rebotadaA);
            else               ps.setNull(9, Types.INTEGER);
            ps.executeUpdate();
        }
    }
}
package dao;

import db.ConexionDB;
import modelo.Jugador;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JugadorDAO {

    private final Connection conn;

    public JugadorDAO() throws SQLException {
        this.conn = ConexionDB.getInstance().getConexion();
    }

    public int insertar(Jugador j) throws SQLException {
        String sql = "INSERT INTO jugadores "
                + "(partida_id, nombre, vidas, eliminado, "
                + " comodin_rebote, comodin_matar, comodin_internet, comodin_aliarse, comodin_cambio, "
                + " posicion_turno) "
                + "VALUES (?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1,     j.getPartidaId());
            ps.setString(2,  j.getNombre());
            ps.setInt(3,     j.getVidas());
            ps.setBoolean(4, j.isEliminado());
            ps.setInt(5,     j.getComodinRebote());
            ps.setBoolean(6, j.isComodinMatar());
            ps.setBoolean(7, j.isComodinInternet());
            ps.setBoolean(8, j.isComodinAliarse());
            ps.setBoolean(9, j.isComodinCambio());
            ps.setInt(10,    j.getPosicionTurno());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                int nuevoId = rs.getInt(1);
                j.setId(nuevoId);
                return nuevoId;
            }
        }
        throw new SQLException("No se pudo insertar el jugador.");
    }

    public void actualizar(Jugador j) throws SQLException {
        String sql = "UPDATE jugadores SET "
                + "vidas=?, eliminado=?, "
                + "comodin_rebote=?, comodin_matar=?, comodin_internet=?, comodin_aliarse=?, comodin_cambio=? "
                + "WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1,     j.getVidas());
            ps.setBoolean(2, j.isEliminado());
            ps.setInt(3,     j.getComodinRebote());
            ps.setBoolean(4, j.isComodinMatar());
            ps.setBoolean(5, j.isComodinInternet());
            ps.setBoolean(6, j.isComodinAliarse());
            ps.setBoolean(7, j.isComodinCambio());
            ps.setInt(8,     j.getId());
            ps.executeUpdate();
        }
    }

    public List<Jugador> obtenerPorPartida(int partidaId) throws SQLException {
        String sql = "SELECT * FROM jugadores WHERE partida_id=? ORDER BY posicion_turno";
        List<Jugador> lista = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, partidaId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    private Jugador mapear(ResultSet rs) throws SQLException {
        Jugador j = new Jugador();
        j.setId(rs.getInt("id"));
        j.setPartidaId(rs.getInt("partida_id"));
        j.setNombre(rs.getString("nombre"));
        j.setVidas(rs.getInt("vidas"));
        j.setEliminado(rs.getBoolean("eliminado"));
        j.setComodinRebote(rs.getInt("comodin_rebote"));
        j.setComodinMatar(rs.getBoolean("comodin_matar"));
        j.setComodinInternet(rs.getBoolean("comodin_internet"));
        j.setComodinAliarse(rs.getBoolean("comodin_aliarse"));
        j.setComodinCambio(rs.getBoolean("comodin_cambio"));
        j.setPosicionTurno(rs.getInt("posicion_turno"));
        return j;
    }
}
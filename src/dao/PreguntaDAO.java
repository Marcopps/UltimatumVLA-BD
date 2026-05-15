package dao;

import db.ConexionDB;
import modelo.Opcion;
import modelo.Pregunta;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PreguntaDAO {

    private final Connection conn;

    public PreguntaDAO() throws SQLException {
        this.conn = ConexionDB.getInstance().getConexion();
    }

    public List<Pregunta> obtenerPreguntasAleatorias(int cantidad, String categoria) throws SQLException {
        String sql = "SELECT id, pregunta, categoria, dificultad FROM preguntas WHERE activa = 1";
        if (categoria != null) sql += " AND categoria = ?";
        sql += " ORDER BY RAND() LIMIT ?";

        List<Pregunta> lista = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            int idx = 1;
            if (categoria != null) ps.setString(idx++, categoria);
            ps.setInt(idx, cantidad);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Pregunta p = mapearPregunta(rs);
                p.setOpciones(obtenerOpcionesDe(p.getId()));
                lista.add(p);
            }
        }
        return lista;
    }

    public Pregunta obtenerPreguntaAleatoria(List<Integer> excluirIds) throws SQLException {
        String placeholders = excluirIds.isEmpty() ? "0"
                : String.join(",", Collections.nCopies(excluirIds.size(), "?"));
        String sql = "SELECT id, pregunta, categoria, dificultad FROM preguntas "
                   + "WHERE activa = 1 AND id NOT IN (" + placeholders + ") "
                   + "ORDER BY RAND() LIMIT 1";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < excluirIds.size(); i++) {
                ps.setInt(i + 1, excluirIds.get(i));
            }
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Pregunta p = mapearPregunta(rs);
                p.setOpciones(obtenerOpcionesDe(p.getId()));
                return p;
            }
        }
        return null;
    }

    private List<Opcion> obtenerOpcionesDe(int preguntaId) throws SQLException {
        String sql = "SELECT id, pregunta_id, opcion, es_correcta FROM opciones WHERE pregunta_id = ?";
        List<Opcion> opciones = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, preguntaId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                opciones.add(new Opcion(
                        rs.getInt("id"),
                        rs.getInt("pregunta_id"),
                        rs.getString("opcion"),
                        rs.getBoolean("es_correcta")));
            }
        }
        Collections.shuffle(opciones);
        return opciones;
    }

    private Pregunta mapearPregunta(ResultSet rs) throws SQLException {
        return new Pregunta(
                rs.getInt("id"),
                rs.getString("pregunta"),
                Pregunta.Categoria.valueOf(rs.getString("categoria")),
                Pregunta.Dificultad.valueOf(rs.getString("dificultad")));
    }
}
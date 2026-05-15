package modelo;

import java.util.List;

/**
 * Representa una pregunta del juego Ultimátum VLA.
 */
public class Pregunta {

    public enum Categoria { cultura_general, cine, musica, datos_curiosos }
    public enum Dificultad { facil, media, dificil }

    private int       id;
    private String    pregunta;
    private Categoria categoria;
    private Dificultad dificultad;
    private List<Opcion> opciones;

    // ── Constructores ────────────────────────────────────────────────────────
    public Pregunta() {}

    public Pregunta(int id, String pregunta, Categoria categoria, Dificultad dificultad) {
        this.id         = id;
        this.pregunta   = pregunta;
        this.categoria  = categoria;
        this.dificultad = dificultad;
    }

    // ── Getters / Setters ────────────────────────────────────────────────────
    public int        getId()          { return id; }
    public void       setId(int id)    { this.id = id; }

    public String     getPregunta()              { return pregunta; }
    public void       setPregunta(String p)      { this.pregunta = p; }

    public Categoria  getCategoria()             { return categoria; }
    public void       setCategoria(Categoria c)  { this.categoria = c; }

    public Dificultad getDificultad()              { return dificultad; }
    public void       setDificultad(Dificultad d)  { this.dificultad = d; }

    public List<Opcion> getOpciones()                  { return opciones; }
    public void         setOpciones(List<Opcion> ops)  { this.opciones = ops; }

    /** Devuelve el texto de la opción correcta, o null si no hay opciones cargadas. */
    public String getRespuestaCorrecta() {
        if (opciones == null) return null;
        return opciones.stream()
                .filter(Opcion::isEsCorrecta)
                .map(Opcion::getOpcion)
                .findFirst()
                .orElse(null);
    }

    @Override
    public String toString() {
        return "[" + categoria + "] " + pregunta;
    }
}
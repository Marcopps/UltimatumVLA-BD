package modelo;

// ════════════════════════════════════════════════════════
//  Opcion.java  – una respuesta posible de una pregunta
// ════════════════════════════════════════════════════════
public class Opcion {
    private int     id;
    private int     preguntaId;
    private String  opcion;
    private boolean esCorrecta;

    public Opcion() {}
    public Opcion(int id, int preguntaId, String opcion, boolean esCorrecta) {
        this.id          = id;
        this.preguntaId  = preguntaId;
        this.opcion      = opcion;
        this.esCorrecta  = esCorrecta;
    }

    public int     getId()                   { return id; }
    public void    setId(int id)             { this.id = id; }
    public int     getPreguntaId()           { return preguntaId; }
    public void    setPreguntaId(int pid)    { this.preguntaId = pid; }
    public String  getOpcion()              { return opcion; }
    public void    setOpcion(String o)      { this.opcion = o; }
    public boolean isEsCorrecta()           { return esCorrecta; }
    public void    setEsCorrecta(boolean b) { this.esCorrecta = b; }

    @Override public String toString() { return opcion + (esCorrecta ? " ✔" : ""); }
}
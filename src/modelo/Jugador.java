package modelo;


public class Jugador {

    private int     id;
    private int     partidaId;
    private String  nombre;
    private int     vidas;
    private boolean eliminado;

    // ── Comodines ────────────────────────────────────────────────────────────
    private int     comodinRebote;      // cuántos rebotes quedan en la pregunta actual
    private boolean comodinMatar;
    private boolean comodinInternet;
    private boolean comodinAliarse;
    private boolean comodinCambio;

    private int     posicionTurno;
    private int     preguntasRespondidas; // conteo local (máx 5)

    // ── Constructores ────────────────────────────────────────────────────────
    public Jugador() {}

    public Jugador(String nombre, int posicionTurno) {
        this.nombre           = nombre;
        this.posicionTurno    = posicionTurno;
        this.vidas            = 2;
        this.eliminado        = false;
        this.comodinRebote    = 3;
        this.comodinMatar     = true;
        this.comodinInternet  = true;
        this.comodinAliarse   = true;
        this.comodinCambio    = true;
        this.preguntasRespondidas = 0;
    }

    // ── Lógica de juego ──────────────────────────────────────────────────────

    /** Quita una vida. Si llega a 0, el jugador es eliminado. */
    public void perderVida() {
        if (vidas > 0) vidas--;
        if (vidas == 0) eliminado = true;
    }

    /** @return true si el jugador todavía está en el juego */
    public boolean estaVivo()        { return !eliminado; }

    /** Indica si ya alcanzó el límite de 5 preguntas */
    public boolean termino()         { return preguntasRespondidas >= 5; }

    public void incrementarPreguntas() { preguntasRespondidas++; }

    // ── Comodines ────────────────────────────────────────────────────────────

    public boolean usarRebote() {
        if (comodinRebote > 0) { comodinRebote--; return true; }
        return false;
    }

    public void resetRebotesPorPregunta() { comodinRebote = 3; }

    public boolean usarMatar() {
        if (comodinMatar) { comodinMatar = false; return true; }
        return false;
    }

    public boolean usarInternet() {
        if (comodinInternet) { comodinInternet = false; return true; }
        return false;
    }

    public boolean usarAliarse() {
        if (comodinAliarse) { comodinAliarse = false; return true; }
        return false;
    }

    public boolean usarCambio() {
        if (comodinCambio) { comodinCambio = false; return true; }
        return false;
    }

    public int     getId()                         { return id; }
    public void    setId(int id)                   { this.id = id; }
    public int     getPartidaId()                  { return partidaId; }
    public void    setPartidaId(int pid)           { this.partidaId = pid; }
    public String  getNombre()                     { return nombre; }
    public void    setNombre(String n)             { this.nombre = n; }
    public int     getVidas()                      { return vidas; }
    public void    setVidas(int v)                 { this.vidas = v; }
    public boolean isEliminado()                   { return eliminado; }
    public void    setEliminado(boolean e)         { this.eliminado = e; }
    public int     getComodinRebote()              { return comodinRebote; }
    public void    setComodinRebote(int r)         { this.comodinRebote = r; }
    public boolean isComodinMatar()                { return comodinMatar; }
    public void    setComodinMatar(boolean m)      { this.comodinMatar = m; }
    public boolean isComodinInternet()             { return comodinInternet; }
    public void    setComodinInternet(boolean i)   { this.comodinInternet = i; }
    public boolean isComodinAliarse()              { return comodinAliarse; }
    public void    setComodinAliarse(boolean a)    { this.comodinAliarse = a; }
    public boolean isComodinCambio()               { return comodinCambio; }
    public void    setComodinCambio(boolean c)     { this.comodinCambio = c; }
    public int     getPosicionTurno()              { return posicionTurno; }
    public void    setPosicionTurno(int p)         { this.posicionTurno = p; }
    public int     getPreguntasRespondidas()       { return preguntasRespondidas; }
    public void    setPreguntasRespondidas(int pr) { this.preguntasRespondidas = pr; }

    @Override
    public String toString() {
        return nombre + " | Vidas: " + vidas + " | " + (eliminado ? "ELIMINADO" : "EN JUEGO");
    }
}
package juego;

import dao.JugadorDAO;
import dao.PartidaDAO;
import dao.PreguntaDAO;
import db.ConexionDB;
import modelo.Jugador;
import modelo.Opcion;
import modelo.Pregunta;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * ControladorJuego  –  lógica central del Ultimátum VLA.
 *
 * FLUJO BÁSICO:
 *   1. Registrar jugadores (2-7)
 *   2. Turno en ronda → mostrar pregunta → esperar respuesta (10 s)
 *   3. Evaluar comodines si el jugador los activa
 *   4. Quitar vida si falla / tiempo agotado
 *   5. Eliminar cuando vidas = 0
 *   6. Terminar cuando queda 1 jugador
 */
public class ControladorJuego {

    private static final int MAX_JUGADORES   = 7;
    private static final int TIEMPO_RESPUESTA = 10; // segundos
    private static final int MAX_PREGUNTAS   = 5;   // por jugador

    private final PreguntaDAO preguntaDAO;
    private final JugadorDAO  jugadorDAO;
    private final PartidaDAO  partidaDAO;
    private final Scanner     scanner = new Scanner(System.in);

    private int          partidaId;
    private List<Jugador> jugadores;
    private List<Integer> preguntasUsadas = new ArrayList<>();
    private int           numeroRonda     = 0;

    // ── Constructor ──────────────────────────────────────────────────────────
    public ControladorJuego() throws SQLException {
        this.preguntaDAO = new PreguntaDAO();
        this.jugadorDAO  = new JugadorDAO();
        this.partidaDAO  = new PartidaDAO();
    }

    // ── Inicio ───────────────────────────────────────────────────────────────
    public void iniciar() throws SQLException {
        System.out.println("=== ULTIMÁTUM VLA ===");
        System.out.println("¿Cuántos jugadores? (2-" + MAX_JUGADORES + ")");
        int numJugadores = leerEntero(2, MAX_JUGADORES);

        // Crear partida en BD
        partidaId = partidaDAO.nuevaPartida();
        jugadores = new ArrayList<>();

        // Registrar jugadores
        for (int i = 1; i <= numJugadores; i++) {
            System.out.print("Nombre del jugador " + i + ": ");
            String nombre = scanner.nextLine().trim();
            Jugador j = new Jugador(nombre, i);
            j.setPartidaId(partidaId);
            jugadorDAO.insertar(j);
            jugadores.add(j);
        }

        System.out.println("\n¡Que empiece el juego!\n");
        bucleDeJuego();
    }

    // ── Bucle principal ──────────────────────────────────────────────────────
    private void bucleDeJuego() throws SQLException {
        while (jugadoresVivos() > 1) {
            for (int i = 0; i < jugadores.size(); i++) {
                Jugador actual = jugadores.get(i);
                if (!actual.estaVivo() || actual.termino()) continue;

                numeroRonda++;
                System.out.println("\n─────────────────────────────");
                System.out.println("Turno de: " + actual.getNombre()
                        + " [Vidas: " + actual.getVidas() + "]");
                System.out.println("Comodines disponibles: " + resumenComodines(actual));

                Pregunta pregunta = preguntaDAO.obtenerPreguntaAleatoria(preguntasUsadas);
                if (pregunta == null) {
                    System.out.println("No hay más preguntas disponibles.");
                    break;
                }
                preguntasUsadas.add(pregunta.getId());
                actual.incrementarPreguntas();

                // Preguntar si quiere usar comodín ANTES de ver la pregunta
                String comodinElegido = elegirComodin(actual);

                // Manejar comodín especial antes de mostrar pregunta
                boolean cambio = false;
                if ("cambio".equals(comodinElegido)) {
                    System.out.println("→ Cambio de pregunta activado.");
                    pregunta = preguntaDAO.obtenerPreguntaAleatoria(preguntasUsadas);
                    if (pregunta != null) preguntasUsadas.add(pregunta.getId());
                    cambio = true;
                }

                // Mostrar pregunta
                mostrarPregunta(pregunta);

                // Rebote: puede rebotar hasta 3 veces
                int rebotadaA = 0;
                if ("rebote".equals(comodinElegido)) {
                    Jugador destino = elegirRebote(actual);
                    if (destino != null) {
                        rebotadaA = destino.getId();
                        System.out.println("→ Pregunta rebotada a " + destino.getNombre());
                        procesarRespuesta(destino, pregunta, TIEMPO_RESPUESTA, "rebote", rebotadaA);
                        jugadorDAO.actualizar(destino);
                        verificarEliminacion(destino);
                        guardarRonda(actual.getId(), pregunta.getId(), null, true, 0, "rebote", rebotadaA);
                        jugadorDAO.actualizar(actual);
                        continue;
                    }
                }

                // Aliarse: responden dos jugadores
                if ("aliarse".equals(comodinElegido)) {
                    Jugador aliado = elegirAliado(actual);
                    if (aliado != null) {
                        System.out.println("→ Aliado: " + aliado.getNombre() + " responde primero.");
                        boolean okAliado = procesarRespuesta(aliado, pregunta, TIEMPO_RESPUESTA, "aliarse", 0);
                        if (!okAliado) {
                            System.out.println("El aliado falló. Ahora tú respondes.");
                            boolean okActual = procesarRespuesta(actual, pregunta, TIEMPO_RESPUESTA, "aliarse", 0);
                            jugadorDAO.actualizar(actual);
                            verificarEliminacion(actual);
                        }
                        jugadorDAO.actualizar(aliado);
                        verificarEliminacion(aliado);
                        continue;
                    }
                }

                // Internet: 10 segundos con teléfono
                if ("internet".equals(comodinElegido)) {
                    System.out.println("→ INTERNET activado. Tienes 10 s con tu teléfono.");
                    System.out.println("   (Presiona ENTER cuando tengas el teléfono en mano para iniciar.)");
                    scanner.nextLine();
                }

                // Matar o Morir
                if ("matar".equals(comodinElegido)) {
                    System.out.println("→ MATAR O MORIR activado.");
                    System.out.println("   Si fallas, tú mismo pierdes una VIDA EXTRA.");
                }

                // Respuesta normal
                boolean correcto = procesarRespuesta(actual, pregunta, TIEMPO_RESPUESTA, comodinElegido, rebotadaA);

                // Penalización extra en "matar"
                if ("matar".equals(comodinElegido) && !correcto) {
                    System.out.println("¡Perdiste vida extra por Matar o Morir!");
                    actual.perderVida();
                }

                jugadorDAO.actualizar(actual);
                verificarEliminacion(actual);

                if (jugadoresVivos() <= 1) break;
            }
        }

        // Fin del juego
        Jugador ganador = jugadores.stream().filter(Jugador::estaVivo).findFirst().orElse(null);
        if (ganador != null) {
            System.out.println("\n🏆 ¡" + ganador.getNombre() + " es el GANADOR del Ultimátum VLA!");
            partidaDAO.terminarPartida(partidaId, ganador.getId());
        } else {
            System.out.println("\nEl juego terminó sin ganador.");
        }
        ConexionDB.getInstance().cerrar();
    }

    // ── Mostrar pregunta ─────────────────────────────────────────────────────
    private void mostrarPregunta(Pregunta p) {
        System.out.println("\n[" + p.getCategoria() + "] " + p.getPregunta());
        List<Opcion> opts = p.getOpciones();
        char letra = 'A';
        for (Opcion o : opts) {
            System.out.println("  " + letra++ + ") " + o.getOpcion());
        }
    }

    // ── Procesar respuesta con temporizador ──────────────────────────────────
    private boolean procesarRespuesta(Jugador jugador, Pregunta pregunta,
                                      int segundos, String comodin, int rebotadaA) throws SQLException {
        System.out.print("\n" + jugador.getNombre() + " responde (A/B/C/D) → ");

        AtomicBoolean tiempoAgotado = new AtomicBoolean(false);
        long[] tiempoInicio = {System.currentTimeMillis()};

        // Temporizador
        Timer timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override public void run() {
                tiempoAgotado.set(true);
                System.out.println("\n⏰ ¡Tiempo agotado! " + jugador.getNombre() + " pierde una vida.");
            }
        }, segundos * 1000L);

        String respuesta = "";
        try {
            if (System.in.available() >= 0) {
                respuesta = scanner.nextLine().trim().toUpperCase();
            }
        } catch (Exception ignored) {}
        timer.cancel();

        int tiempoUsado = (int) ((System.currentTimeMillis() - tiempoInicio[0]) / 1000);

        if (tiempoAgotado.get() || respuesta.isEmpty()) {
            jugador.perderVida();
            guardarRonda(jugador.getId(), pregunta.getId(), null, false, segundos, comodin, rebotadaA);
            return false;
        }

        // Validar respuesta
        List<Opcion> opts = pregunta.getOpciones();
        int indice = respuesta.charAt(0) - 'A';
        boolean correcto = false;
        String respuestaDada = respuesta;

        if (indice >= 0 && indice < opts.size()) {
            correcto = opts.get(indice).isEsCorrecta();
            respuestaDada = opts.get(indice).getOpcion();
        }

        if (correcto) {
            System.out.println("✅ ¡Correcto!");
        } else {
            System.out.println("❌ Incorrecto. Respuesta: " + pregunta.getRespuestaCorrecta());
            jugador.perderVida();
        }

        guardarRonda(jugador.getId(), pregunta.getId(), respuestaDada, correcto, tiempoUsado, comodin, rebotadaA);
        return correcto;
    }

    // ── Elegir comodín ───────────────────────────────────────────────────────
    private String elegirComodin(Jugador j) {
        System.out.println("¿Usar comodín? (0=No, 1=Rebote, 2=Matar/Morir, 3=Internet, 4=Aliarse, 5=Cambio)");
        int op = leerEntero(0, 5);
        switch (op) {
            case 1: if (j.usarRebote())   return "rebote";   break;
            case 2: if (j.usarMatar())    return "matar";    break;
            case 3: if (j.usarInternet()) return "internet"; break;
            case 4: if (j.usarAliarse())  return "aliarse";  break;
            case 5: if (j.usarCambio())   return "cambio";   break;
        }
        if (op != 0) System.out.println("Comodín no disponible.");
        return "ninguno";
    }

    private Jugador elegirRebote(Jugador actual) {
        List<Jugador> candidatos = jugadores.stream()
                .filter(j -> j.estaVivo() && j.getId() != actual.getId())
                .collect(java.util.stream.Collectors.toList());
        if (candidatos.isEmpty()) return null;
        System.out.println("Rebotar a:");
        for (int i = 0; i < candidatos.size(); i++)
            System.out.println("  " + (i+1) + ") " + candidatos.get(i).getNombre());
        int op = leerEntero(1, candidatos.size());
        return candidatos.get(op - 1);
    }

    private Jugador elegirAliado(Jugador actual) {
        return elegirRebote(actual); // misma lógica de selección
    }

    // ── Helpers ──────────────────────────────────────────────────────────────
    private long jugadoresVivos() {
        return jugadores.stream().filter(Jugador::estaVivo).count();
    }

    private void verificarEliminacion(Jugador j) {
        if (!j.estaVivo())
            System.out.println("💀 " + j.getNombre() + " ha sido ELIMINADO.");
    }

    private String resumenComodines(Jugador j) {
        return String.format("Rebote(×%d) %s %s %s %s",
                j.getComodinRebote(),
                j.isComodinMatar()    ? "[Matar]"    : "",
                j.isComodinInternet() ? "[Internet]" : "",
                j.isComodinAliarse()  ? "[Aliarse]"  : "",
                j.isComodinCambio()   ? "[Cambio]"   : "");
    }

    private void guardarRonda(int jugadorId, int preguntaId,
                               String respuesta, boolean correcto,
                               int tiempo, String comodin, int rebotadaA) throws SQLException {
        partidaDAO.registrarRonda(partidaId, jugadorId, preguntaId,
                numeroRonda, respuesta, correcto, tiempo, comodin, rebotadaA);
    }

    private int leerEntero(int min, int max) {
        while (true) {
            try {
                int v = Integer.parseInt(scanner.nextLine().trim());
                if (v >= min && v <= max) return v;
            } catch (NumberFormatException ignored) {}
            System.out.print("Ingresa un número entre " + min + " y " + max + ": ");
        }
    }

    // ── Main ─────────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        try {
            new ControladorJuego().iniciar();
        } catch (SQLException e) {
            System.err.println("[ERROR BD] " + e.getMessage());
            e.printStackTrace();
        }
    }
}
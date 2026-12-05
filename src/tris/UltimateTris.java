// Ultimate Tris — Programmazione Orientata agli Oggetti e Laboratori, Udine, a.a. 2026-27
package tris;

import java.util.List;

import griglia.Griglia;   // vi servirà

/**
 * Una partita di Ultimate Tris: nove tris piccoli dentro un tris grande, 3 × 3.
 * Una casella si indica con quattro numeri da 0 a 2: rigaGrande e colonnaGrande dicono il tris
 * piccolo, riga e colonna la casella dentro il tris piccolo (dall'alto e da sinistra).
 *
 * Le regole:
 * 1. Comincia X; poi si gioca a turno. Si gioca in una casella vuota.
 * 2. La casella in cui si gioca manda l'altro nel tris piccolo nella stessa posizione: chi gioca
 *    nella casella (riga, colonna) di un tris piccolo manda l'avversario nel tris piccolo
 *    (riga, colonna) del tris grande. Alla prima mossa si gioca dove si vuole.
 * 3. Un tris piccolo lo vince chi ci fa tris per primo; da quel momento lì non si gioca più.
 *    Un tris piccolo pieno senza tris non lo vince nessuno.
 * 4. Se il tris piccolo dove si è mandati è già vinto o pieno, si gioca in qualunque tris piccolo
 *    non vinto e non pieno.
 * 5. Vince la partita chi vince tre tris piccoli in fila (riga, colonna o diagonale del tris grande):
 *    lì la partita finisce, e non si gioca più.
 *    Se non resta nessuna mossa possibile e nessuno ha vinto, la partita finisce pari.
 */
public class UltimateTris {
    // scrivete qui i campi che vi servono: le caselle in una Griglia (un tris piccolo è una
    // Griglia<Segno>, il tris grande una Griglia<Griglia<Segno>>), di chi è il turno, dove si è mandati

    public Griglia<Griglia<Segno>> grande;
    public Segno turnoCorrente;

    //Servono per ricordare dove deve giocare il prossimo giocatore.
    // per esempio se X gioca (1,1) nella casella (2,0), il giocatore O è obbligato a giocare nella casella (2,0) e bisogna ricordarselo
    private int prossimaRiga = -1;
    private int prossimaColonna = -1;


    /** Una partita nuova: tutte le caselle vuote, tocca a X, si gioca dove si vuole. */
    public UltimateTris() {
        grande = new Griglia<Griglia<Segno>>(3, 3);
        for (int r = 0; r < 3; r++){
            for (int c = 0; c < 3; c++){
                grande.metti(r, c, new Griglia<>(3, 3));            
            }
        }
        turnoCorrente = Segno.X;
    }

    /** Chi deve giocare adesso: X o O. */
    public Segno getTurno() {
        return turnoCorrente;
    }

    /** Il segno nella casella, o null se è vuota. Se uno dei numeri non è fra 0 e 2 lancia IllegalArgumentException. */
    public Segno get(int rigaGrande, int colonnaGrande, int riga, int colonna) {
        return grande.get(rigaGrande, colonnaGrande).get(riga, colonna);
    }

    /** Chi ha vinto il tris piccolo (rigaGrande, colonnaGrande), o null se non l'ha vinto nessuno. Se fuori, IllegalArgumentException. */
    public Segno getVincitore(int rigaGrande, int colonnaGrande) {
        return grande.get(rigaGrande, colonnaGrande).tris();
    }

    /** Chi ha vinto la partita, o null se non l'ha vinta nessuno (ancora, o perché è finita pari). */
    public Segno getVincitore() {
        Griglia<Segno> foglio = new Griglia<>(3, 3);

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                Segno vincitore = getVincitore(r, c);
                if (vincitore != null) {
                    foglio.metti(r, c, vincitore);
                }
            }
        }

        return foglio.tris();
    }

    private boolean inGioco(int r, int c) {//metodo che controlla se la casella piccola è finita o sta ancora giocando
        return getVincitore(r, c) == null && !grande.get(r, c).isPiena();
    }

    /** Vero se la partita è finita: qualcuno l'ha vinta, o non resta nessuna mossa possibile. */
    public boolean isFinita() {
        if (getVincitore() != null) {
            return true;
        }
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (inGioco(r, c)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Vero se chi ha il turno può giocare in quella casella, secondo le regole: i numeri fra 0 e 2,
     * la partita non finita, la casella vuota, il tris piccolo non vinto, e quello dove si è mandati
     * (o uno qualunque non vinto e non pieno, se quello dove si è mandati è vinto o pieno).
     */
    public boolean isValida(int rigaGrande, int colonnaGrande, int riga, int colonna) {
        // i numeri vanno controllati per primi
        if (!grande.isDentro(rigaGrande, colonnaGrande) || !grande.isDentro(riga, colonna)) {
            return false;
        }
        if (isFinita() || !inGioco(rigaGrande, colonnaGrande)) {
            return false;
        }
        if (!grande.get(rigaGrande, colonnaGrande).isVuota(riga, colonna)) {
            return false;
        }
        // si può giocare ovunque se è l'inizio o se la destinazione è chiusa
        if (prossimaRiga == -1 || !inGioco(prossimaRiga, prossimaColonna)) {
            return true;
        }
        return rigaGrande == prossimaRiga && colonnaGrande == prossimaColonna;
    }

    /**
     * Mette il segno di chi ha il turno nella casella, e passa il turno all'altro.
     * Se la mossa non è valida (isValida è falso) lancia IllegalArgumentException, e la partita non cambia.
     */
    public void gioca(int rigaGrande, int colonnaGrande, int riga, int colonna) {
        if (!isValida(rigaGrande, colonnaGrande, riga, colonna)) {
            throw new IllegalArgumentException("Mossa non valida");
        }
        grande.get(rigaGrande, colonnaGrande).metti(riga, colonna, turnoCorrente);
        prossimaRiga = riga;
        prossimaColonna = colonna;
        if (turnoCorrente == Segno.X) {
            turnoCorrente = Segno.O;
        } else {
            turnoCorrente = Segno.X;
        }
    }
}

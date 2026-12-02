package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.Test;

/** Мини bounded model checker: гүн 0..5, эхний бохь {0,1,3}, 4 event. */
class ExplorerTest {

    private static final String[] EVENTS = {"insertCoin", "ejectCoin", "turnCrank", "refill(2)"};
    private static final int[] STARTS = {0, 1, 3};
    private static final int MAX_DEPTH = 5;

    private static void apply(GumballMachine m, int e) {
        switch (e) {
            case 0: m.insertCoin(); break;
            case 1: m.ejectCoin(); break;
            case 2: m.turnCrank(); break;
            case 3: m.refill(2); break;
            default: throw new IllegalStateException();
        }
    }

    /** Зөрчигдсөн инвариантын нэрийг буцаана, зөрчилгүй бол null. */
    private static String violated(GumballMachine m) {
        if (!(m.getGumballs() >= 0)) return "I1 (gumballs >= 0)";
        if ((m.getState() == State.SOLD_OUT) != (m.getGumballs() == 0)) return "I2 (SOLD_OUT <=> gumballs == 0)";
        if (m.hasCoin() != (m.getState() == State.READY)) return "I3 (hasCoin <=> READY)";
        return null;
    }

    private static String describe(int[] seq) {
        if (seq.length == 0) return "[]";
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < seq.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(EVENTS[seq[i]]);
        }
        return sb.append("]").toString();
    }

    @Test
    void boundedModelCheck() {
        long total = 0;
        long bad = 0;
        String shortest = null;

        for (int depth = 0; depth <= MAX_DEPTH; depth++) {       // гүнийг өсгөж хайна
            long checked = 0;
            long badAtDepth = 0;
            long combos = 1;
            for (int i = 0; i < depth; i++) combos *= EVENTS.length;

            for (int start : STARTS) {
                for (long code = 0; code < combos; code++) {
                    int[] seq = new int[depth];
                    long c = code;
                    for (int i = depth - 1; i >= 0; i--) {
                        seq[i] = (int) (c % EVENTS.length);
                        c /= EVENTS.length;
                    }
                    GumballMachine m = new GumballMachine(start);
                    for (int e : seq) apply(m, e);
                    total++;
                    checked++;
                    String v = violated(m);
                    if (v != null) {
                        bad++;
                        badAtDepth++;
                        if (shortest == null) {                   // эхний олдсон = хамгийн богино
                            shortest = "эхний бохь=" + start + ", дараалал=" + describe(seq)
                                    + ", зөрчсөн инвариант=" + v
                                    + ", төлөв=" + m.getState() + ", hasCoin=" + m.hasCoin()
                                    + ", gumballs=" + m.getGumballs();
                        }
                    }
                }
            }
            System.out.println("гүн " + depth + ": шалгасан=" + checked + ", зөрчилтэй=" + badAtDepth);
        }

        System.out.println("==== ДҮН ====");
        System.out.println("Шалгасан нийт дараалал (хоосонтой) = " + total);
        System.out.println("Хоосон дарааллыг хасвал = " + (total - STARTS.length));
        System.out.println("Зөрчилтэй дарааллын тоо = " + bad);
        System.out.println(shortest == null
                ? "Гүн " + MAX_DEPTH + " хүртэл зөрчилгүй"
                : "ХАМГИЙН БОГИНО СӨРӨГ ЖИШЭЭ: " + shortest);

        assertEquals(0, bad, "Инвариант зөрчигдсөн. Хамгийн богино сөрөг жишээ: " + shortest);
    }
}

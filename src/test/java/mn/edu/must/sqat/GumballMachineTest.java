package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.Test;

/** Шилжилт бүрд НЭГ тест. Нэр: шилжилтийн дугаар_эх төлөв_event_очих төлөв. */
class GumballMachineTest {

    private static void check(GumballMachine m, State state, int gumballs, int dispensed) {
        assertEquals(state, m.getState());
        assertEquals(gumballs, m.getGumballs());
        assertEquals(dispensed, m.getDispensed());
    }

    // ---------- Эхлэл (2) ----------
    @Test void init1_new_positive_goesIdle() {
        check(new GumballMachine(3), State.IDLE, 3, 0);
    }
    @Test void init2_new_zero_goesSoldOut() {
        check(new GumballMachine(0), State.SOLD_OUT, 0, 0);
    }

    // ---------- IDLE (4) ----------
    @Test void t01_idle_insertCoin_goesReady() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.insertCoin());
        check(m, State.READY, 3, 0);
    }
    @Test void t02_idle_ejectCoin_ignoredStaysIdle() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.ejectCoin());
        check(m, State.IDLE, 3, 0);
    }
    @Test void t03_idle_turnCrank_ignoredStaysIdle() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.turnCrank());
        check(m, State.IDLE, 3, 0);
    }
    @Test void t04_idle_refill_staysIdle() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.refill(2));
        check(m, State.IDLE, 5, 0);
    }

    // ---------- READY (5) ----------
    @Test void t05_ready_insertCoin_ignoredStaysReady() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();
        assertFalse(m.insertCoin());
        check(m, State.READY, 3, 0);
    }
    @Test void t06_ready_ejectCoin_goesIdle() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();
        assertTrue(m.ejectCoin());
        check(m, State.IDLE, 3, 0);
    }
    @Test void t07_ready_turnCrank_moreThanOne_goesIdle() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();
        assertTrue(m.turnCrank());
        check(m, State.IDLE, 2, 1);
    }
    @Test void t08_ready_turnCrank_lastGumball_goesSoldOut() {
        GumballMachine m = new GumballMachine(1);
        m.insertCoin();
        assertTrue(m.turnCrank());
        check(m, State.SOLD_OUT, 0, 1);
    }
    @Test void t09_ready_refill_staysReady() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();
        assertTrue(m.refill(2));
        check(m, State.READY, 5, 0);
    }

    // ---------- SOLD_OUT (4) ----------
    @Test void t10_soldOut_insertCoin_ignoredStaysSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.insertCoin());
        check(m, State.SOLD_OUT, 0, 0);
    }
    @Test void t11_soldOut_ejectCoin_ignoredStaysSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.ejectCoin());
        check(m, State.SOLD_OUT, 0, 0);
    }
    @Test void t12_soldOut_turnCrank_ignoredStaysSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.turnCrank());
        check(m, State.SOLD_OUT, 0, 0);
    }
    @Test void t13_soldOut_refill_goesIdle() {
        GumballMachine m = new GumballMachine(0);
        assertTrue(m.refill(2));
        check(m, State.IDLE, 2, 0);
    }

    // ---------- Тэмдэглэл: refill(n <= 0) ----------
    @Test void note_refill_nonPositive_rejected() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.refill(0));
        assertFalse(m.refill(-1));
        check(m, State.SOLD_OUT, 0, 0);
    }

    @Test
    void regression_insertCoin_turnCrank_lastGumball_clearsCoin() {
        GumballMachine m = new GumballMachine(1);
        m.insertCoin();
        m.turnCrank();
        assertEquals(State.SOLD_OUT, m.getState());
        assertFalse(m.hasCoin());   // I3
    }
}

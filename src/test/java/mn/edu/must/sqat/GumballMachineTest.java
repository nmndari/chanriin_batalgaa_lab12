package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GumballMachineTest {

    @Test
    void constructor_withPositiveGumballs_startsIdle() {
        GumballMachine machine = new GumballMachine(3);

        assertAll(
                () -> assertEquals(GumballMachine.State.IDLE, machine.getState()),
                () -> assertFalse(machine.hasCoin()),
                () -> assertEquals(3, machine.getGumballs()),
                () -> assertEquals(0, machine.getDispensed())
        );
    }

    @Test
    void constructor_withZeroGumballs_startsSoldOut() {
        GumballMachine machine = new GumballMachine(0);

        assertAll(
                () -> assertEquals(GumballMachine.State.SOLD_OUT, machine.getState()),
                () -> assertFalse(machine.hasCoin()),
                () -> assertEquals(0, machine.getGumballs()),
                () -> assertEquals(0, machine.getDispensed())
        );
    }

    @Test
    void idle_insertCoin_movesToReady() {
        GumballMachine machine = new GumballMachine(3);

        boolean accepted = machine.insertCoin();

        assertAll(
                () -> assertTrue(accepted),
                () -> assertEquals(GumballMachine.State.READY, machine.getState()),
                () -> assertTrue(machine.hasCoin()),
                () -> assertEquals(3, machine.getGumballs()),
                () -> assertEquals(0, machine.getDispensed())
        );
    }

    @Test
    void idle_ejectCoin_isIgnored() {
        GumballMachine machine = new GumballMachine(3);

        boolean ejected = machine.ejectCoin();

        assertAll(
                () -> assertFalse(ejected),
                () -> assertEquals(GumballMachine.State.IDLE, machine.getState()),
                () -> assertFalse(machine.hasCoin()),
                () -> assertEquals(3, machine.getGumballs()),
                () -> assertEquals(0, machine.getDispensed())
        );
    }

    @Test
    void idle_turnCrank_isIgnored() {
        GumballMachine machine = new GumballMachine(3);

        boolean dispensed = machine.turnCrank();

        assertAll(
                () -> assertFalse(dispensed),
                () -> assertEquals(GumballMachine.State.IDLE, machine.getState()),
                () -> assertFalse(machine.hasCoin()),
                () -> assertEquals(3, machine.getGumballs()),
                () -> assertEquals(0, machine.getDispensed())
        );
    }

    @Test
    void idle_refill_addsGumballsAndStaysIdle() {
        GumballMachine machine = new GumballMachine(3);

        boolean refilled = machine.refill(2);

        assertAll(
                () -> assertTrue(refilled),
                () -> assertEquals(GumballMachine.State.IDLE, machine.getState()),
                () -> assertFalse(machine.hasCoin()),
                () -> assertEquals(5, machine.getGumballs()),
                () -> assertEquals(0, machine.getDispensed())
        );
    }

    @Test
    void ready_insertCoin_returnsExtraCoin() {
        GumballMachine machine = new GumballMachine(3);
        assertTrue(machine.insertCoin());

        boolean accepted = machine.insertCoin();

        assertAll(
                () -> assertFalse(accepted),
                () -> assertEquals(GumballMachine.State.READY, machine.getState()),
                () -> assertTrue(machine.hasCoin()),
                () -> assertEquals(3, machine.getGumballs()),
                () -> assertEquals(0, machine.getDispensed())
        );
    }

    @Test
    void ready_ejectCoin_returnsCoinAndMovesToIdle() {
        GumballMachine machine = new GumballMachine(3);
        assertTrue(machine.insertCoin());

        boolean ejected = machine.ejectCoin();

        assertAll(
                () -> assertTrue(ejected),
                () -> assertEquals(GumballMachine.State.IDLE, machine.getState()),
                () -> assertFalse(machine.hasCoin()),
                () -> assertEquals(3, machine.getGumballs()),
                () -> assertEquals(0, machine.getDispensed())
        );
    }

    @Test
    void ready_turnCrank_withMoreThanOneGumball_movesToIdle() {
        GumballMachine machine = new GumballMachine(2);
        assertTrue(machine.insertCoin());

        boolean dispensed = machine.turnCrank();

        assertAll(
                () -> assertTrue(dispensed),
                () -> assertEquals(GumballMachine.State.IDLE, machine.getState()),
                () -> assertFalse(machine.hasCoin()),
                () -> assertEquals(1, machine.getGumballs()),
                () -> assertEquals(1, machine.getDispensed())
        );
    }

    @Test
    void ready_turnCrank_withOneGumball_movesToSoldOut() {
        GumballMachine machine = new GumballMachine(1);
        assertTrue(machine.insertCoin());

        boolean dispensed = machine.turnCrank();

        assertAll(
                () -> assertTrue(dispensed),
                () -> assertEquals(GumballMachine.State.SOLD_OUT, machine.getState()),
                () -> assertFalse(machine.hasCoin()),
                () -> assertEquals(0, machine.getGumballs()),
                () -> assertEquals(1, machine.getDispensed())
        );
    }

    @Test
    void ready_refill_addsGumballsAndStaysReady() {
        GumballMachine machine = new GumballMachine(3);
        assertTrue(machine.insertCoin());

        boolean refilled = machine.refill(2);

        assertAll(
                () -> assertTrue(refilled),
                () -> assertEquals(GumballMachine.State.READY, machine.getState()),
                () -> assertTrue(machine.hasCoin()),
                () -> assertEquals(5, machine.getGumballs()),
                () -> assertEquals(0, machine.getDispensed())
        );
    }

    @Test
    void soldOut_insertCoin_returnsCoinAndStaysSoldOut() {
        GumballMachine machine = new GumballMachine(0);

        boolean accepted = machine.insertCoin();

        assertAll(
                () -> assertFalse(accepted),
                () -> assertEquals(GumballMachine.State.SOLD_OUT, machine.getState()),
                () -> assertFalse(machine.hasCoin()),
                () -> assertEquals(0, machine.getGumballs()),
                () -> assertEquals(0, machine.getDispensed())
        );
    }

    @Test
    void soldOut_ejectCoin_isIgnored() {
        GumballMachine machine = new GumballMachine(0);

        boolean ejected = machine.ejectCoin();

        assertAll(
                () -> assertFalse(ejected),
                () -> assertEquals(GumballMachine.State.SOLD_OUT, machine.getState()),
                () -> assertFalse(machine.hasCoin()),
                () -> assertEquals(0, machine.getGumballs()),
                () -> assertEquals(0, machine.getDispensed())
        );
    }

    @Test
    void soldOut_turnCrank_isIgnored() {
        GumballMachine machine = new GumballMachine(0);

        boolean dispensed = machine.turnCrank();

        assertAll(
                () -> assertFalse(dispensed),
                () -> assertEquals(GumballMachine.State.SOLD_OUT, machine.getState()),
                () -> assertFalse(machine.hasCoin()),
                () -> assertEquals(0, machine.getGumballs()),
                () -> assertEquals(0, machine.getDispensed())
        );
    }

    @Test
    void soldOut_refill_addsGumballsAndMovesToIdle() {
        GumballMachine machine = new GumballMachine(0);

        boolean refilled = machine.refill(2);

        assertAll(
                () -> assertTrue(refilled),
                () -> assertEquals(GumballMachine.State.IDLE, machine.getState()),
                () -> assertFalse(machine.hasCoin()),
                () -> assertEquals(2, machine.getGumballs()),
                () -> assertEquals(0, machine.getDispensed())
        );
    }

    @Test
    void lastGumballTurn_clearsCoinFlagAndMovesToSoldOut() {
        GumballMachine machine = new GumballMachine(1);
        assertTrue(machine.insertCoin());

        boolean dispensed = machine.turnCrank();

        assertAll(
                () -> assertTrue(dispensed),
                () -> assertEquals(GumballMachine.State.SOLD_OUT, machine.getState()),
                () -> assertFalse(machine.hasCoin()),
                () -> assertEquals(0, machine.getGumballs()),
                () -> assertEquals(1, machine.getDispensed())
        );
    }
}

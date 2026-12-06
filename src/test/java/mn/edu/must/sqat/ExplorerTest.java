package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExplorerTest {

    private static final int MAX_DEPTH = 5;
    private static final int[] INITIAL_GUMBALLS = {0, 1, 3};
    private static final List<Event> EVENTS = List.of(
            Event.INSERT_COIN,
            Event.EJECT_COIN,
            Event.TURN_CRANK,
            Event.REFILL_TWO
    );

    @Test
    void exploresAllSequencesUpToDepthFiveAndChecksInvariants() {
        SearchResult result = new SearchResult();

        for (int depth = 0; depth <= MAX_DEPTH; depth++) {
            for (int initialGumballs : INITIAL_GUMBALLS) {
                enumerate(initialGumballs, depth, new ArrayList<>(), result);
            }
        }

        String report = result.report();
        System.out.println(report);
        assertEquals(0, result.violatingExecutions, report);
    }

    private static void enumerate(
            int initialGumballs,
            int targetDepth,
            List<Event> sequence,
            SearchResult result
    ) {
        if (sequence.size() == targetDepth) {
            checkExecution(initialGumballs, sequence, result);
            return;
        }

        for (Event event : EVENTS) {
            sequence.add(event);
            enumerate(initialGumballs, targetDepth, sequence, result);
            sequence.remove(sequence.size() - 1);
        }
    }

    private static void checkExecution(int initialGumballs, List<Event> sequence, SearchResult result) {
        GumballMachine machine = new GumballMachine(initialGumballs);
        for (Event event : sequence) {
            event.apply(machine);
        }

        List<String> violations = findInvariantViolations(machine);
        result.record(initialGumballs, sequence, violations);
    }

    private static List<String> findInvariantViolations(GumballMachine machine) {
        List<String> violations = new ArrayList<>();
        if (machine.getGumballs() < 0) {
            violations.add("I1 (gumballs >= 0)");
        }
        if ((machine.getState() == GumballMachine.State.SOLD_OUT) != (machine.getGumballs() == 0)) {
            violations.add("I2 (state == SOLD_OUT iff gumballs == 0)");
        }
        if (machine.hasCoin() != (machine.getState() == GumballMachine.State.READY)) {
            violations.add("I3 (hasCoin == (state == READY))");
        }
        return violations;
    }

    private enum Event {
        INSERT_COIN("insertCoin") {
            @Override
            void apply(GumballMachine machine) {
                machine.insertCoin();
            }
        },
        EJECT_COIN("ejectCoin") {
            @Override
            void apply(GumballMachine machine) {
                machine.ejectCoin();
            }
        },
        TURN_CRANK("turnCrank") {
            @Override
            void apply(GumballMachine machine) {
                machine.turnCrank();
            }
        },
        REFILL_TWO("refill(2)") {
            @Override
            void apply(GumballMachine machine) {
                machine.refill(2);
            }
        };

        private final String label;

        Event(String label) {
            this.label = label;
        }

        abstract void apply(GumballMachine machine);

        @Override
        public String toString() {
            return label;
        }
    }

    private static final class SearchResult {
        private long checkedExecutions;
        private int violatingExecutions;
        private final Set<String> checkedEventSequences = new LinkedHashSet<>();
        private final Set<String> violatingEventSequences = new LinkedHashSet<>();
        private Counterexample shortestCounterexample;

        void record(int initialGumballs, List<Event> sequence, List<String> violations) {
            checkedExecutions++;
            String sequenceLabel = sequence.toString();
            checkedEventSequences.add(sequenceLabel);
            if (violations.isEmpty()) {
                return;
            }

            violatingExecutions++;
            violatingEventSequences.add(sequenceLabel);
            if (shortestCounterexample == null) {
                shortestCounterexample = new Counterexample(
                        initialGumballs,
                        sequenceLabel,
                        String.join(", ", violations)
                );
            }
        }

        String report() {
            String counterexample = shortestCounterexample == null
                    ? "none"
                    : "initial gumballs=" + shortestCounterexample.initialGumballs
                            + "; sequence=" + shortestCounterexample.sequence
                            + "; invariant=" + shortestCounterexample.invariants;
            return "Bounded model checker (depth 0.." + MAX_DEPTH + ")\n"
                    + "Checked executions (initial gumballs + event sequence, including empty): "
                    + checkedExecutions + "\n"
                    + "Distinct event sequences checked: " + checkedEventSequences.size()
                    + " (lengths 0.." + MAX_DEPTH + ")\n"
                    + "Violating executions: " + violatingExecutions + "\n"
                    + "Distinct violating event sequences: " + violatingEventSequences.size() + "\n"
                    + "Shortest counterexample: " + counterexample;
        }
    }

    private record Counterexample(int initialGumballs, String sequence, String invariants) {
    }
}

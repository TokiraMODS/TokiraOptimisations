package io.tokira.optimizations.fastmap;

import net.minecraft.world.level.block.state.properties.Property;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Dependency-free regression tests. Run with the Java 25 launcher; no server
 * or mixin transformation is needed for these indexer tests.
 */
public final class FastMapTest {
    private FastMapTest() {
    }

    public static void main(String[] args) {
        testBinaryKeySizes();
        testKeyBounds();
        testCompleteMatrix(false);
        testCompleteMatrix(true);
        testWideMatrix(false);
        testWideMatrix(true);
        testDuplicateAndInvalidTransitions();
        System.out.println("FastMapTest: all tests passed");
    }

    private static void testBinaryKeySizes() {
        check(BinaryFastMapKey.create(1, 2).getFactorToNext() == 2, "two values");
        check(BinaryFastMapKey.create(1, 16).getFactorToNext() == 16, "power-of-two values");
        check(BinaryFastMapKey.create(1, 15).getFactorToNext() == 16, "rounded values");
        check(BinaryFastMapKey.create(1, 17).getFactorToNext() == 32, "larger rounded values");
        expectThrows(() -> BinaryFastMapKey.create(1 << 30, 4), "overflowing bit layout");
    }

    private static void testKeyBounds() {
        for (boolean compact : new boolean[]{false, true}) {
            FastMapKey key = compact
                    ? new CompactFastMapKey(3, 5)
                    : BinaryFastMapKey.create(4, 5);
            int factor = key.getFactorToNext();
            for (int oldIndex = 0; oldIndex < factor * 3; oldIndex++) {
                for (int value = 0; value < 5; value++) {
                    int replaced = key.replaceIn(oldIndex, value);
                    check(replaced >= 0, "valid replacement");
                    check(key.getIndexIn(replaced) == value, "replacement value index");
                }
                check(key.replaceIn(oldIndex, -1) == -1, "negative value rejected");
                check(key.replaceIn(oldIndex, 5) == -1, "large value rejected");
            }
        }
    }

    private static void testCompleteMatrix(boolean compact) {
        TestProperty first = new TestProperty("first", List.of(0, 1, 2));
        TestProperty second = new TestProperty("second", List.of(0, 10));
        FastMap<State> map = new FastMap<>(new Property<?>[]{first, second}, compact);
        for (int a = 0; a < 3; a++) {
            for (int b = 0; b < 2; b++) {
                State state = new State(a, b * 10);
                int index = map.insertAtIndex(state, FastMapTest::valueOf);
                check(index == map.getIndexOf(state, FastMapTest::valueOf), "stable index");
            }
        }
        for (int a = 0; a < 3; a++) {
            for (int b = 0; b < 2; b++) {
                State state = new State(a, b * 10);
                int index = map.getIndexOf(state, FastMapTest::valueOf);
                for (int property = 0; property < 2; property++) {
                    int valueCount = property == 0 ? 3 : 2;
                    for (int value = 0; value < valueCount; value++) {
                        State expected = property == 0 ? new State(value, b * 10) : new State(a, value * 10);
                        State actual = map.with(index, property, value);
                        check(actual.equals(expected), "transition " + compact + ":" + index + ":" + property + ":" + value);
                    }
                }
            }
        }
    }

    private static void testWideMatrix(boolean compact) {
        TestProperty first = new TestProperty("first", List.of(0, 1));
        TestProperty second = new TestProperty("second", List.of(0, 10, 20));
        TestProperty third = new TestProperty("third", List.of(0, 100, 200, 300, 400));
        List<TestProperty> properties = List.of(first, second, third);
        FastMap<Map<Property<?>, Integer>> map = new FastMap<>(
                new Property<?>[]{first, second, third}, compact
        );
        List<Map<Property<?>, Integer>> states = new ArrayList<>();
        for (int a = 0; a < 2; a++) {
            for (int b = 0; b < 3; b++) {
                for (int c = 0; c < 5; c++) {
                    Map<Property<?>, Integer> state = new HashMap<>();
                    state.put(first, a);
                    state.put(second, b * 10);
                    state.put(third, c * 100);
                    states.add(state);
                    map.insertAtIndex(state, (owner, property) -> owner.get(property));
                }
            }
        }
        for (Map<Property<?>, Integer> state : states) {
            int index = map.getIndexOf(state, (owner, property) -> owner.get(property));
            for (int property = 0; property < properties.size(); property++) {
                TestProperty key = properties.get(property);
                for (int value = 0; value < key.getPossibleValues().size(); value++) {
                    Map<Property<?>, Integer> expected = new HashMap<>(state);
                    expected.put(key, key.getPossibleValues().get(value));
                    Map<Property<?>, Integer> actual = map.with(index, property, value);
                    check(expected.equals(actual), "wide transition " + compact + ":" + index + ":" + property);
                    Comparable<?> resolved = FastMapInstaller.resolvePropertyValue(null, map, index, property);
                    check(resolved.equals(state.get(key)), "reconstructed property value");
                }
            }
        }
    }

    private static void testDuplicateAndInvalidTransitions() {
        TestProperty property = new TestProperty("only", List.of(0, 1));
        FastMap<State> map = new FastMap<>(new Property<?>[]{property}, false);
        State state = new State(0, 0);
        int index = map.insertAtIndex(state, FastMapTest::valueOf);
        expectThrows(() -> map.insertAtIndex(state, FastMapTest::valueOf), "duplicate state");
        expectThrows(() -> map.with(index, 0, 2), "invalid value");
        expectThrows(() -> map.with(index, 1, 0), "invalid property");
    }

    private static Comparable<?> valueOf(State state, Property<?> property) {
        if (property.getName().equals("first")) return state.first;
        if (property.getName().equals("second")) return state.second;
        if (property.getName().equals("only")) return state.first;
        throw new AssertionError("unknown property " + property.getName());
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void expectThrows(Runnable action, String message) {
        try {
            action.run();
            throw new AssertionError("Expected exception: " + message);
        } catch (IllegalArgumentException | IndexOutOfBoundsException expected) {
            // Expected.
        } catch (IllegalStateException expected) {
            // Expected for duplicate slots.
        }
    }

    private record State(int first, int second) {
    }

    private static final class TestProperty extends Property<Integer> {
        private final List<Integer> values;

        private TestProperty(String name, List<Integer> values) {
            super(name, Integer.class);
            this.values = values;
        }

        @Override
        public List<Integer> getPossibleValues() {
            return values;
        }

        @Override
        public String getName(Integer value) {
            return value.toString();
        }

        @Override
        public Optional<Integer> getValue(String name) {
            return values.stream().filter(value -> value.toString().equals(name)).findFirst();
        }

        @Override
        public int getInternalIndex(Integer value) {
            return values.indexOf(value);
        }
    }
}

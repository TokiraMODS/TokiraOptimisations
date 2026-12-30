package io.tokira.optimizations.duck;

import io.tokira.optimizations.fastmap.FastMap;

/** Internal state installed by the StateHolder mixin. */
public interface FastMapStateHolder<S> {
    void tokira$setStateMap(FastMap<S> stateMap, int tableIndex);
}

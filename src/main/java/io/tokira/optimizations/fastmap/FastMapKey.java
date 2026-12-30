package io.tokira.optimizations.fastmap;

/** Indexing strategy for one property in a shared state matrix. */
public sealed interface FastMapKey permits BinaryFastMapKey, CompactFastMapKey {
    int replaceIn(int mapIndex, int valueIndex);

    int toPartialMapIndex(int valueIndex);

    int getFactorToNext();

    int getIndexIn(int mapIndex);
}

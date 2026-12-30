package io.tokira.optimizations.fastmap;

/** Optional dense indexer. It uses less empty matrix space but is slightly slower. */
public record CompactFastMapKey(int mapFactor, int numValues) implements FastMapKey {
    @Override
    public int replaceIn(int mapIndex, int valueIndex) {
        if (valueIndex < 0 || valueIndex >= numValues) {
            return -1;
        }
        int lowerData = mapIndex % mapFactor;
        int upperFactor = mapFactor * numValues;
        int upperData = mapIndex - mapIndex % upperFactor;
        return lowerData + toPartialMapIndex(valueIndex) + upperData;
    }

    @Override
    public int toPartialMapIndex(int internalIndex) {
        return mapFactor * internalIndex;
    }

    @Override
    public int getFactorToNext() {
        return numValues;
    }

    @Override
    public int getIndexIn(int mapIndex) {
        return (mapIndex / mapFactor) % numValues;
    }
}

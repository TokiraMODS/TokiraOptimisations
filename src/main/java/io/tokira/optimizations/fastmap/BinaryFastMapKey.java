package io.tokira.optimizations.fastmap;

/** Bit-packed indexer; the default representation used by the optimization. */
public record BinaryFastMapKey(int numValues, byte firstBitInValue, byte firstBitAfterValue)
        implements FastMapKey {
    public static BinaryFastMapKey create(int mapFactor, int numValues) {
        if (!isPowerOfTwo(mapFactor)) {
            throw new IllegalArgumentException("mapFactor must be a power of two");
        }
        int addedFactor = smallestEncompassingPowerOfTwo(numValues);
        if (numValues > addedFactor || addedFactor >= 2 * numValues) {
            throw new IllegalArgumentException("Invalid property value count: " + numValues);
        }
        int baseBits = Integer.numberOfTrailingZeros(mapFactor);
        int addedBits = Integer.numberOfTrailingZeros(addedFactor);
        if (baseBits + addedBits > 31) {
            throw new IllegalArgumentException("State matrix is too large");
        }
        return new BinaryFastMapKey(
                numValues,
                (byte) baseBits,
                (byte) (baseBits + addedBits)
        );
    }

    private static boolean isPowerOfTwo(int value) {
        return value > 0 && (value & (value - 1)) == 0;
    }

    private static int smallestEncompassingPowerOfTwo(int value) {
        if (value <= 1) {
            return 1;
        }
        return Integer.highestOneBit(value - 1) << 1;
    }

    @Override
    public int replaceIn(int mapIndex, int valueIndex) {
        if (valueIndex < 0 || valueIndex >= numValues) {
            return -1;
        }
        int keepMask = ~lowestNBits(firstBitAfterValue) | lowestNBits(firstBitInValue);
        return (keepMask & mapIndex) | toPartialMapIndex(valueIndex);
    }

    @Override
    public int toPartialMapIndex(int internalIndex) {
        return internalIndex << firstBitInValue;
    }

    @Override
    public int getFactorToNext() {
        return 1 << (firstBitAfterValue - firstBitInValue);
    }

    @Override
    public int getIndexIn(int mapIndex) {
        return (mapIndex >> firstBitInValue) & lowestNBits((byte) (firstBitAfterValue - firstBitInValue));
    }

    private static int lowestNBits(byte n) {
        return n >= Integer.SIZE ? -1 : (1 << n) - 1;
    }
}

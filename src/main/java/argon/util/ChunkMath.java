package argon.util;

/**
 * Pure coordinate math for the 16-block sections chunks are built from.
 *
 * <p>Block coordinates run negative and Java integer division truncates toward zero, so these use
 * shifts and masks, which round toward negative infinity like block ownership does. The chunk key
 * packs two full-range ints into one long with no sign-extension bleed between the halves. These
 * mirror vanilla's {@code net.minecraft.core.SectionPos} arithmetic without touching game state,
 * so the helpers are cheap and unit-testable on their own.
 */
public final class ChunkMath {
    /** Blocks per section edge; sections are 16x16x16. */
    public static final int SECTION_SHIFT = 4;
    /** Blocks per section edge; sections are 16x16x16. */
    public static final int SECTION_SIZE = 1 << SECTION_SHIFT;
    private static final int SECTION_MASK = SECTION_SIZE - 1;

    private ChunkMath() {
    }

    /** Section index containing a block coordinate on any axis; rounds toward negative infinity. */
    public static int blockToSection(int block) {
        return block >> SECTION_SHIFT;
    }

    /** Block coordinate of the lowest block in a section. */
    public static int sectionToBlock(int section) {
        return section << SECTION_SHIFT;
    }

    /** Position of a block inside its section, always in {@code [0, 15]}. */
    public static int blockInSection(int block) {
        return block & SECTION_MASK;
    }

    /** Horizontal chunk index containing a block X or Z coordinate; rounds toward negative infinity. */
    public static int blockToChunk(int block) {
        return block >> SECTION_SHIFT;
    }

    /** Lowest block X or Z in a chunk. */
    public static int chunkToBlock(int chunk) {
        return chunk << SECTION_SHIFT;
    }

    /** Packs a chunk X/Z pair into one long. */
    public static long chunkKey(int chunkX, int chunkZ) {
        return ((long) chunkX << 32) | (chunkZ & 0xFFFFFFFFL);
    }

    /** Chunk X from a key built by {@link #chunkKey}. */
    public static int chunkX(long key) {
        return (int) (key >> 32);
    }

    /** Chunk Z from a key built by {@link #chunkKey}. */
    public static int chunkZ(long key) {
        return (int) key;
    }
}

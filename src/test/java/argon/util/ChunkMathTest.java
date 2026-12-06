package argon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ChunkMathTest {
    @Test
    @DisplayName("block to section rounds toward negative infinity across the origin")
    void blockToSectionRoundsDown() {
        assertEquals(0, ChunkMath.blockToSection(0));
        assertEquals(0, ChunkMath.blockToSection(15));
        assertEquals(1, ChunkMath.blockToSection(16));
        assertEquals(1, ChunkMath.blockToSection(31));
        assertEquals(2, ChunkMath.blockToSection(32));
        assertEquals(-1, ChunkMath.blockToSection(-1));
        assertEquals(-1, ChunkMath.blockToSection(-16));
        assertEquals(-2, ChunkMath.blockToSection(-17));
        assertEquals(-1, ChunkMath.blockToChunk(-1));
        assertEquals(-1, ChunkMath.blockToChunk(-16));
    }

    @Test
    @DisplayName("section to block and block-in-section invert block to section")
    void sectionRoundTrip() {
        for (int block = -1000; block <= 1000; block++) {
            int section = ChunkMath.blockToSection(block);
            int offset = ChunkMath.blockInSection(block);
            assertEquals(0, offset >= 0 && offset < ChunkMath.SECTION_SIZE ? 0 : 1, "offset in range");
            assertEquals(block, ChunkMath.sectionToBlock(section) + offset);
        }
        assertEquals(0, ChunkMath.sectionToBlock(0));
        assertEquals(16, ChunkMath.sectionToBlock(1));
        assertEquals(-16, ChunkMath.sectionToBlock(-1));
    }

    @Test
    @DisplayName("block in section is always 0..15, including for negative coordinates")
    void blockInSectionRange() {
        for (int block = -100; block <= 100; block++) {
            int offset = ChunkMath.blockInSection(block);
            assertEquals(Math.floorMod(block, ChunkMath.SECTION_SIZE), offset);
        }
    }

    @Test
    @DisplayName("chunk key round-trips full-range ints without sign bleed")
    void chunkKeyRoundTrip() {
        int[] edges = {Integer.MIN_VALUE, Integer.MIN_VALUE + 1, -1, 0, 1, Integer.MAX_VALUE - 1, Integer.MAX_VALUE};
        for (int x : edges) {
            for (int z : edges) {
                long key = ChunkMath.chunkKey(x, z);
                assertEquals(x, ChunkMath.chunkX(key), "x for " + x + "," + z);
                assertEquals(z, ChunkMath.chunkZ(key), "z for " + x + "," + z);
            }
        }
    }

    @Test
    @DisplayName("chunk to block is the lowest block in the chunk")
    void chunkToBlockLowest() {
        assertEquals(0, ChunkMath.chunkToBlock(0));
        assertEquals(16, ChunkMath.chunkToBlock(1));
        assertEquals(-16, ChunkMath.chunkToBlock(-1));
    }
}

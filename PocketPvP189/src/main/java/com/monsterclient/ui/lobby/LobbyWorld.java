package com.monsterclient.ui.lobby;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

/**
 * Small local lobby made of vanilla blocks. It is only an IBlockAccess for the block renderer:
 * no World, entities or server are involved. The player stands at (0, 0, 0) and the camera
 * looks towards negative Z.
 */
final class LobbyWorld implements IBlockAccess {
    static final int MIN_X = -32, MAX_X = 22, MIN_Z = -32, MAX_Z = 10;

    final Map<BlockPos, IBlockState> blocks = new LinkedHashMap<BlockPos, IBlockState>();
    private final Map<BlockPos, Integer> light = new java.util.HashMap<BlockPos, Integer>();
    private final Map<Long, Integer> roof = new java.util.HashMap<Long, Integer>();

    LobbyWorld() {
        Random random = new Random(8L);
        ground(random);
        fountain(-8, -12);
        pavilion(-3, -23);
        int[][] trees = {{-17, -9, 0}, {-24, -18, 1}, {-14, -24, 2}, {8, -14, 0}, {13, -24, 1},
                {6, -29, 2}, {-28, -6, 2}, {15, -6, 2}, {-22, -29, 0}, {-9, -30, 1}, {19, -17, 0}};
        for (int[] tree : trees) tree(tree[0], tree[1], tree[2], random);
        for (int z = -4; z >= -16; z -= 6) {
            lamp(-3, z);
            lamp(3, z);
        }
        lamp(-9, -2);
        hedge(random);
        computeLight();
    }

    private void set(int x, int y, int z, Block block, int meta) {
        blocks.put(new BlockPos(x, y, z), block.getStateFromMeta(meta));
    }

    private static boolean path(int x, int z) {
        boolean main = x >= -2 && x <= 1 && z >= -20;
        boolean plaza = x * x + z * z <= 12;
        boolean toFountain = z >= -13 && z <= -12 && x >= -6 && x < -2;
        return main || plaza || toFountain;
    }

    private void ground(Random random) {
        for (int x = MIN_X; x <= MAX_X; x++) {
            for (int z = MIN_Z; z <= MAX_Z; z++) {
                if (path(x, z)) {
                    int roll = random.nextInt(10);
                    set(x, -1, z, Blocks.stonebrick, roll == 0 ? 2 : roll == 1 ? 1 : 0);
                    continue;
                }
                set(x, -1, z, Blocks.grass, 0);
                boolean edge = path(x - 1, z) || path(x + 1, z);
                int roll = random.nextInt(100);
                // Plants stay away from the character and the camera.
                if (x * x + z * z < 26 || z > 0) continue;
                if (edge && roll < 30) set(x, 0, z, Blocks.red_flower, roll < 20 ? 2 : 1);
                else if (roll < 14) set(x, 0, z, Blocks.tallgrass, 1);
                else if (roll < 17) set(x, 0, z, Blocks.red_flower, 2);
                else if (roll < 18) set(x, 0, z, Blocks.yellow_flower, 0);
            }
        }
    }

    private void fountain(int cx, int cz) {
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                if (Math.abs(x) == 3 && Math.abs(z) == 3) continue;
                boolean rim = Math.abs(x) == 3 || Math.abs(z) == 3 || Math.abs(x) + Math.abs(z) == 5;
                blocks.remove(new BlockPos(cx + x, 0, cz + z));
                if (rim) set(cx + x, 0, cz + z, Blocks.stone_slab, 7);
                else {
                    set(cx + x, -1, cz + z, Blocks.sea_lantern, 0);
                    set(cx + x, 0, cz + z, Blocks.water, 0);
                }
            }
        }
        for (int y = 0; y < 3; y++) set(cx, y, cz, Blocks.quartz_block, 2);
        set(cx, 3, cz, Blocks.sea_lantern, 0);
    }

    private void pavilion(int cx, int cz) {
        for (int x = -7; x <= 7; x++) {
            for (int z = -3; z <= 2; z++) {
                set(cx + x, 0, cz + z, Blocks.stone_slab, 7);
                set(cx + x, 6, cz + z, Blocks.stained_hardened_clay, 10);
                if (Math.abs(x) < 6 && z > -3 && z < 2) set(cx + x, 7, cz + z, Blocks.stained_hardened_clay, 10);
                if (Math.abs(x) < 3 && z > -3 && z < 1) set(cx + x, 8, cz + z, Blocks.quartz_block, 0);
            }
        }
        for (int x = -6; x <= 6; x += 4) {
            for (int y = 0; y < 6; y++) set(cx + x, y, cz + 1, Blocks.quartz_block, y == 0 || y == 5 ? 1 : 2);
        }
        for (int x = -6; x <= 6; x++) {
            for (int y = 0; y < 6; y++) set(cx + x, y, cz - 3, Blocks.stonebrick, 0);
        }
        for (int x = -4; x <= 4; x += 4) {
            for (int y = 1; y <= 4; y++) set(cx + x, y, cz - 3, Blocks.stained_glass, 10);
            set(cx + x, 5, cz - 3, Blocks.glowstone, 0);
        }
        set(cx - 4, 5, cz, Blocks.glowstone, 0);
        set(cx + 4, 5, cz, Blocks.glowstone, 0);
    }

    private void tree(int x, int z, int kind, Random random) {
        Block log = kind == 2 ? Blocks.log2 : Blocks.log;
        Block leaves = kind == 2 ? Blocks.leaves2 : Blocks.leaves;
        int logMeta = kind == 1 ? 2 : kind == 2 ? 1 : 0;
        int leafMeta = 4 | (kind == 1 ? 2 : kind == 2 ? 1 : 0);
        int trunk = 4 + random.nextInt(3);
        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                for (int dz = -3; dz <= 3; dz++) {
                    double distance = dx * dx + dy * dy * 1.8 + dz * dz;
                    if (distance < 8 + random.nextInt(3)) set(x + dx, trunk + dy, z + dz, leaves, leafMeta);
                }
            }
        }
        for (int y = 0; y <= trunk; y++) set(x, y, z, log, logMeta);
    }

    private void lamp(int x, int z) {
        set(x, 0, z, Blocks.cobblestone_wall, 0);
        set(x, 1, z, Blocks.oak_fence, 0);
        set(x, 2, z, Blocks.oak_fence, 0);
        set(x, 3, z, Blocks.glowstone, 0);
        set(x, 4, z, Blocks.stone_slab, 5);
    }

    /** Uneven wall of leaves that closes the horizon. */
    private void hedge(Random random) {
        for (int x = MIN_X; x <= MAX_X; x++) {
            int tall = 2 + random.nextInt(3);
            for (int y = 0; y < tall; y++) set(x, y, MIN_Z, Blocks.leaves, 4);
        }
        for (int z = MIN_Z; z <= 0; z++) {
            for (int y = 0; y < 2 + random.nextInt(3); y++) {
                set(MIN_X, y, z, Blocks.leaves, 4);
                set(MAX_X, y, z, Blocks.leaves, 4);
            }
        }
    }

    private static long column(int x, int z) { return ((long) x << 32) ^ (z & 0xFFFFFFFFL); }

    /** Flood fill from glowing blocks, plus the highest block of each column for shade. */
    private void computeLight() {
        java.util.ArrayDeque<BlockPos> queue = new java.util.ArrayDeque<BlockPos>();
        for (Map.Entry<BlockPos, IBlockState> entry : blocks.entrySet()) {
            BlockPos pos = entry.getKey();
            Block block = entry.getValue().getBlock();
            if (block.getLightValue() > 0) {
                light.put(pos, block.getLightValue());
                queue.add(pos);
            }
            if (block.isOpaqueCube() || block.getMaterial() == Material.leaves) {
                Long key = column(pos.getX(), pos.getZ());
                Integer top = roof.get(key);
                if (top == null || pos.getY() > top) roof.put(key, pos.getY());
            }
        }
        while (!queue.isEmpty()) {
            BlockPos pos = queue.poll();
            int next = light.get(pos) - 1;
            if (next <= 0) continue;
            for (EnumFacing side : EnumFacing.values()) {
                BlockPos other = pos.offset(side);
                Integer old = light.get(other);
                if ((old != null && old >= next) || getBlockState(other).getBlock().isOpaqueCube()) continue;
                light.put(other, next);
                queue.add(other);
            }
        }
    }

    @Override
    public IBlockState getBlockState(BlockPos pos) {
        IBlockState state = blocks.get(pos);
        return state == null ? Blocks.air.getDefaultState() : state;
    }

    @Override
    public int getCombinedLight(BlockPos pos, int minimum) {
        if (getBlockState(pos).getBlock().isOpaqueCube() && minimum == 0) return 0;
        Integer top = roof.get(column(pos.getX(), pos.getZ()));
        int sky = top == null || pos.getY() >= top ? 15 : 10;
        Integer block = light.get(pos);
        return sky << 20 | Math.max(block == null ? 0 : block, minimum) << 4;
    }

    @Override public TileEntity getTileEntity(BlockPos pos) { return null; }
    @Override public boolean isAirBlock(BlockPos pos) { return getBlockState(pos).getBlock().isAir(this, pos); }
    @Override public BiomeGenBase getBiomeGenForCoords(BlockPos pos) { return BiomeGenBase.plains; }
    @Override public boolean extendedLevelsInChunkCache() { return false; }
    @Override public int getStrongPower(BlockPos pos, EnumFacing direction) { return 0; }
    @Override public WorldType getWorldType() { return WorldType.DEFAULT; }

    @Override
    public boolean isSideSolid(BlockPos pos, EnumFacing side, boolean fallback) {
        return getBlockState(pos).getBlock().isSideSolid(this, pos, side);
    }
}

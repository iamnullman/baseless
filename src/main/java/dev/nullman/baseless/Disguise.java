package dev.nullman.baseless;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SpeleothemBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Everything vanilla draws from the bare coordinates, drawn from a secret instead. */
public final class Disguise {

    /** Makes the game's random pick the first model, the one that is not turned, whatever the number of models. */
    static final long FIRST_MODEL = 0x6159d0aaccc4L;

    private static final long TURN = 1;
    private static final long PLACE = 2;
    private static final long SHIFT = 3;
    private static final long COLUMN = 4;
    private static final long RAIN = 5;
    private static final long WAVE = 6;

    // New at every start of the game, never saved.
    private static final Secret SECRET = Secret.create();
    private static final double CLOUDS_X = shift(0);
    private static final double CLOUDS_Z = shift(1);
    private static final double GRASS_X = shift(2);
    private static final double GRASS_Z = shift(3);

    private static volatile Look look = Look.NATURAL;

    private Disguise() {
    }

    public static Look look() {
        return look;
    }

    static void look(Look value) {
        look = value;
    }

    public static long seed(long real) {
        return switch (look) {
            case NATURAL -> SECRET.mix(real, TURN);
            case SAME -> FIRST_MODEL;
            case OFF -> real;
        };
    }

    public static Vec3 offset(BlockState state, BlockPos pos, Vec3 real) {
        Look look = Disguise.look;
        if (look == Look.OFF || state.offsetFunction == null) {
            return real;
        }
        Block block = state.getBlock();
        if (block.hasCollision) {
            // Players bump into these where the server has them, so the picture stays close: the middle.
            return keepsCollision(block) ? Vec3.ZERO : real;
        }
        if (look == Look.SAME) {
            return Vec3.ZERO;
        }
        long place = SECRET.mix(pack(pos.getX(), pos.getZ()), PLACE);
        return state.offsetFunction.evaluate(state, new BlockPos((int) place, pos.getY(), (int) (place >>> 32)));
    }

    /** Blocks whose collision is put back by {@link #solid}. */
    static boolean keepsCollision(Block block) {
        return block instanceof BambooStalkBlock || block instanceof SpeleothemBlock;
    }

    /** The collision has to be the server's, or it pulls the player back. */
    public static VoxelShape solid(BlockState state, BlockPos pos, VoxelShape shown) {
        if (look == Look.OFF || state.offsetFunction == null || shown.isEmpty()) {
            return shown;
        }
        return shown.move(state.offsetFunction.evaluate(state, pos));
    }

    /** The cloud picture repeats every 3072 blocks and would tell where in it the camera is. */
    public static Vec3 clouds(Vec3 camera) {
        return look == Look.OFF ? camera : camera.add(CLOUDS_X, 0, CLOUDS_Z);
    }

    /** Swamp grass has patches made from the coordinates. */
    public static double grassX(double x) {
        return look == Look.OFF ? x : x + GRASS_X;
    }

    public static double grassZ(double z) {
        return look == Look.OFF ? z : z + GRASS_Z;
    }

    /** Every column of rain or snow has a speed and a pattern of its own. */
    public static void column(RandomSource random, int x, int z) {
        if (look != Look.OFF) {
            random.setSeed(SECRET.mix(pack(x, z), COLUMN));
        }
    }

    /** How far the rain of a column has already fallen, 0 to 255. */
    public static int rain(int real, int x, int z) {
        return look == Look.OFF ? real : (int) SECRET.mix(pack(x, z), RAIN) & 255;
    }

    /** The place a banner takes its wave from. */
    public static BlockPos wave(BlockPos real) {
        return look == Look.OFF ? real : BlockPos.of(SECRET.mix(real.asLong(), WAVE));
    }

    private static long pack(int x, int z) {
        return (long) x << 32 | z & 0xffffffffL;
    }

    private static double shift(int index) {
        return (SECRET.mix(index, SHIFT) >>> 11) * 0x1p-53 * (1 << 20);
    }
}

package dev.nullman.baseless;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.Supplier;

import net.minecraft.SharedConstants;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.renderer.blockentity.state.BannerRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.server.Bootstrap;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.SingleThreadedRandomSource;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import sun.reflect.ReflectionFactory;

/** The game's own blocks with the mixins applied. */
class DisguiseTest {

    @BeforeAll
    static void start() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @AfterEach
    void reset() {
        Disguise.look(Look.NATURAL);
    }

    private static <T> T with(Look look, Supplier<T> action) {
        Disguise.look(look);
        return action.get();
    }

    private static List<BlockPos> places(int count) {
        Random random = new Random(7);
        List<BlockPos> places = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            places.add(new BlockPos(random.nextInt(-30_000_000, 30_000_000), random.nextInt(-64, 320), random.nextInt(-30_000_000, 30_000_000)));
        }
        return places;
    }

    private static List<BlockState> movedStates() {
        List<BlockState> states = new ArrayList<>();
        for (Block block : BuiltInRegistries.BLOCK) {
            block.getStateDefinition().getPossibleStates().stream().filter(BlockState::hasOffsetFunction).forEach(states::add);
        }
        assertTrue(states.size() > 30);
        return states;
    }

    private static int turn(BlockState state, BlockPos pos) {
        RandomSource random = new SingleThreadedRandomSource(0);
        random.setSeed(state.getSeed(pos));
        return random.nextInt(4);
    }

    @Test
    void sameTakesTheFirstModel() {
        for (RandomSource random : List.of(new SingleThreadedRandomSource(0), new LegacyRandomSource(0), RandomSource.create())) {
            for (int models = 1; models <= 64; models++) {
                random.setSeed(Disguise.FIRST_MODEL);
                assertEquals(0, random.nextInt(models));
            }
        }
        Disguise.look(Look.SAME);
        places(200).forEach(pos -> assertEquals(0, turn(Blocks.STONE.defaultBlockState(), pos)));
    }

    @Test
    void naturalIsAsMixedAsVanillaButUnrelated() {
        BlockState stone = Blocks.STONE.defaultBlockState();
        int[] counts = new int[4];
        int equal = 0;
        for (BlockPos pos : places(40_000)) {
            int shown = with(Look.NATURAL, () -> turn(stone, pos));
            counts[shown]++;
            equal += shown == with(Look.OFF, () -> turn(stone, pos)) ? 1 : 0;
        }
        for (int count : counts) {
            assertEquals(10_000, count, 500);
        }
        assertEquals(10_000, equal, 500);
    }

    @Test
    void doesNotChangeWhileTheGameRuns() {
        for (BlockPos pos : places(100)) {
            assertEquals(Blocks.DIRT.defaultBlockState().getSeed(pos), Blocks.DIRT.defaultBlockState().getSeed(pos.immutable()));
        }
    }

    @Test
    void halvesOfAPlantStayTogether() {
        BlockState lower = Blocks.TALL_GRASS.defaultBlockState().setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER);
        BlockState upper = lower.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER);
        for (BlockPos pos : places(200)) {
            assertEquals(lower.getSeed(pos), upper.getSeed(pos.above()));
            assertEquals(lower.getOffset(pos).x, upper.getOffset(pos.above()).x);
            assertEquals(lower.getOffset(pos).z, upper.getOffset(pos.above()).z);
        }
    }

    @Test
    void everyMovedBlockIsCovered() {
        List<BlockPos> places = places(40);
        for (BlockState state : movedStates()) {
            Block block = state.getBlock();
            assertTrue(!block.hasCollision || Disguise.keepsCollision(block), () -> "Shows its real place: " + block);
            Set<Vec3> real = new HashSet<>();
            Set<Vec3> shown = new HashSet<>();
            int equal = 0;
            for (BlockPos pos : places) {
                Vec3 vanilla = with(Look.OFF, () -> state.getOffset(pos));
                Vec3 natural = with(Look.NATURAL, () -> state.getOffset(pos));
                assertEquals(Vec3.ZERO, with(Look.SAME, () -> state.getOffset(pos)));
                real.add(vanilla);
                shown.add(natural);
                equal += vanilla.equals(natural) ? 1 : 0;
            }
            assertTrue(real.size() > 10);
            assertTrue(equal < 10, () -> "Still tells its place: " + block);
            assertTrue(block.hasCollision ? shown.size() == 1 : shown.size() > 10);
        }
    }

    @Test
    void collisionIsVanilla() {
        List<BlockPos> places = places(25);
        for (Block block : BuiltInRegistries.BLOCK) {
            if (!block.hasCollision) {
                continue;
            }
            for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                if (!state.hasOffsetFunction()) {
                    continue;
                }
                for (BlockPos pos : places) {
                    VoxelShape vanilla = with(Look.OFF, () -> collision(state, pos));
                    assertTrue(!vanilla.isEmpty());
                    for (Look look : Look.values()) {
                        VoxelShape now = with(look, () -> collision(state, pos));
                        assertEquals(vanilla.toAabbs(), now.toAabbs(), () -> state + " " + look);
                    }
                }
            }
        }
    }

    private static VoxelShape collision(BlockState state, BlockPos pos) {
        return state.getCollisionShape(EmptyBlockGetter.INSTANCE, pos, CollisionContext.empty());
    }

    @Test
    void outlineFollowsThePicture() {
        BlockState bamboo = Blocks.BAMBOO.defaultBlockState();
        for (BlockPos pos : places(50)) {
            var box = bamboo.getShape(EmptyBlockGetter.INSTANCE, pos).bounds();
            assertEquals(0.5, box.getCenter().x, 1e-6);
            assertEquals(0.5, box.getCenter().z, 1e-6);
        }
    }

    @Test
    void swampGrassKeepsItsColoursButMovesItsPatches() {
        Biome swamp = VanillaRegistries.createWorldLookup().lookupOrThrow(Registries.BIOME).getOrThrow(Biomes.SWAMP).value();
        Set<Integer> vanilla = new HashSet<>();
        Set<Integer> natural = new HashSet<>();
        int different = 0;
        for (BlockPos pos : places(4_000)) {
            int before = with(Look.OFF, () -> swamp.getGrassColor(pos.getX(), pos.getZ()));
            int now = with(Look.NATURAL, () -> swamp.getGrassColor(pos.getX(), pos.getZ()));
            vanilla.add(before);
            natural.add(now);
            different += before == now ? 0 : 1;
        }
        assertEquals(2, vanilla.size());
        assertEquals(vanilla, natural);
        assertTrue(different > 1_000);
    }

    @Test
    void cloudsMove() {
        // Loading the class applies the mixin or fails.
        assertDoesNotThrow(() -> Class.forName("net.minecraft.client.renderer.CloudRenderer", false, getClass().getClassLoader()));
        Vec3 camera = new Vec3(100, 70, -200);
        assertEquals(camera, with(Look.OFF, () -> Disguise.clouds(camera)));
        assertNotEquals(camera.x, with(Look.NATURAL, () -> Disguise.clouds(camera)).x);
        assertEquals(camera.y, with(Look.SAME, () -> Disguise.clouds(camera)).y);
        assertEquals(Shapes.empty(), Disguise.solid(Blocks.STONE.defaultBlockState(), BlockPos.ZERO, Shapes.empty()));
    }

    @Test
    void rainAndSnowDoNotTellTheirPlace() {
        for (String kind : List.of("Rain", "Snow")) {
            Set<List<Float>> shown = new HashSet<>();
            int equal = 0;
            for (BlockPos pos : places(2_000)) {
                List<Float> vanilla = with(Look.OFF, () -> column(kind, pos, 1));
                assertEquals(vanilla, with(Look.OFF, () -> column(kind, pos, 1)));
                for (Look look : List.of(Look.NATURAL, Look.SAME)) {
                    List<Float> now = with(look, () -> column(kind, pos, 1));
                    equal += now.equals(vanilla) ? 1 : 0;
                    // The number vanilla makes from the coordinates has no part in it.
                    assertEquals(now, with(look, () -> column(kind, pos, 2)));
                    shown.add(now);
                }
            }
            assertTrue(equal < 5);
            assertTrue(shown.size() > 1_990);
        }
    }

    /** Vanilla's own formula, with nothing but its two numbers changed. */
    @Test
    void rainFallsAsInVanilla() {
        for (BlockPos pos : places(500)) {
            int x = pos.getX();
            int z = pos.getZ();
            int real = x * x * 3121 + x * 45238971 + z * z * 418711 + z * 13761 & 255;
            assertEquals(real, with(Look.OFF, () -> Disguise.rain(real, x, z)));
            for (Look look : Look.values()) {
                Disguise.look(look);
                RandomSource random = RandomSource.create(9);
                Disguise.column(random, x, z);
                float speed = 3 + random.nextFloat();
                assertEquals(List.of(0F, -(Disguise.rain(real, x, z) + 40 + 0.5F) / 32 * speed % 32), column("Rain", pos, 9));
            }
        }
    }

    /** How a column of rain or snow moves over its texture, with the random as the game hands it over. */
    private static List<Float> column(String kind, BlockPos pos, long seed) {
        try {
            Method method = WeatherEffectRenderer.class.getDeclaredMethod("create" + kind + "ColumnInstance",
                    RandomSource.class, long.class, int.class, int.class, int.class, int.class, int.class, float.class);
            method.setAccessible(true);
            Object column = method.invoke(blank(WeatherEffectRenderer.class), RandomSource.create(seed), 40L, pos.getX(), 60, 80, pos.getZ(), 0, 0.5F);
            List<Float> offsets = new ArrayList<>();
            for (RecordComponent part : column.getClass().getRecordComponents()) {
                if (part.getType() == float.class) {
                    part.getAccessor().setAccessible(true);
                    offsets.add((Float) part.getAccessor().invoke(column));
                }
            }
            return offsets;
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError(exception);
        }
    }

    @Test
    void bannersDoNotTellTheirPlace() {
        BannerRenderer renderer = blank(BannerRenderer.class);
        int[] counts = new int[100];
        int equal = 0;
        for (BlockPos pos : places(20_000)) {
            int real = Math.floorMod(pos.getX() * 7 + pos.getY() * 9 + pos.getZ() * 13, 100);
            assertEquals(real, with(Look.OFF, () -> wave(renderer, pos)));
            int shown = with(Look.NATURAL, () -> wave(renderer, pos));
            assertEquals(shown, with(Look.SAME, () -> wave(renderer, pos)));
            counts[Math.floorMod(shown - real, 100)]++;
            equal += shown == real ? 1 : 0;
        }
        // Whatever the real wave is, every other one is as likely.
        for (int count : counts) {
            assertEquals(200, count, 85);
        }
        assertEquals(200, equal, 85);
    }

    private static int wave(BannerRenderer renderer, BlockPos pos) {
        BannerRenderState state = renderer.createRenderState();
        renderer.extractRenderState(new BannerBlockEntity(pos, Blocks.BANNER.pick(DyeColor.RED).defaultBlockState()), state, 0, Vec3.ZERO, null);
        return Math.round(state.phase * 100);
    }

    /** Without the constructor, which wants a running game. */
    private static <T> T blank(Class<T> type) {
        try {
            return type.cast(ReflectionFactory.getReflectionFactory()
                    .newConstructorForSerialization(type, Object.class.getDeclaredConstructor()).newInstance());
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError(exception);
        }
    }

    /** What people do with a picture: compare the turned blocks with every place in an area. */
    @Test
    void hunterFindsVanillaOnly() {
        BlockPos base = new BlockPos(812, 64, -1290);
        assertEquals(List.of(base), with(Look.OFF, () -> hunt(base)));
        assertEquals(List.of(), with(Look.NATURAL, () -> hunt(base)));
        Disguise.look(Look.SAME);
        assertEquals(0, turn(Blocks.STONE.defaultBlockState(), base));
    }

    private static List<BlockPos> hunt(BlockPos base) {
        BlockState stone = Blocks.STONE.defaultBlockState();
        int[] picture = new int[25];
        for (int i = 0; i < picture.length; i++) {
            picture[i] = turn(stone, base.offset(i % 5, 0, i / 5));
        }
        // The hunter has a plain vanilla game.
        Disguise.look(Look.OFF);
        RandomSource random = new SingleThreadedRandomSource(0);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        List<BlockPos> found = new ArrayList<>();
        for (int x = -1500; x <= 1500; x++) {
            next:
            for (int z = -1500; z <= 1500; z++) {
                for (int i = 0; i < picture.length; i++) {
                    random.setSeed(stone.getSeed(pos.set(x + i % 5, base.getY(), z + i / 5)));
                    if (random.nextInt(4) != picture[i]) {
                        continue next;
                    }
                }
                found.add(new BlockPos(x, base.getY(), z));
            }
        }
        return found;
    }
}

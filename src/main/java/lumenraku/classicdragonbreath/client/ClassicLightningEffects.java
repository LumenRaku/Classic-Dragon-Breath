package lumenraku.classicdragonbreath.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import lumenraku.classicdragonbreath.ClassicDragonBreath;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Draws the 1.12.2 lightning in two layers: a purple glow (wisp_large) and a white core (wisp_small).
 * Bolts fade over 10 to 19 ticks, and long ones grow from start to end.
 * The width scales with camera distance, so bolts look about equally thick from afar.
 */
@Mod.EventBusSubscriber(modid = ClassicDragonBreath.MODID, value = Dist.CLIENT)
public final class ClassicLightningEffects {
    static final ResourceLocation OUTER_TEXTURE = new ResourceLocation(ClassicDragonBreath.MODID, "textures/effect/wisp_large.png");
    static final ResourceLocation INNER_TEXTURE = new ResourceLocation(ClassicDragonBreath.MODID, "textures/effect/wisp_small.png");
    private static final int OUTER_COLOR = 0xA929EE;
    private static final int INNER_COLOR = 0xFFFFFF;
    private static final int FADE_TIME = 20;
    /** Drops the oldest bolts beyond this limit. */
    private static final int MAX_BOLTS = 400;
    /** Keeps the width finite where a bolt almost folds back on itself. */
    private static final float MIN_SIN = 0.1F;

    private static final List<Bolt> BOLTS = new ArrayList<>();
    private static final Random RANDOM = new Random();

    private ClassicLightningEffects() {
    }

    private static final class Bolt {
        final List<LightningBoltShape.Segment> segments;
        final int maxAge;
        final int expandTime;
        int age;

        Bolt(List<LightningBoltShape.Segment> segments, int maxAge, int expandTime) {
            this.segments = segments;
            this.maxAge = maxAge;
            this.expandTime = expandTime;
            this.age = -expandTime;
        }
    }

    /** Adds a bolt between two points. Client side only. */
    public static void spawn(Vec3 from, Vec3 to) {
        List<LightningBoltShape.Segment> segments = LightningBoltShape.generate(from, to, RANDOM, ClassicLightningEffects::blockResistance);
        if (segments.isEmpty()) {
            return;
        }
        if (BOLTS.size() >= MAX_BOLTS) {
            BOLTS.remove(0);
        }
        int maxAge = (FADE_TIME + RANDOM.nextInt(FADE_TIME)) / 2;
        BOLTS.add(new Bolt(segments, maxAge, (int) from.distanceTo(to)));
    }

    /** Original rayTraceResistance: adds the blast resistance of the first block hit + 0.3. */
    private static float blockResistance(Vec3 from, Vec3 to, float previous) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || mc.player == null) {
            return previous;
        }
        BlockHitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player));
        if (hit.getType() != HitResult.Type.BLOCK) {
            return previous;
        }
        BlockState state = level.getBlockState(hit.getBlockPos());
        return state.isAir() ? previous : previous + state.getBlock().getExplosionResistance() + 0.3F;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            BOLTS.clear();
            return;
        }
        if (!mc.isPaused()) {
            BOLTS.removeIf(bolt -> ++bolt.age >= bolt.maxAge);
        }
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || BOLTS.isEmpty()) {
            return;
        }
        Vec3 camera = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        float partialTicks = event.getPartialTick();
        Matrix4f matrix = pose.last().pose();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        drawPass(matrix, camera, partialTicks, OUTER_TEXTURE, OUTER_COLOR, false);
        drawPass(matrix, camera, partialTicks, INNER_TEXTURE, INNER_COLOR, true);
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
    }

    private static void drawPass(Matrix4f matrix, Vec3 camera, float partialTicks, ResourceLocation texture, int color, boolean inner) {
        RenderSystem.setShaderTexture(0, texture);
        BufferBuilder buffer = Tesselator.getInstance().getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;
        for (Bolt bolt : BOLTS) {
            float age = bolt.age < 0 ? 0.0F : Math.min(1.0F, (bolt.age + partialTicks) / bolt.maxAge);
            float alpha = inner ? 1.0F - age * 0.5F : (1.0F - age) * 0.4F;
            // Long bolts grow from the start and disappear from the start at the end of their life.
            int half = bolt.expandTime / 2;
            int renderStart = half == 0 ? Integer.MIN_VALUE
                    : (int) ((half - bolt.maxAge + bolt.age) / (float) half * LightningBoltShape.MAIN_SEGMENTS);
            int renderEnd = bolt.expandTime == 0 ? Integer.MAX_VALUE
                    : (int) ((bolt.age + bolt.expandTime) / (float) bolt.expandTime * LightningBoltShape.MAIN_SEGMENTS);
            for (LightningBoltShape.Segment s : bolt.segments) {
                if (s.order() < renderStart || s.order() > renderEnd) {
                    continue;
                }
                // Original renderBolt: widens each segment along its joint so neighbors line up, with round caps at both ends.
                Vec3 start = s.start().subtract(camera);
                Vec3 end = s.end().subtract(camera);
                Vec3 dir = end.subtract(start);
                if (dir.lengthSqr() < 1.0E-12D) {
                    continue;
                }
                double width = 0.025D * (start.length() / 5.0D + 1.0D) * (1.0F + s.light()) * 0.5D;
                Vec3 side1 = start.cross(s.prevJoin());
                Vec3 side2 = start.cross(s.nextJoin());
                if (side1.lengthSqr() < 1.0E-12D || side2.lengthSqr() < 1.0E-12D) {
                    continue;
                }
                side1 = side1.normalize().scale(width / Math.max(s.sinPrev(), MIN_SIN));
                side2 = side2.normalize().scale(width / Math.max(s.sinNext(), MIN_SIN));
                int a = (int) (Math.max(0.0F, alpha) * s.light() * 255.0F);
                vertex(buffer, matrix, end.subtract(side2), 0.5F, 0.0F, r, g, b, a);
                vertex(buffer, matrix, start.subtract(side1), 0.5F, 0.0F, r, g, b, a);
                vertex(buffer, matrix, start.add(side1), 0.5F, 1.0F, r, g, b, a);
                vertex(buffer, matrix, end.add(side2), 0.5F, 1.0F, r, g, b, a);
                Vec3 cap = dir.normalize().scale(width);
                if (s.capEnd()) {
                    Vec3 round = end.add(cap);
                    vertex(buffer, matrix, round.subtract(side2), 0.0F, 0.0F, r, g, b, a);
                    vertex(buffer, matrix, end.subtract(side2), 0.5F, 0.0F, r, g, b, a);
                    vertex(buffer, matrix, end.add(side2), 0.5F, 1.0F, r, g, b, a);
                    vertex(buffer, matrix, round.add(side2), 0.0F, 1.0F, r, g, b, a);
                }
                if (s.capStart()) {
                    Vec3 round = start.subtract(cap);
                    vertex(buffer, matrix, start.subtract(side1), 0.5F, 0.0F, r, g, b, a);
                    vertex(buffer, matrix, round.subtract(side1), 0.0F, 0.0F, r, g, b, a);
                    vertex(buffer, matrix, round.add(side1), 0.0F, 1.0F, r, g, b, a);
                    vertex(buffer, matrix, start.add(side1), 0.5F, 1.0F, r, g, b, a);
                }
            }
        }
        Tesselator.getInstance().end();
    }

    private static void vertex(BufferBuilder buffer, Matrix4f matrix, Vec3 p, float u, float v, int r, int g, int b, int a) {
        buffer.vertex(matrix, (float) p.x, (float) p.y, (float) p.z).uv(u, v).color(r, g, b, a).endVertex();
    }
}

package lumenraku.classicdragonbreath.client;

import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Builds the shape of the 1.12.2 lightning, drawn by {@link ClassicLightningEffects}.
 * Starts with a straight line, then splits every segment in half 5 times and pushes the midpoint sideways.
 * Each split can add a branch with half the brightness, which is split further in later passes.
 * As in the original ParticleLightning, bolts end when they pass through too many blocks.
 */
public final class LightningBoltShape {
    /**
     * One segment of a bolt.
     * @param light    brightness: 1 for the main bolt, halved for every branch
     * @param order    index along the main bolt; branches use the index where they split off
     * @param branch   0 for the main bolt, otherwise the branch number
     * @param prevJoin joint direction shared with the previous segment, or its own direction if there is none
     * @param sinPrev  sine of half the angle to the previous segment, used to keep the width even at the joint
     * @param capStart draw a round cap at the start (no previous segment)
     * @param capEnd   draw a round cap at the end (no next segment)
     */
    public record Segment(Vec3 start, Vec3 end, float light, int order, int branch,
                          Vec3 prevJoin, float sinPrev, Vec3 nextJoin, float sinNext,
                          boolean capStart, boolean capEnd) {
    }

    /** Resistance added by the blocks along a segment. Returns previous if there are none. */
    @FunctionalInterface
    public interface Resistance {
        Resistance NONE = (from, to, previous) -> previous;

        float add(Vec3 from, Vec3 to, float previous);
    }

    /**
     * {offset relative to the length, branch chance, branch length factor, branch angle}.
     * The original passes the angle (45 to 60) as radians, so branches point in almost any direction.
     */
    private static final double[][] PASSES = {
            {1 / 1.5, 0.7, 0.7, 45},
            {1 / 4.0, 0.5, 0.8, 50},
            {1 / 15.0, 0.5, 0.9, 55},
            {1 / 30.0, 0.5, 1.0, 60},
            {1 / 60.0, 0.0, 0.0, 0},
    };
    /** Halved 5 times, so the main bolt has 2^5 = 32 segments. */
    public static final int MAIN_SEGMENTS = 1 << PASSES.length;

    private LightningBoltShape() {
    }

    private static final class Node {
        final Vec3 start;
        final Vec3 end;
        final float light;
        final int order;
        final int branch;
        Node prev;
        Node next;

        Node(Vec3 start, Vec3 end, float light, int order, int branch) {
            this.start = start;
            this.end = end;
            this.light = light;
            this.order = order;
            this.branch = branch;
        }

        Vec3 diff() {
            return end.subtract(start);
        }
    }

    public static List<Segment> generate(Vec3 from, Vec3 to, Random random) {
        return generate(from, to, random, Resistance.NONE);
    }

    public static List<Segment> generate(Vec3 from, Vec3 to, Random random, Resistance resistance) {
        double length = to.subtract(from).length();
        if (length < 1.0E-6D) {
            return new ArrayList<>();
        }
        List<Node> nodes = new ArrayList<>();
        nodes.add(new Node(from, to, 1.0F, 0, 0));
        Map<Integer, Integer> branchParent = new HashMap<>();
        int branches = 0;
        for (double[] pass : PASSES) {
            double amount = length * pass[0];
            double chance = pass[1];
            double branchLength = pass[2];
            double branchAngle = pass[3];
            List<Node> next = new ArrayList<>(nodes.size() * 3);
            for (Node s : nodes) {
                Node prev = s.prev;
                Vec3 diff = s.diff();
                Vec3 offset = randomPerpendicular(diff, random).scale((random.nextFloat() - 0.5F) * amount * 2.0D);
                Vec3 mid = s.start.add(diff.scale(0.5D)).add(offset);
                Node first = new Node(s.start, mid, s.light, s.order * 2, s.branch);
                Node second = new Node(mid, s.end, s.light, s.order * 2 + 1, s.branch);
                first.prev = prev;
                if (prev != null) {
                    prev.next = first;
                }
                second.prev = first;
                first.next = second;
                next.add(first);
                if (random.nextFloat() < chance) {
                    // Branch: continues past the second half, rotated around a random axis.
                    Vec3 secondDiff = second.diff();
                    if (secondDiff.lengthSqr() > 1.0E-12D) {
                        Vec3 axis = randomPerpendicular(secondDiff, random);
                        double angle = (random.nextFloat() * 0.66F + 0.33F) * branchAngle;
                        Vec3 twist = rotate(secondDiff, axis, angle).scale(branchLength);
                        Node split = new Node(mid, s.end.add(twist), s.light / 2.0F, second.order, ++branches);
                        split.prev = first;
                        branchParent.put(split.branch, s.branch);
                        next.add(split);
                    }
                }
                next.add(second);
                if (s.next != null) {
                    s.next.prev = second;
                }
            }
            nodes = next;
        }
        cutAtBlocks(nodes, branchParent, resistance);
        List<Segment> segments = new ArrayList<>(nodes.size());
        for (Node n : nodes) {
            segments.add(finish(n));
        }
        // Brightest first, as in the original.
        segments.sort((a, b) -> Float.compare(b.light(), a.light()));
        return segments;
    }

    /**
     * Original calculateCollisionAndDiffs: adds up block resistance and removes segments past 40 x brightness.
     * A branch is removed if the bolt already ended before its split point.
     */
    private static void cutAtBlocks(List<Node> nodes, Map<Integer, Integer> branchParent, Resistance resistance) {
        nodes.sort(Comparator.<Node>comparingInt(n -> n.branch).thenComparingInt(n -> n.order));
        Map<Integer, Integer> lastActive = new HashMap<>();
        int currentBranch = 0;
        int last = 0;
        float total = 0.0F;
        for (Node n : nodes) {
            if (n.branch > currentBranch) {
                lastActive.put(currentBranch, last);
                currentBranch = n.branch;
                last = lastActive.getOrDefault(branchParent.getOrDefault(n.branch, 0), 0);
                total = last < n.order ? 50.0F : 0.0F;
            }
            if (total < 40.0F * n.light) {
                total = resistance.add(n.start, n.end, total);
                last = n.order;
            }
        }
        lastActive.put(currentBranch, last);
        Iterator<Node> it = nodes.iterator();
        while (it.hasNext()) {
            Node n = it.next();
            if (n.order > lastActive.getOrDefault(n.branch, 0)) {
                it.remove();
            }
        }
    }

    private static Segment finish(Node n) {
        Vec3 dir = n.diff().normalize();
        Vec3 prevJoin = dir;
        float sinPrev = 1.0F;
        if (n.prev != null) {
            Vec3 prevDir = n.prev.diff().normalize();
            prevJoin = dir.add(prevDir).normalize();
            sinPrev = halfAngleSin(dir, prevDir.scale(-1));
        }
        Vec3 nextJoin = dir;
        float sinNext = 1.0F;
        if (n.next != null) {
            Vec3 nextDir = n.next.diff().normalize();
            nextJoin = dir.add(nextDir).normalize();
            sinNext = halfAngleSin(dir, nextDir.scale(-1));
        }
        return new Segment(n.start, n.end, n.light, n.order, n.branch,
                prevJoin, sinPrev, nextJoin, sinNext, n.prev == null, n.next == null);
    }

    private static float halfAngleSin(Vec3 a, Vec3 b) {
        double dot = Math.max(-1.0D, Math.min(1.0D, a.dot(b)));
        return (float) Math.sin(Math.acos(dot) / 2.0D);
    }

    /** A random unit vector perpendicular to dir. */
    private static Vec3 randomPerpendicular(Vec3 dir, Random random) {
        Vec3 axis = dir.normalize();
        Vec3 helper = Math.abs(axis.y) < 0.9D ? new Vec3(0, 1, 0) : new Vec3(1, 0, 0);
        Vec3 perpendicular = axis.cross(helper).normalize();
        return rotate(perpendicular, axis, random.nextFloat() * Math.PI * 2.0D);
    }

    /** Rodrigues rotation of v around the unit axis by angle radians. */
    private static Vec3 rotate(Vec3 v, Vec3 axis, double angle) {
        Vec3 k = axis.normalize();
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        return v.scale(cos).add(k.cross(v).scale(sin)).add(k.scale(k.dot(v) * (1.0D - cos)));
    }
}

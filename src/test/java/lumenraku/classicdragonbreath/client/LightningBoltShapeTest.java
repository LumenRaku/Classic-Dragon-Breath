package lumenraku.classicdragonbreath.client;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class LightningBoltShapeTest {
    private static final Vec3 FROM = new Vec3(0, 0, 0);
    private static final Vec3 TO = new Vec3(6, 2, 0);

    private static List<LightningBoltShape.Segment> mainPath(List<LightningBoltShape.Segment> all) {
        return all.stream().filter(s -> s.branch() == 0).sorted(Comparator.comparingInt(LightningBoltShape.Segment::order)).toList();
    }

    @Test
    void mainPathRunsUnbrokenFromStartToEnd() {
        List<LightningBoltShape.Segment> main = mainPath(LightningBoltShape.generate(FROM, TO, new Random(1)));
        assertEquals(LightningBoltShape.MAIN_SEGMENTS, main.size());
        assertEquals(0, main.get(0).start().distanceTo(FROM), 1e-9);
        assertEquals(0, main.get(main.size() - 1).end().distanceTo(TO), 1e-9);
        for (int i = 1; i < main.size(); i++) {
            assertEquals(0, main.get(i - 1).end().distanceTo(main.get(i).start()), 1e-9, "Gap at " + i);
        }
    }

    @Test
    void mainPathIsFullBrightAndBranchesAreDimmer() {
        List<LightningBoltShape.Segment> all = LightningBoltShape.generate(FROM, TO, new Random(2));
        assertTrue(all.stream().anyMatch(s -> s.branch() != 0), "No branches");
        for (LightningBoltShape.Segment s : all) {
            if (s.branch() == 0) {
                assertEquals(1.0F, s.light());
            } else {
                assertTrue(s.light() <= 0.5F, "Branch brightness " + s.light());
            }
        }
    }

    @Test
    void zigzagStaysNearTheStraightLine() {
        double length = TO.subtract(FROM).length();
        Vec3 dir = TO.subtract(FROM).normalize();
        for (LightningBoltShape.Segment s : mainPath(LightningBoltShape.generate(FROM, TO, new Random(3)))) {
            Vec3 p = s.end().subtract(FROM);
            double off = p.subtract(dir.scale(p.dot(dir))).length();
            assertTrue(off <= length * 1.04, "Too far from a straight line: " + off);
        }
    }

    @Test
    void sameSeedGivesSameBolt() {
        assertEquals(LightningBoltShape.generate(FROM, TO, new Random(7)), LightningBoltShape.generate(FROM, TO, new Random(7)));
    }

    @Test
    void zeroLengthGivesNothing() {
        assertTrue(LightningBoltShape.generate(FROM, FROM, new Random(1)).isEmpty());
    }

    @Test
    void mainPathJointsShareTheirBendDirection() {
        List<LightningBoltShape.Segment> main = mainPath(LightningBoltShape.generate(FROM, TO, new Random(4)));
        assertTrue(main.get(0).capStart());
        assertTrue(main.get(main.size() - 1).capEnd());
        for (int i = 1; i < main.size(); i++) {
            LightningBoltShape.Segment a = main.get(i - 1);
            LightningBoltShape.Segment b = main.get(i);
            assertFalse(a.capEnd(), "End cap in the middle: " + i);
            assertFalse(b.capStart(), "Start cap in the middle: " + i);
            assertEquals(0, a.nextJoin().distanceTo(b.prevJoin()), 1e-9, "Joint directions differ: " + i);
            assertEquals(a.sinNext(), b.sinPrev(), 1e-6F);
        }
    }

    @Test
    void blocksCutTheBoltShort() {
        // Segments crossing x > 3 count as passing through a hard block.
        LightningBoltShape.Resistance wall = (a, b, prev) -> Math.max(a.x, b.x) > 3 ? prev + 100 : prev;
        List<LightningBoltShape.Segment> main = mainPath(LightningBoltShape.generate(FROM, TO, new Random(5), wall));
        assertTrue(main.size() < LightningBoltShape.MAIN_SEGMENTS, "Not stopped by blocks");
        assertTrue(main.get(main.size() - 1).end().distanceTo(TO) > 0.5, "Drawn all the way to the end");
    }

    @Test
    void branchesCanBendFarFromTheMainPath() {
        // 1.12 passes the branch angle as radians, so branches point in any direction.
        double widest = 0;
        Vec3 mainDir = TO.subtract(FROM).normalize();
        for (int seed = 0; seed < 20; seed++) {
            java.util.Map<Integer, List<LightningBoltShape.Segment>> branches = new java.util.HashMap<>();
            for (LightningBoltShape.Segment s : LightningBoltShape.generate(FROM, TO, new Random(seed))) {
                if (s.branch() != 0) {
                    branches.computeIfAbsent(s.branch(), k -> new java.util.ArrayList<>()).add(s);
                }
            }
            for (List<LightningBoltShape.Segment> b : branches.values()) {
                b.sort(Comparator.comparingInt(LightningBoltShape.Segment::order));
                Vec3 d = b.get(b.size() - 1).end().subtract(b.get(0).start());
                if (d.length() > 0.5) {
                    widest = Math.max(widest, Math.toDegrees(Math.acos(d.normalize().dot(mainDir))));
                }
            }
        }
        assertTrue(widest > 140, "Branches do not spread enough: " + widest);
    }
}

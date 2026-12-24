package lumenraku.classicdragonbreath.compat;

import lumenraku.classicdragonbreath.breath.BreathElement;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class DragonFixChargesTest {
    @Test
    void dragonFixChargesAreRecognised() {
        assertEquals(BreathElement.FIRE, DragonFixCharges.elementOf(new ResourceLocation("iaf_dragons", "fire_dragon_charge")));
        assertEquals(BreathElement.ICE, DragonFixCharges.elementOf(new ResourceLocation("iaf_dragons", "ice_dragon_charge")));
        assertEquals(BreathElement.LIGHTNING, DragonFixCharges.elementOf(new ResourceLocation("iaf_dragons", "lightning_dragon_charge")));
    }

    @Test
    void otherEntitiesAreLeftAlone() {
        assertNull(DragonFixCharges.elementOf(new ResourceLocation("iceandfire", "fire_dragon_charge")));
        assertNull(DragonFixCharges.elementOf(new ResourceLocation("iaf_dragons", "something_else")));
    }
}

package com.logisim;

import com.logisim.model.*;
import com.logisim.persistence.CircuitJsonConverter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CircuitJsonRoundTripTest {
    @Test
    public void testModuleSerializationRoundTrip() {
        CircuitData cd = new CircuitData();
        SwitchComponent s = new SwitchComponent(); s.setName("S1"); s.setPosition(new Position(10,10));
        LedComponent l = new LedComponent(); l.setName("L1"); l.setPosition(new Position(200,10));
        ModuleComponent m = new ModuleComponent(); m.setName("MOD1"); m.setPosition(new Position(100,50)); m.setReferencedCircuitId(123L);
        cd.getComponents().add(s); cd.getComponents().add(l); cd.getComponents().add(m);
        Wire w = new Wire(); w.setSourceComponentId(s.getId()); w.setTargetComponentId(m.getId()); w.setSourceOutputIndex(0); w.setTargetInputIndex(0); cd.getWires().add(w);
        String json = CircuitJsonConverter.toJson(cd);
        CircuitData other = CircuitJsonConverter.fromJson(json);
        assertEquals(3, other.getComponents().size());
        boolean foundModule = false;
        for (Component c : other.getComponents()) {
            if (c instanceof ModuleComponent) {
                foundModule = true;
                assertEquals(123L, ((ModuleComponent) c).getReferencedCircuitId().longValue());
            }
        }
        assertTrue(foundModule, "ModuleComponent should be present after round-trip");
        assertEquals(1, other.getWires().size());
    }
}

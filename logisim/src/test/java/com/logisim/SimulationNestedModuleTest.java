package com.logisim;

import com.logisim.model.*;
import com.logisim.simulation.Simulator;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class SimulationNestedModuleTest {
    @Test
    public void testNestedModuleOrBehavior() {
        // referenced circuit (id = 999) - S1, S2 -> OR -> LED
        CircuitData rcd = new CircuitData();
        SwitchComponent rs1 = new SwitchComponent(); rs1.setName("RS1");
        SwitchComponent rs2 = new SwitchComponent(); rs2.setName("RS2");
        OrGate org = new OrGate(); org.setName("OR-REF");
        LedComponent rled = new LedComponent(); rled.setName("RLED");
        rcd.getComponents().add(rs1); rcd.getComponents().add(rs2); rcd.getComponents().add(org); rcd.getComponents().add(rled);
        Wire rw1 = new Wire(); rw1.setSourceComponentId(rs1.getId()); rw1.setTargetComponentId(org.getId()); rw1.setSourceOutputIndex(0); rw1.setTargetInputIndex(0); rcd.getWires().add(rw1);
        Wire rw2 = new Wire(); rw2.setSourceComponentId(rs2.getId()); rw2.setTargetComponentId(org.getId()); rw2.setSourceOutputIndex(0); rw2.setTargetInputIndex(1); rcd.getWires().add(rw2);
        Wire rw3 = new Wire(); rw3.setSourceComponentId(org.getId()); rw3.setTargetComponentId(rled.getId()); rw3.setSourceOutputIndex(0); rw3.setTargetInputIndex(0); rcd.getWires().add(rw3);

        // main circuit: S1, S2 -> MODULE(ref 999) -> LED
        CircuitData main = new CircuitData();
        SwitchComponent s1 = new SwitchComponent(); s1.setName("S1");
        SwitchComponent s2 = new SwitchComponent(); s2.setName("S2");
        ModuleComponent m = new ModuleComponent(); m.setName("MOD"); m.setReferencedCircuitId(999L);
        LedComponent led = new LedComponent(); led.setName("L1");
        main.getComponents().add(s1); main.getComponents().add(s2); main.getComponents().add(m); main.getComponents().add(led);
        Wire w1 = new Wire(); w1.setSourceComponentId(s1.getId()); w1.setTargetComponentId(m.getId()); w1.setSourceOutputIndex(0); w1.setTargetInputIndex(0); main.getWires().add(w1);
        Wire w2 = new Wire(); w2.setSourceComponentId(s2.getId()); w2.setTargetComponentId(m.getId()); w2.setSourceOutputIndex(0); w2.setTargetInputIndex(1); main.getWires().add(w2);
        Wire w3 = new Wire(); w3.setSourceComponentId(m.getId()); w3.setTargetComponentId(led.getId()); w3.setSourceOutputIndex(0); w3.setTargetInputIndex(0); main.getWires().add(w3);

        // loader mapping 999L -> rcd
        java.util.function.Function<Long, CircuitData> loader = id -> id == 999L ? rcd : null;
        Simulator sim = new Simulator(main, loader);
        // test truth table for OR
        boolean[] cases = new boolean[]{false, false, true, true, false};
        // enumerate combinations
        java.util.List<Simulator.TruthRow> table = sim.generateTruthTable();
        assertEquals(4, table.size());
        assertArrayEquals(new boolean[]{false}, table.get(0).outputs); // 00
        assertArrayEquals(new boolean[]{true}, table.get(1).outputs); // 01
        assertArrayEquals(new boolean[]{true}, table.get(2).outputs); // 10
        assertArrayEquals(new boolean[]{true}, table.get(3).outputs); // 11 -> true
    }
}

package com.logisim;

import com.logisim.model.*;
import com.logisim.simulation.Simulator;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SimulationTest {
    @Test
    public void testAndGateTruthTable() {
        CircuitData cd = new CircuitData();

        SwitchComponent s1 = new SwitchComponent();
        s1.setName("S1");
        s1.setPosition(new Position(10, 10));

        SwitchComponent s2 = new SwitchComponent();
        s2.setName("S2");
        s2.setPosition(new Position(10, 80));

        AndGate g = new AndGate();
        g.setName("AND1");
        g.setPosition(new Position(200, 45));

        LedComponent led = new LedComponent();
        led.setName("LED1");
        led.setPosition(new Position(350, 45));

        cd.getComponents().add(s1);
        cd.getComponents().add(s2);
        cd.getComponents().add(g);
        cd.getComponents().add(led);

        Wire w1 = new Wire();
        w1.setSourceComponentId(s1.getId());
        w1.setTargetComponentId(g.getId());
        w1.setSourceOutputIndex(0);
        w1.setTargetInputIndex(0);
        cd.getWires().add(w1);

        Wire w2 = new Wire();
        w2.setSourceComponentId(s2.getId());
        w2.setTargetComponentId(g.getId());
        w2.setSourceOutputIndex(0);
        w2.setTargetInputIndex(1);
        cd.getWires().add(w2);

        Wire w3 = new Wire();
        w3.setSourceComponentId(g.getId());
        w3.setTargetComponentId(led.getId());
        w3.setSourceOutputIndex(0);
        w3.setTargetInputIndex(0);
        cd.getWires().add(w3);

        Simulator sim = new Simulator(cd);
        List<Simulator.TruthRow> table = sim.generateTruthTable();
        assertEquals(4, table.size());
        // check outputs: last column should be AND output
        assertArrayEquals(new boolean[]{false}, table.get(0).outputs); // 00
        assertArrayEquals(new boolean[]{false}, table.get(1).outputs); // 01
        assertArrayEquals(new boolean[]{false}, table.get(2).outputs); // 10
        assertArrayEquals(new boolean[]{true }, table.get(3).outputs); // 11
    }
}

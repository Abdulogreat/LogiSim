package com.logisim;

import com.logisim.model.*;
import com.logisim.simulation.Simulator;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class SimulationExpressionTest {
    @Test
    public void testOrExpression() {
        CircuitData cd = new CircuitData();

        SwitchComponent s1 = new SwitchComponent(); s1.setName("I0"); s1.setPosition(new Position(10,10));
        SwitchComponent s2 = new SwitchComponent(); s2.setName("I1"); s2.setPosition(new Position(10,70));
        OrGate g = new OrGate(); g.setName("OR1"); g.setPosition(new Position(200,40));
        LedComponent led = new LedComponent(); led.setName("LED1"); led.setPosition(new Position(350,40));
        cd.getComponents().add(s1); cd.getComponents().add(s2); cd.getComponents().add(g); cd.getComponents().add(led);
        Wire w1 = new Wire(); w1.setSourceComponentId(s1.getId()); w1.setTargetComponentId(g.getId()); w1.setSourceOutputIndex(0); w1.setTargetInputIndex(0); cd.getWires().add(w1);
        Wire w2 = new Wire(); w2.setSourceComponentId(s2.getId()); w2.setTargetComponentId(g.getId()); w2.setSourceOutputIndex(0); w2.setTargetInputIndex(1); cd.getWires().add(w2);
        Wire w3 = new Wire(); w3.setSourceComponentId(g.getId()); w3.setTargetComponentId(led.getId()); w3.setSourceOutputIndex(0); w3.setTargetInputIndex(0); cd.getWires().add(w3);
        Simulator sim = new Simulator(cd);
        Map<String, String> exprs = sim.generateExpressions();
        assertEquals(1, exprs.size());
        String expr = exprs.values().iterator().next();
        // expression should contain both variable names and OR terms
        assertTrue(expr.contains("I0") && expr.contains("I1"));
        assertTrue(expr.contains("|") || expr.contains("|"));
        // simple sanity check - OR should not be always false
        assertFalse(expr.equals("0"));
    }
}

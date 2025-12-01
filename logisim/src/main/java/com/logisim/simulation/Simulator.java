package com.logisim.simulation;

import com.logisim.model.*;
import com.logisim.persistence.CircuitDao;
import com.logisim.persistence.CircuitJsonConverter;
import com.logisim.model.Circuit;
import java.sql.SQLException;

import java.util.*;

public class Simulator {
    private CircuitData data;
    private CircuitDao circuitDao;
    private java.util.function.Function<Long, CircuitData> loader;
    private int maxDepth = 5;

    public Simulator(CircuitData data) {
        this(data, id -> {
            try {
                Circuit c = new CircuitDao().findById(id);
                if (c == null) return null;
                return CircuitJsonConverter.fromJson(c.getData());
            } catch (SQLException e) {
                return null;
            }
        });
    }

    public Simulator(CircuitData data, java.util.function.Function<Long, CircuitData> loader) {
        this.data = data;
        this.loader = loader;
    }

    public void setSwitchState(String componentId, boolean state) {
        for (Component c : data.getComponents()) {
            if (c instanceof SwitchComponent && c.getId().equals(componentId)) {
                ((SwitchComponent) c).setOn(state);
                break;
            }
        }
    }

    public Map<String, Boolean> simulate() {
        Map<String, boolean[]> outMap = new HashMap<>();

        // Map component ID to its input values
        Map<String, boolean[]> inputs = new HashMap<>();
        // Compute max input index sizes from wires
        Map<String, Integer> maxIdx = new HashMap<>();
        for (Wire w : data.getWires()) {
            int idx = w.getTargetInputIndex();
            if (idx >= 0) maxIdx.put(w.getTargetComponentId(), Math.max(maxIdx.getOrDefault(w.getTargetComponentId(), -1), idx));
        }

        // Initialize input arrays
        for (Component c : data.getComponents()) {
            int size = Math.max(c.getInputCount(), maxIdx.getOrDefault(c.getId(), -1) + 1);
            inputs.put(c.getId(), new boolean[Math.max(0, size)]);
        }

        // Helper: set outputs to map
        for (int iteration = 0; iteration < data.getComponents().size() * 3; iteration++) {
            boolean changed = false;
            for (Component c : data.getComponents()) {
                boolean[] inVals = inputs.get(c.getId());
                boolean[] outVals = evaluateComponentOutputs(c, inVals);
    

                // propagate outputs along wires
                for (Wire w : data.getWires()) {
                    if (w.getSourceComponentId().equals(c.getId())) {
                        // target input array
                        boolean[] targetInput = inputs.get(w.getTargetComponentId());
                        int index = w.getTargetInputIndex();
                        if (targetInput != null && index >= 0 && index < targetInput.length) {
                            boolean prev = targetInput[index];
                            boolean newVal = (outVals != null && w.getSourceOutputIndex() < outVals.length) ? outVals[w.getSourceOutputIndex()] : false;
                            if (prev != newVal) {
                                targetInput[index] = newVal;
                                changed = true;
                            }
                        }
                    }
                }
            }
            if (!changed) break;
        }

        // collect LED states
        Map<String, Boolean> results = new LinkedHashMap<>();
        for (Component c : data.getComponents()) {
            if (c instanceof LedComponent) {
                // get its input
                boolean[] inVals = inputs.get(c.getId());
                ((LedComponent) c).evaluate(inVals); // update led state
                results.put(c.getId(), ((LedComponent) c).isLit());
            }
        }
        return results;
    }

    public Map<String, boolean[]> evaluateAllOutputs() {
        Map<String, boolean[]> out = new LinkedHashMap<>();
        // run simulation
        simulate();
        for (Component c : data.getComponents()) {
            boolean[] inputs = new boolean[c.getInputCount()];
            boolean[] outputs = evaluateComponentOutputs(c, inputs);
            out.put(c.getId(), outputs);
        }
        return out;
    }

    private boolean[] evaluateComponentOutputs(Component c, boolean[] inVals) {
        if (c instanceof ModuleComponent) {
            ModuleComponent mc = (ModuleComponent) c;
            Long ref = mc.getReferencedCircuitId();
            if (ref != null && loader != null) {
                try {
                    CircuitData rcd = loader.apply(ref);
                    if (rcd != null) {
                        // map inVals to switches in rcd
                        List<SwitchComponent> switches = new ArrayList<>();
                        List<LedComponent> leds = new ArrayList<>();
                        for (Component rc : rcd.getComponents()) {
                            if (rc instanceof SwitchComponent) switches.add((SwitchComponent) rc);
                            if (rc instanceof LedComponent) leds.add((LedComponent) rc);
                        }
                        // set switches
                        for (int i = 0; i < switches.size(); i++) {
                            boolean val = (inVals != null && i < inVals.length) ? inVals[i] : false;
                            switches.get(i).setOn(val);
                        }
                        // run a nested simulator
                        Simulator nested = new Simulator(rcd, loader);
                        Map<String, Boolean> nestedLeds = nested.simulate();
                        boolean[] outVals = new boolean[leds.size()];
                        for (int i = 0; i < leds.size(); i++) outVals[i] = nestedLeds.getOrDefault(leds.get(i).getId(), false);
                        return outVals;
                    }
                } catch (Exception ex) {
                    // fallback
                }
            }
        }
        return c.evaluate(inVals);
    }

    // Generate truth table: list of input combinations and output readings
    public List<TruthRow> generateTruthTable() {
        // find input switches
        List<SwitchComponent> inputsList = new ArrayList<>();
        for (Component c : data.getComponents()) {
            if (c instanceof SwitchComponent) inputsList.add((SwitchComponent)c);
        }
        List<LedComponent> outputsList = new ArrayList<>();
        for (Component c : data.getComponents()) {
            if (c instanceof LedComponent) outputsList.add((LedComponent)c);
        }

        List<TruthRow> table = new ArrayList<>();
        int n = inputsList.size();
        int rows = 1 << n;
        for (int r = 0; r < rows; r++) {
            // set inputs
            for (int i = 0; i < n; i++) {
                boolean val = ((r >> i) & 1) == 1;
                inputsList.get(i).setOn(val);
            }
            // re-run sim
            CircuitData snapshot = data;
            Simulator sim = new Simulator(snapshot, loader);
            Map<String, Boolean> leds = sim.simulate();
            boolean[] outVals = new boolean[outputsList.size()];
            for (int i = 0; i < outputsList.size(); i++) outVals[i] = leds.getOrDefault(outputsList.get(i).getId(), false);
            boolean[] inVals = new boolean[n];
            for (int i = 0; i < n; i++) inVals[i] = inputsList.get(i).isOn();
            table.add(new TruthRow(inVals, outVals));
        }
        return table;
    }

    public Map<String, String> generateExpressions() {
        List<TruthRow> table = generateTruthTable();
        // collect switch names in the same order
        List<SwitchComponent> inputsList = new ArrayList<>();
        for (Component c : data.getComponents()) if (c instanceof SwitchComponent) inputsList.add((SwitchComponent)c);
        List<LedComponent> outputsList = new ArrayList<>();
        for (Component c : data.getComponents()) if (c instanceof LedComponent) outputsList.add((LedComponent)c);
        Map<String, String> res = new LinkedHashMap<>();
        int nInputs = inputsList.size();
        for (int outIdx=0; outIdx<outputsList.size(); outIdx++) {
            StringBuilder expr = new StringBuilder();
            boolean firstClause = true;
            for (TruthRow row : table) {
                if (row.outputs[outIdx]) {
                    // construct clause for this minterm
                    StringBuilder clause = new StringBuilder();
                    for (int i = 0; i < nInputs; i++) {
                        String name = inputsList.get(i).getName() == null || inputsList.get(i).getName().isBlank() ? "I" + i : inputsList.get(i).getName();
                        boolean val = row.inputs[i];
                        if (clause.length() > 0) clause.append(" & ");
                        clause.append(val ? name : "!" + name);
                    }
                    if (!firstClause) expr.append(" | ");
                    expr.append("(").append(clause).append(")");
                    firstClause = false;
                }
            }
            if (expr.length() == 0) expr.append("0");
            String outName = outputsList.get(outIdx).getName() == null || outputsList.get(outIdx).getName().isBlank() ? outputsList.get(outIdx).getId() : outputsList.get(outIdx).getName();
            res.put(outName, expr.toString());
        }
        return res;
    }

    public static class TruthRow {
        public final boolean[] inputs;
        public final boolean[] outputs;
        public TruthRow(boolean[] inputs, boolean[] outputs) {
            this.inputs = inputs;
            this.outputs = outputs;
        }
    }
}

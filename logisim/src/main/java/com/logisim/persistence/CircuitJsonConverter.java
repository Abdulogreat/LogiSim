package com.logisim.persistence;

import com.google.gson.*;
import com.logisim.model.*;

import java.lang.reflect.Type;

public class CircuitJsonConverter {
    private static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(Component.class, new ComponentAdapter())
            .registerTypeAdapter(Position.class, new PositionAdapter())
            .create();

    public static String toJson(CircuitData data) {
        return GSON.toJson(data);
    }

    public static CircuitData fromJson(String json) {
        if (json == null || json.isBlank()) return new CircuitData();
        return GSON.fromJson(json, CircuitData.class);
    }

    static class PositionAdapter implements JsonSerializer<Position>, JsonDeserializer<Position> {
        @Override
        public JsonElement serialize(Position src, Type typeOfSrc, JsonSerializationContext context) {
            JsonObject o = new JsonObject();
            o.addProperty("x", src.getX());
            o.addProperty("y", src.getY());
            return o;
        }

        @Override
        public Position deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            JsonObject o = json.getAsJsonObject();
            return new Position(o.get("x").getAsInt(), o.get("y").getAsInt());
        }
    }

    static class ComponentAdapter implements JsonSerializer<Component>, JsonDeserializer<Component> {
        @Override
        public JsonElement serialize(Component src, Type typeOfSrc, JsonSerializationContext context) {
            JsonObject o = new JsonObject();
            o.addProperty("id", src.getId());
            o.addProperty("type", src.getClass().getSimpleName());
            o.addProperty("name", src.getName());
            o.add("position", context.serialize(src.getPosition()));
            o.addProperty("inputCount", src.getInputCount());
            o.addProperty("outputCount", src.getOutputCount());
            if (src instanceof SwitchComponent) {
                o.addProperty("state", ((SwitchComponent) src).isOn());
            }
            if (src instanceof LedComponent) {
                o.addProperty("lit", ((LedComponent) src).isLit());
            }
            return o;
        }

        @Override
        public Component deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            JsonObject o = json.getAsJsonObject();
            String type = o.get("type").getAsString();
            Component c;
            switch (type) {
                case "AndGate": c = new AndGate(); break;
                case "OrGate": c = new OrGate(); break;
                case "NotGate": c = new NotGate(); break;
                case "XorGate": c = new XorGate(); break;
                case "SwitchComponent": c = new SwitchComponent(); break;
                case "LedComponent": c = new LedComponent(); break;
                default: c = new SwitchComponent(); break; // fallback
            }
            c.setId(o.get("id").getAsString());
            if (o.has("name")) c.setName(o.get("name").getAsString());
            c.setPosition(context.deserialize(o.get("position"), Position.class));
            c.setInputCount(o.get("inputCount").getAsInt());
            c.setOutputCount(o.get("outputCount").getAsInt());
            if (c instanceof SwitchComponent && o.has("state")) ((SwitchComponent) c).setOn(o.get("state").getAsBoolean());
            if (c instanceof LedComponent && o.has("lit")) ((LedComponent) c).setLit(o.get("lit").getAsBoolean());
            return c;
        }
    }
}

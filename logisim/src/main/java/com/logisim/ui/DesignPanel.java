package com.logisim.ui;

import com.logisim.model.*;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class DesignPanel extends JPanel {
    private CircuitData data;
    private String tool = "SELECT"; // OR, AND, NOT, XOR, SWITCH, LED, CONNECT
    private String connectSourceId = null;
    private int connectSourceOutputIndex = -1;
    private CircuitSelectionListener selectionListener;
    private com.logisim.model.Component draggingComponent = null;
    private int dragOffsetX = 0;
    private int dragOffsetY = 0;

    public DesignPanel(CircuitData data) {
        this.data = data;
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(600, 400));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleClick(e);
            }
        });
        // add drag support
        addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (draggingComponent == null) return;
                draggingComponent.getPosition().setX(e.getX() - dragOffsetX);
                draggingComponent.getPosition().setY(e.getY() - dragOffsetY);
                repaint();
            }
        });
        addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                for (com.logisim.model.Component c : data.getComponents()) {
                    if (hit(c, e.getX(), e.getY())) {
                        draggingComponent = c;
                        var p = c.getPosition();
                        dragOffsetX = e.getX() - p.getX();
                        dragOffsetY = e.getY() - p.getY();
                        break;
                    }
                }
            }
            public void mouseReleased(MouseEvent e) { draggingComponent = null; }
        });
    }

    public void setTool(String tool) { this.tool = tool; connectSourceId = null; }

    public void setSelectionListener(CircuitSelectionListener l) { this.selectionListener = l; }

    public void setDefaultWireColor(String hex) { this.defaultWireColor = hex; }

    private void handleClick(MouseEvent e) {
        int x = e.getX();
        int y = e.getY();
                if ("SELECT".equals(tool)) {
            // check if clicked on a wire
            for (Wire w : data.getWires()) {
                com.logisim.model.Component s = findById(w.getSourceComponentId());
                com.logisim.model.Component t = findById(w.getTargetComponentId());
                if (s == null || t == null) continue;
                Position ps = s.getPosition();
                Position pt = t.getPosition();
                // distance from point to line
                double dist = ptSegDist(ps.getX()+40, ps.getY()+20, pt.getX()+0, pt.getY()+20, x, y);
                if (dist <= 6) {
                    Color newColor = JColorChooser.showDialog(this, "Choose wire color", Color.decode(w.getColor()));
                    if (newColor != null) {
                        String hex = String.format("#%02x%02x%02x", newColor.getRed(), newColor.getGreen(), newColor.getBlue());
                        w.setColor(hex);
                        repaint();
                    }
                    return;
                }
            }
            // maybe toggle switch
            for (com.logisim.model.Component c : data.getComponents()) {
                if (hit(c, x, y) && c instanceof SwitchComponent) {
                    ((SwitchComponent) c).setOn(!((SwitchComponent) c).isOn());
                    repaint();
                    break;
                }
                if (hit(c, x, y) && selectionListener != null) selectionListener.onSelect(c);
            }
        } else if ("CONNECT".equals(tool)) {
            // check if clicked on a pin (input or output)
            Pin pin = findPinAt(x, y);
            if (pin != null) {
                if (!pin.isInput) {
                    // clicked an output pin -> set as source
                    connectSourceId = pin.componentId;
                    connectSourceOutputIndex = pin.index;
                } else if (pin.isInput && connectSourceId != null) {
                    // clicked an input pin -> create wire from source to this target
                    Wire w = new Wire();
                    w.setSourceComponentId(connectSourceId);
                    w.setSourceOutputIndex(connectSourceOutputIndex >= 0 ? connectSourceOutputIndex : 0);
                    w.setTargetComponentId(pin.componentId);
                    w.setTargetInputIndex(pin.index);
                    w.setColor(defaultWireColor);
                    data.getWires().add(w);
                    connectSourceId = null;
                    connectSourceOutputIndex = -1;
                    repaint();
                }
            }
        } else {
            // Place a new component at location
            com.logisim.model.Component c = null;
            switch (tool) {
                case "AND": c = new AndGate(); break;
                case "OR": c = new OrGate(); break;
                case "NOT": c = new NotGate(); break;
                case "XOR": c = new XorGate(); break;
                case "SWITCH": c = new SwitchComponent(); break;
                case "LED": c = new LedComponent(); break;
                case "MODULE": c = new com.logisim.model.ModuleComponent(); break;
            }
            if (c != null) {
                c.setPosition(new Position(x, y));
                data.getComponents().add(c);
                repaint();
            }
        }
        if ("DELETE".equals(tool)) {
            // first try to delete a wire close to click
            for (int i=0;i<data.getWires().size();i++) {
                Wire w = data.getWires().get(i);
                com.logisim.model.Component s = findById(w.getSourceComponentId());
                com.logisim.model.Component t = findById(w.getTargetComponentId());
                if (s == null || t == null) continue;
                Position ps = s.getPosition(); Position pt = t.getPosition();
                double dist = ptSegDist(ps.getX()+40, ps.getY()+20, pt.getX()+0, pt.getY()+20, x, y);
                if (dist <= 6) {
                    data.getWires().remove(i);
                    repaint();
                    return;
                }
            }
            // delete a component at the clicked position
            for (int i=0;i<data.getComponents().size();i++) {
                com.logisim.model.Component c = data.getComponents().get(i);
                if (hit(c, x, y)) {
                    // remove wires referencing this component
                    data.getWires().removeIf(w -> w.getSourceComponentId().equals(c.getId()) || w.getTargetComponentId().equals(c.getId()));
                    data.getComponents().remove(i);
                    repaint();
                    break;
                }
            }
            return;
        }
    }

    private boolean hit(com.logisim.model.Component c, int x, int y) {
        Position p = c.getPosition();
        int w = 80, h = 40;
        return x >= p.getX() && x <= p.getX() + w && y >= p.getY() && y <= p.getY() + h;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        // draw wires
        for (Wire w : data.getWires()) {
            com.logisim.model.Component s = findById(w.getSourceComponentId());
            com.logisim.model.Component t = findById(w.getTargetComponentId());
            if (s == null || t == null) continue;
            Position ps = s.getPosition();
            Position pt = t.getPosition();
            g2.setColor(Color.decode(w.getColor()));
            g2.setStroke(new BasicStroke(2));
            g2.drawLine(ps.getX() + 40, ps.getY() + 20, pt.getX() + 0, pt.getY() + 20);
        }
        // draw components
        for (com.logisim.model.Component c : data.getComponents()) {
            Position p = c.getPosition();
            int w = 80, h = 40;
            g2.setColor(Color.LIGHT_GRAY);
            
            // Draw gate shape based on type
            if (c instanceof AndGate) {
                drawAndGate(g2, p.getX(), p.getY(), w, h);
            } else if (c instanceof OrGate) {
                drawOrGate(g2, p.getX(), p.getY(), w, h);
            } else if (c instanceof NotGate) {
                drawNotGate(g2, p.getX(), p.getY(), w, h);
            } else if (c instanceof XorGate) {
                drawXorGate(g2, p.getX(), p.getY(), w, h);
            } else {
                // Default rectangle for other components
                g2.fillRect(p.getX(), p.getY(), w, h);
                g2.setColor(Color.BLACK);
                g2.drawRect(p.getX(), p.getY(), w, h);
            }
            
            g2.setColor(Color.BLACK);
            g2.drawString(c.getName(), p.getX()+10, p.getY()+20);
            // draw input pins on the left side
            int inCount = c.getInputCount();
            for (int i=0;i<inCount;i++) {
                var pt = getInputPinPosition(p, i, inCount);
                g2.setColor(Color.BLUE);
                g2.fillOval(pt.x-4, pt.y-4, 8, 8);
            }
            // draw output pins on the right side
            int outCount = c.getOutputCount();
            for (int i=0;i<outCount;i++) {
                var pt = getOutputPinPosition(p, i, outCount);
                g2.setColor(Color.GREEN.darker());
                g2.fillOval(pt.x-4, pt.y-4, 8, 8);
            }
            if (c instanceof SwitchComponent) {
                boolean on = ((SwitchComponent)c).isOn();
                g2.setColor(on ? Color.GREEN : Color.RED);
                g2.fillOval(p.getX()+60, p.getY()+10, 12, 12);
            }
            if (c instanceof LedComponent) {
                boolean lit = ((LedComponent)c).isLit();
                g2.setColor(lit ? Color.YELLOW : Color.DARK_GRAY);
                g2.fillOval(p.getX()+60, p.getY()+10, 12, 12);
            }
        }
    }

    private com.logisim.model.Component findById(String id) {
        for (com.logisim.model.Component c : data.getComponents()) if (c.getId().equals(id)) return c;
        return null;
    }

    private Pin findPinAt(int x, int y) {
        for (com.logisim.model.Component c : data.getComponents()) {
            Position p = c.getPosition();
            int inCount = c.getInputCount();
            for (int i=0;i<inCount;i++) {
                var pt = getInputPinPosition(p, i, inCount);
                double d = Math.hypot(pt.x - x, pt.y - y);
                if (d <= 6) return new Pin(c.getId(), true, i);
            }
            int outCount = c.getOutputCount();
            for (int i=0;i<outCount;i++) {
                var pt = getOutputPinPosition(p, i, outCount);
                double d = Math.hypot(pt.x - x, pt.y - y);
                if (d <= 6) return new Pin(c.getId(), false, i);
            }
        }
        return null;
    }

    private static class Pin { String componentId; boolean isInput; int index; Pin(String id, boolean isIn, int index) { this.componentId = id; this.isInput = isIn; this.index = index; }}

    private Point getInputPinPosition(Position p, int index, int count) {
        int h = 40; // component height
        int x = p.getX();
        int gap = count > 1 ? h / (count + 1) : h/2;
        int y = p.getY() + (index+1)*gap;
        return new Point(x, y);
    }

    private Point getOutputPinPosition(Position p, int index, int count) {
        int w = 80; int h = 40;
        int x = p.getX() + w;
        int gap = count > 1 ? h / (count + 1) : h/2;
        int y = p.getY() + (index+1)*gap;
        return new Point(x, y);
    }

    private String defaultWireColor = "#000000";

    private double ptSegDist(int x1, int y1, int x2, int y2, int px, int py) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        if (dx == 0 && dy == 0) {
            dx = px - x1;
            dy = py - y1;
            return Math.sqrt(dx*dx + dy*dy);
        }
        double t = ((px - x1) * dx + (py - y1) * dy) / (dx*dx + dy*dy);
        if (t < 0) t = 0;
        else if (t > 1) t = 1;
        double projx = x1 + t*dx;
        double projy = y1 + t*dy;
        dx = px - projx;
        dy = py - projy;
        return Math.sqrt(dx*dx + dy*dy);
    }

    public String exportAsImage(File f) throws IOException {
        BufferedImage img = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = img.createGraphics();
        paint(g2);
        g2.dispose();
        ImageIO.write(img, "png", f);
        return f.getAbsolutePath();
    }

    public void loadFromCircuit(CircuitData newData) {
        this.data = newData;
        repaint();
    }

    public CircuitData getCircuitData() { return data; }

    // Draw AND gate shape
    private void drawAndGate(Graphics2D g2, int x, int y, int w, int h) {
        // Draw the AND gate: rectangle on left + semicircle on right
        g2.setColor(Color.LIGHT_GRAY);
        g2.fillRect(x, y, w / 2, h);
        
        // Draw arc for right side
        g2.fillArc(x + w / 2 - 10, y, 20, h, -90, 180);
        
        g2.setColor(Color.BLACK);
        g2.drawRect(x, y, w / 2, h);
        g2.drawArc(x + w / 2 - 10, y, 20, h, -90, 180);
    }

    // Draw OR gate shape
    private void drawOrGate(Graphics2D g2, int x, int y, int w, int h) {
        // Draw the OR gate: curved left side + pointed right side
        g2.setColor(Color.LIGHT_GRAY);
        
        // Create path for OR gate
        java.awt.geom.Path2D.Float path = new java.awt.geom.Path2D.Float();
        path.moveTo(x + 10, y);
        path.lineTo(x + w - 15, y);
        path.quadTo(x + w, y + h / 2, x + w - 15, y + h);
        path.lineTo(x + 10, y + h);
        path.quadTo(x, y + h / 2, x + 10, y);
        path.closePath();
        
        g2.fill(path);
        g2.setColor(Color.BLACK);
        g2.draw(path);
    }

    // Draw NOT gate shape (triangle with bubble)
    private void drawNotGate(Graphics2D g2, int x, int y, int w, int h) {
        g2.setColor(Color.LIGHT_GRAY);
        
        // Triangle pointing right
        int[] xPoints = {x, x, x + w - 8};
        int[] yPoints = {y, y + h, y + h / 2};
        g2.fillPolygon(xPoints, yPoints, 3);
        
        g2.setColor(Color.BLACK);
        g2.drawPolygon(xPoints, yPoints, 3);
        
        // Bubble on output
        g2.fillOval(x + w - 8, y + h / 2 - 4, 8, 8);
        g2.drawOval(x + w - 8, y + h / 2 - 4, 8, 8);
    }

    // Draw XOR gate shape
    private void drawXorGate(Graphics2D g2, int x, int y, int w, int h) {
        g2.setColor(Color.LIGHT_GRAY);
        
        // Create path for XOR gate (like OR but with extra curve on left)
        java.awt.geom.Path2D.Float path = new java.awt.geom.Path2D.Float();
        path.moveTo(x + 15, y);
        path.lineTo(x + w - 15, y);
        path.quadTo(x + w, y + h / 2, x + w - 15, y + h);
        path.lineTo(x + 15, y + h);
        path.quadTo(x + 5, y + h / 2, x + 15, y);
        path.closePath();
        
        g2.fill(path);
        g2.setColor(Color.BLACK);
        g2.draw(path);
        
        // Draw extra line on input side to distinguish XOR
        g2.drawArc(x, y - 5, 20, h + 10, -90, 180);
    }

    public interface CircuitSelectionListener {
        void onSelect(com.logisim.model.Component c);
    }
}

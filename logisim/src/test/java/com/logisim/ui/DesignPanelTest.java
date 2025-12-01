package com.logisim.ui;

import com.logisim.model.CircuitData;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DesignPanelTest {

    @Test
    public void testPtSegDistSimple() throws Exception {
        DesignPanel dp = new DesignPanel(new CircuitData());
        Method m = DesignPanel.class.getDeclaredMethod("ptSegDist", int.class, int.class, int.class, int.class, int.class, int.class);
        m.setAccessible(true);
        double d = (double) m.invoke(dp, 0, 0, 10, 0, 5, 3);
        assertEquals(3.0, d, 0.0001);
    }

    @Test
    public void testPtSegDistDegenerate() throws Exception {
        DesignPanel dp = new DesignPanel(new CircuitData());
        Method m = DesignPanel.class.getDeclaredMethod("ptSegDist", int.class, int.class, int.class, int.class, int.class, int.class);
        m.setAccessible(true);
        double d = (double) m.invoke(dp, 0, 0, 0, 0, 1, 1);
        assertEquals(Math.sqrt(2.0), d, 0.0001);
    }
}

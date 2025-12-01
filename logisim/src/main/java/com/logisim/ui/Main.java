package com.logisim.ui;

import com.logisim.model.Circuit;
import com.logisim.model.Project;
import com.logisim.persistence.CircuitDao;
import com.logisim.persistence.ProjectDao;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.List;

public class Main {

    private JFrame frame;
    private DefaultListModel<Project> projectModel;
    private JList<Project> projectList;
    private DefaultListModel<Circuit> circuitModel;
    private JList<Circuit> circuitList;
    private JTextArea circuitArea;
    private com.logisim.ui.DesignPanel designPanel;

    private ProjectDao projectDao = new ProjectDao();
    private CircuitDao circuitDao = new CircuitDao();

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().createAndShowGUI());
    }

    private void createAndShowGUI() {
        // Run DB migrations before interacting with DB so schema exists
        try {
            String skip = System.getenv().getOrDefault("SKIP_MIGRATIONS", "false");
            if (!"true".equalsIgnoreCase(skip)) {
                com.logisim.persistence.DBMigration.migrate();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "DB Migration error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        frame = new JFrame("Logisim - JDBC + Swing Demo");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);
        frame.setLayout(new BorderLayout());

        JPanel left = new JPanel(new BorderLayout());
        projectModel = new DefaultListModel<>();
        projectList = new JList<>(projectModel);
        left.add(new JScrollPane(projectList), BorderLayout.CENTER);

        JPanel projectButtons = new JPanel();
        JButton newProjectBtn = new JButton("New Project");
        JButton delProjectBtn = new JButton("Delete Project");
        projectButtons.add(newProjectBtn);
        projectButtons.add(delProjectBtn);
        left.add(projectButtons, BorderLayout.SOUTH);

        JPanel center = new JPanel(new BorderLayout());
        circuitModel = new DefaultListModel<>();
        circuitList = new JList<>(circuitModel);
        center.add(new JScrollPane(circuitList), BorderLayout.CENTER);

        JPanel circuitButtons = new JPanel();
        JButton newCircuitBtn = new JButton("New Circuit");
        JButton saveCircuitBtn = new JButton("Save Circuit");
        JButton delCircuitBtn = new JButton("Delete Circuit");
        circuitButtons.add(newCircuitBtn);
        circuitButtons.add(saveCircuitBtn);
        circuitButtons.add(delCircuitBtn);
        center.add(circuitButtons, BorderLayout.SOUTH);

        circuitArea = new JTextArea();
        circuitArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, center);
        split.setDividerLocation(250);

        // design area
        designPanel = new com.logisim.ui.DesignPanel(new com.logisim.model.CircuitData());
        designPanel.setSelectionListener(c -> showComponentProperties(c));
        JSplitPane rightSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, designPanel, new JScrollPane(circuitArea));
        rightSplit.setResizeWeight(0.7);
        JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, split, rightSplit);
        mainSplit.setDividerLocation(400);
        frame.add(mainSplit, BorderLayout.CENTER);

        JPanel top = new JPanel();
        JButton refreshBtn = new JButton("Refresh");
        JButton testDbBtn = new JButton("Test DB");
        JButton simulateBtn = new JButton("Simulate");
        JButton truthTableBtn = new JButton("Truth Table");
        JButton exportImgBtn = new JButton("Export PNG");
        JButton wireColorBtn = new JButton("Wire Color");
        JButton andBtn = new JButton("AND");
        JButton orBtn = new JButton("OR");
        JButton notBtn = new JButton("NOT");
        JButton xorBtn = new JButton("XOR");
        JButton switchBtn = new JButton("SWITCH");
        JButton ledBtn = new JButton("LED");
        JButton moduleBtn = new JButton("MODULE");
        JButton deleteBtn = new JButton("DELETE");
        JButton connectBtn = new JButton("CONNECT");
        top.add(refreshBtn);
        top.add(testDbBtn);
        top.add(simulateBtn);
        top.add(truthTableBtn);
        top.add(exportImgBtn);
        top.add(wireColorBtn);
        top.add(andBtn);
        top.add(orBtn);
        top.add(notBtn);
        top.add(xorBtn);
        top.add(switchBtn);
        top.add(ledBtn);
        top.add(moduleBtn);
        top.add(deleteBtn);
        top.add(connectBtn);
        frame.add(top, BorderLayout.NORTH);

        // Event handlers
        refreshBtn.addActionListener(e -> loadProjectsInBackground());
        projectList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Project p = projectList.getSelectedValue();
                if (p != null) {
                    loadCircuitsInBackground(p);
                }
            }
        });

        circuitList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Circuit c = circuitList.getSelectedValue();
                if (c != null) {
                    new javax.swing.SwingWorker<com.logisim.model.CircuitData, Void>() {
                        @Override
                        protected com.logisim.model.CircuitData doInBackground() throws Exception {
                            com.logisim.model.CircuitData cd = com.logisim.persistence.CircuitJsonConverter.fromJson(c.getData());
                            // update module inputs/outputs by referencing circuits
                            for (com.logisim.model.Component comp : cd.getComponents()) {
                                if (comp instanceof com.logisim.model.ModuleComponent) {
                                    Long refId = ((com.logisim.model.ModuleComponent) comp).getReferencedCircuitId();
                                    if (refId != null) {
                                        com.logisim.model.Circuit ref = circuitDao.findById(refId);
                                        if (ref != null) {
                                            com.logisim.model.CircuitData rcd = com.logisim.persistence.CircuitJsonConverter.fromJson(ref.getData());
                                            int switches = 0; int leds = 0;
                                            for (com.logisim.model.Component rc : rcd.getComponents()) {
                                                if (rc instanceof com.logisim.model.SwitchComponent) switches++;
                                                if (rc instanceof com.logisim.model.LedComponent) leds++;
                                            }
                                            ((com.logisim.model.ModuleComponent) comp).setInputCount(Math.max(1, switches));
                                            ((com.logisim.model.ModuleComponent) comp).setOutputCount(Math.max(1, leds));
                                        }
                                    }
                                }
                            }
                            return cd;
                        }

                        @Override
                        protected void done() {
                            try {
                                com.logisim.model.CircuitData cd = get();
                                System.out.println("Loaded circuit '" + c.getName() + "' components=" + cd.getComponents().size() + " wires=" + cd.getWires().size());
                                circuitArea.setText(c.getData());
                                designPanel.loadFromCircuit(cd);
                                if (cd.getComponents().isEmpty()) {
                                    JOptionPane.showMessageDialog(frame, "Circuit has no components. Did you save the design?", "Info", JOptionPane.INFORMATION_MESSAGE);
                                }
                            } catch (Exception ex) {
                                JOptionPane.showMessageDialog(frame, "Unable to load circuit: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                            }
                        }
                    }.execute();
                }
            }
        });

        newProjectBtn.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(frame, "Project name:");
            if (name == null || name.trim().isEmpty()) return;
            new javax.swing.SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    try {
                        Project p = new Project();
                        p.setName(name.trim());
                        projectDao.create(p);
                    } catch (SQLException ex) {
                        SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(frame, "Unable to create project: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE));
                    }
                    return null;
                }

                @Override
                protected void done() {
                    loadProjectsInBackground();
                }
            }.execute();
        });

        delProjectBtn.addActionListener(e -> {
            Project selected = projectList.getSelectedValue();
            if (selected == null) return;
            int ok = JOptionPane.showConfirmDialog(frame, "Delete project '" + selected.getName() + "'?");
            if (ok != JOptionPane.YES_OPTION) return;
            new javax.swing.SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    try {
                        projectDao.delete(selected.getId());
                    } catch (SQLException ex) {
                        SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(frame, "Unable to delete project: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE));
                    }
                    return null;
                }

                @Override
                protected void done() {
                    loadProjectsInBackground();
                    circuitModel.clear();
                    circuitArea.setText("");
                }
            }.execute();
        });

        newCircuitBtn.addActionListener(e -> {
            Project proj = projectList.getSelectedValue();
            if (proj == null) {
                JOptionPane.showMessageDialog(frame, "Select a project first.");
                return;
            }
            String name = JOptionPane.showInputDialog(frame, "Circuit name:");
            if (name == null || name.trim().isEmpty()) return;
            new javax.swing.SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    try {
                        Circuit c = new Circuit();
                        c.setProjectId(proj.getId());
                        c.setName(name.trim());
                        String defaultData = "{\n  \"components\": [],\n  \"wires\": []\n}";
                        c.setData(defaultData);
                        circuitDao.create(c);
                    } catch (SQLException ex) {
                        SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(frame, "Unable to create circuit: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE));
                    }
                    return null;
                }

                @Override
                protected void done() {
                    loadCircuitsInBackground(proj);
                }
            }.execute();
        });

        saveCircuitBtn.addActionListener(e -> {
            Circuit selected = circuitList.getSelectedValue();
            if (selected == null) return;
            new javax.swing.SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    try {
                        com.logisim.model.CircuitData cd = designPanel.getCircuitData();
                        selected.setData(com.logisim.persistence.CircuitJsonConverter.toJson(cd));
                        circuitDao.update(selected);
                        System.out.println("Saved circuit '" + selected.getName() + "': " + selected.getData());
                    } catch (SQLException ex) {
                        SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(frame, "Unable to save circuit: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE));
                    }
                    return null;
                }

                @Override
                protected void done() {
                    Project p = projectList.getSelectedValue();
                    if (p != null) loadCircuitsInBackground(p);
                }
            }.execute();
        });

        delCircuitBtn.addActionListener(e -> {
            Circuit selected = circuitList.getSelectedValue();
            if (selected == null) return;
            int ok = JOptionPane.showConfirmDialog(frame, "Delete circuit '" + selected.getName() + "'?");
            if (ok != JOptionPane.YES_OPTION) return;
            Project p = projectList.getSelectedValue();
            new javax.swing.SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    try {
                        circuitDao.delete(selected.getId());
                    } catch (SQLException ex) {
                        SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(frame, "Unable to delete circuit: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE));
                    }
                    return null;
                }

                @Override
                protected void done() {
                    if (p != null) loadCircuitsInBackground(p);
                    circuitArea.setText("");
                }
            }.execute();
        });
        testDbBtn.addActionListener(e -> testDbConnection());
        simulateBtn.addActionListener(e -> simulateCurrent());
        truthTableBtn.addActionListener(e -> showTruthTable());
        exportImgBtn.addActionListener(e -> exportImage());
        wireColorBtn.addActionListener(e -> {
            Color newColor = JColorChooser.showDialog(frame, "Choose default wire color", Color.BLACK);
            if (newColor != null) {
                String hex = String.format("#%02x%02x%02x", newColor.getRed(), newColor.getGreen(), newColor.getBlue());
                designPanel.setDefaultWireColor(hex);
            }
        });
        andBtn.addActionListener(e -> designPanel.setTool("AND"));
        orBtn.addActionListener(e -> designPanel.setTool("OR"));
        notBtn.addActionListener(e -> designPanel.setTool("NOT"));
        xorBtn.addActionListener(e -> designPanel.setTool("XOR"));
        switchBtn.addActionListener(e -> designPanel.setTool("SWITCH"));
        ledBtn.addActionListener(e -> designPanel.setTool("LED"));
        moduleBtn.addActionListener(e -> designPanel.setTool("MODULE"));
        connectBtn.addActionListener(e -> designPanel.setTool("CONNECT"));
        deleteBtn.addActionListener(e -> designPanel.setTool("DELETE"));

        loadProjectsInBackground();

        frame.setVisible(true);
    }

    private void testDbConnection() {
        new javax.swing.SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                try {
                    List<Project> projects = projectDao.findAll();
                    JOptionPane.showMessageDialog(frame, "Connected. Projects: " + projects.size());
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(frame, "DB Connection error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
                return null;
            }
        }.execute();
    }

    private void loadProjectsInBackground() {
        new javax.swing.SwingWorker<java.util.List<Project>, Void>() {
            @Override
            protected java.util.List<Project> doInBackground() throws Exception {
                return projectDao.findAll();
            }

            @Override
            protected void done() {
                try {
                    java.util.List<Project> projects = get();
                    projectModel.clear();
                    for (Project p : projects) projectModel.addElement(p);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, "Unable to load projects: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void loadCircuitsInBackground(Project p) {
        new javax.swing.SwingWorker<java.util.List<Circuit>, Void>() {
            @Override
            protected java.util.List<Circuit> doInBackground() throws Exception {
                return circuitDao.findByProjectId(p.getId());
            }

            @Override
            protected void done() {
                try {
                    java.util.List<Circuit> circuits = get();
                    circuitModel.clear();
                    for (Circuit c : circuits) circuitModel.addElement(c);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, "Unable to load circuits: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void createProject() {
        String name = JOptionPane.showInputDialog(frame, "Project name:");
        if (name == null || name.trim().isEmpty()) return;
        try {
            Project p = new Project();
            p.setName(name.trim());
            projectDao.create(p);
            loadProjectsInBackground();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(frame, "Unable to create project: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteProject() {
        Project selected = projectList.getSelectedValue();
        if (selected == null) return;
        int ok = JOptionPane.showConfirmDialog(frame, "Delete project '" + selected.getName() + "'?");
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            projectDao.delete(selected.getId());
            loadProjectsInBackground();
            circuitModel.clear();
            circuitArea.setText("");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(frame, "Unable to delete project: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void createCircuit() {
        Project proj = projectList.getSelectedValue();
        if (proj == null) {
            JOptionPane.showMessageDialog(frame, "Select a project first.");
            return;
        }
        String name = JOptionPane.showInputDialog(frame, "Circuit name:");
        if (name == null || name.trim().isEmpty()) return;
        try {
                        Circuit c = new Circuit();
            c.setProjectId(proj.getId());
            c.setName(name.trim());
                        com.logisim.model.CircuitData cd = new com.logisim.model.CircuitData();
                        c.setData(com.logisim.persistence.CircuitJsonConverter.toJson(cd));
            circuitDao.create(c);
            loadCircuitsInBackground(proj);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(frame, "Unable to create circuit: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveCircuit() {
        Circuit selected = circuitList.getSelectedValue();
        if (selected == null) return;
        // set data from design panel
        com.logisim.model.CircuitData cd = designPanel.getCircuitData();
        selected.setData(com.logisim.persistence.CircuitJsonConverter.toJson(cd));
        try {
            circuitDao.update(selected);
            // refresh list
            Project p = projectList.getSelectedValue();
            if (p != null) loadCircuitsInBackground(p);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(frame, "Unable to save circuit: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Ensure modules are set with the correct input/output counts to reflect referenced circuit
    private void refreshModuleInputCounts(com.logisim.model.CircuitData cd) {
        for (com.logisim.model.Component comp : cd.getComponents()) {
            if (comp instanceof com.logisim.model.ModuleComponent) {
                Long refId = ((com.logisim.model.ModuleComponent) comp).getReferencedCircuitId();
                if (refId != null) {
                    try {
                        com.logisim.model.Circuit ref = circuitDao.findById(refId);
                        if (ref != null) {
                            com.logisim.model.CircuitData rcd = com.logisim.persistence.CircuitJsonConverter.fromJson(ref.getData());
                            int switches = 0; int leds = 0;
                            for (com.logisim.model.Component rc : rcd.getComponents()) {
                                if (rc instanceof com.logisim.model.SwitchComponent) switches++;
                                if (rc instanceof com.logisim.model.LedComponent) leds++;
                            }
                            ((com.logisim.model.ModuleComponent) comp).setInputCount(Math.max(1, switches));
                            ((com.logisim.model.ModuleComponent) comp).setOutputCount(Math.max(1, leds));
                        }
                    } catch (SQLException ex) {
                        // ignore, leave as is
                    }
                }
            }
        }
    }

    private void deleteCircuit() {
        Circuit selected = circuitList.getSelectedValue();
        if (selected == null) return;
        int ok = JOptionPane.showConfirmDialog(frame, "Delete circuit '" + selected.getName() + "'?");
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            circuitDao.delete(selected.getId());
            Project p = projectList.getSelectedValue();
            if (p != null) loadCircuitsInBackground(p);
            circuitArea.setText("");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(frame, "Unable to delete circuit: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void simulateCurrent() {
        Circuit c = circuitList.getSelectedValue();
        if (c == null) { JOptionPane.showMessageDialog(frame, "Select a circuit to simulate."); return; }
        com.logisim.model.CircuitData data = com.logisim.persistence.CircuitJsonConverter.fromJson(c.getData());
        com.logisim.simulation.Simulator sim = new com.logisim.simulation.Simulator(data);
        var leds = sim.simulate();
        StringBuilder sb = new StringBuilder();
        leds.forEach((id, val) -> sb.append(id).append(" => ").append(val).append("\n"));
        JOptionPane.showMessageDialog(frame, sb.toString(), "Simulation Result", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showTruthTable() {
        Circuit c = circuitList.getSelectedValue();
        if (c == null) { JOptionPane.showMessageDialog(frame, "Select a circuit to analyze."); return; }
        // use designPanel data so that simulation and UI changes stay in sync
        com.logisim.model.CircuitData data = designPanel.getCircuitData();
        com.logisim.simulation.Simulator sim = new com.logisim.simulation.Simulator(data);
        var table = sim.generateTruthTable();
        var exprs = sim.generateExpressions();

        java.util.List<com.logisim.model.SwitchComponent> inputsList = new java.util.ArrayList<>();
        java.util.List<com.logisim.model.LedComponent> outputsList = new java.util.ArrayList<>();
        for (com.logisim.model.Component comp : data.getComponents()) {
            if (comp instanceof com.logisim.model.SwitchComponent) inputsList.add((com.logisim.model.SwitchComponent) comp);
            if (comp instanceof com.logisim.model.LedComponent) outputsList.add((com.logisim.model.LedComponent) comp);
        }
        int nIn = inputsList.size();
        int nOut = outputsList.size();
        String[] colNames = new String[nIn + nOut];
        for (int i=0;i<nIn;i++) colNames[i] = inputsList.get(i).getName() == null || inputsList.get(i).getName().isBlank() ? "I" + i : inputsList.get(i).getName();
        for (int j=0;j<nOut;j++) colNames[nIn + j] = outputsList.get(j).getName() == null || outputsList.get(j).getName().isBlank() ? "O" + j : outputsList.get(j).getName();

        Object[][] rows = new Object[table.size()][colNames.length];
        for (int r=0;r<table.size();r++) {
            var row = table.get(r);
            for (int i=0;i<nIn;i++) rows[r][i] = row.inputs[i];
            for (int j=0;j<nOut;j++) rows[r][nIn+j] = row.outputs[j];
        }

        javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(rows, colNames) {
            @Override public Class<?> getColumnClass(int columnIndex) { return Boolean.class; }
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable jt = new JTable(model);
        jt.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Input checkboxes to test specific values
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new BoxLayout(inputPanel, BoxLayout.X_AXIS));
        JCheckBox[] boxes = new JCheckBox[nIn];
        for (int i=0;i<nIn;i++) {
            boxes[i] = new JCheckBox(colNames[i]);
            inputPanel.add(boxes[i]);
        }

        JPanel controls = new JPanel();
        JButton simulateBtn = new JButton("Simulate with Inputs");
        JButton applyRowBtn = new JButton("Apply Selected Row");
        controls.add(simulateBtn);
        controls.add(applyRowBtn);

        simulateBtn.addActionListener(e -> {
            for (int i=0;i<nIn;i++) inputsList.get(i).setOn(boxes[i].isSelected());
            com.logisim.simulation.Simulator s2 = new com.logisim.simulation.Simulator(data);
            var leds = s2.simulate();
            designPanel.repaint();
            StringBuilder out = new StringBuilder();
            for (int j=0;j<nOut;j++) { out.append(colNames[nIn+j]).append(" => ").append(leds.getOrDefault(outputsList.get(j).getId(), false)).append("\n"); }
            JOptionPane.showMessageDialog(frame, out.toString(), "Simulate Result", JOptionPane.INFORMATION_MESSAGE);
        });

        jt.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = jt.getSelectedRow();
                if (row >= 0 && row < rows.length) {
                    for (int i=0;i<nIn;i++) boxes[i].setSelected((Boolean)rows[row][i]);
                }
            }
        });

        applyRowBtn.addActionListener(e -> {
            int row = jt.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(frame, "Select a row first."); return; }
            for (int i=0;i<nIn;i++) inputsList.get(i).setOn((Boolean)rows[row][i]);
            com.logisim.simulation.Simulator s3 = new com.logisim.simulation.Simulator(data);
            s3.simulate();
            designPanel.repaint();
            JOptionPane.showMessageDialog(frame, "Applied input values from selected row.");
        });

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(inputPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(jt), BorderLayout.CENTER);
        panel.add(controls, BorderLayout.SOUTH);
        JOptionPane.showMessageDialog(frame, panel, "Truth Table (click a row to copy inputs, then simulate)", JOptionPane.PLAIN_MESSAGE);
    }

    private void exportImage() {
        try {
            File png = new File("circuit.png");
            String path = designPanel.exportAsImage(png);
            File jpg = new File("circuit.jpg");
            // also write jpeg
            BufferedImage img = ImageIO.read(png);
            ImageIO.write(img, "jpg", jpg);
            JOptionPane.showMessageDialog(frame, "Exported: " + png.getAbsolutePath() + " and " + jpg.getAbsolutePath());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "Unable to export image: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showComponentProperties(com.logisim.model.Component c) {
        if (c == null) return;
        JPanel p = new JPanel(new GridLayout(0, 2));
        p.add(new JLabel("Name:"));
        JTextField name = new JTextField(c.getName());
        p.add(name);
        if (c instanceof com.logisim.model.SwitchComponent) {
            JCheckBox chk = new JCheckBox("On", ((com.logisim.model.SwitchComponent)c).isOn());
            p.add(new JLabel("State:"));
            p.add(chk);
            int ok = JOptionPane.showConfirmDialog(frame, p, "Component Properties", JOptionPane.OK_CANCEL_OPTION);
            if (ok == JOptionPane.OK_OPTION) {
                c.setName(name.getText());
                ((com.logisim.model.SwitchComponent)c).setOn(chk.isSelected());
                designPanel.repaint();
            }
        } else if (c instanceof com.logisim.model.ModuleComponent) {
            p.add(new JLabel("Referenced Circuit:"));
            // populate a dropdown with circuits across all projects
            DefaultComboBoxModel<com.logisim.model.Circuit> comboModel = new DefaultComboBoxModel<>();
            try {
                for (com.logisim.model.Circuit cc : circuitDao.findAll()) comboModel.addElement(cc);
            } catch (SQLException ex) {
                // fallback to local list
                for (int i=0;i<circuitModel.size();i++) comboModel.addElement(circuitModel.getElementAt(i));
            }
            JComboBox<com.logisim.model.Circuit> cb = new JComboBox<>(comboModel);
            // select current referenced if present
            Long ref = ((com.logisim.model.ModuleComponent)c).getReferencedCircuitId();
            if (ref != null) {
                for (int i=0;i<comboModel.getSize();i++) {
                    com.logisim.model.Circuit cc = comboModel.getElementAt(i);
                    if (cc.getId().equals(ref)) { cb.setSelectedItem(cc); break; }
                }
            }
            p.add(cb);
            int ok = JOptionPane.showConfirmDialog(frame, p, "Component Properties", JOptionPane.OK_CANCEL_OPTION);
            if (ok == JOptionPane.OK_OPTION) {
                c.setName(name.getText());
                com.logisim.model.Circuit selectedCircuit = (com.logisim.model.Circuit) cb.getSelectedItem();
                if (selectedCircuit != null) {
                    ((com.logisim.model.ModuleComponent)c).setReferencedCircuitId(selectedCircuit.getId());
                    // update module's input/output counts based on referenced circuit
                    try {
                        com.logisim.model.Circuit referenced = circuitDao.findById(selectedCircuit.getId());
                        com.logisim.model.CircuitData cd = com.logisim.persistence.CircuitJsonConverter.fromJson(referenced.getData());
                        int switches = 0; int leds = 0;
                        for (com.logisim.model.Component cc : cd.getComponents()) {
                            if (cc instanceof com.logisim.model.SwitchComponent) switches++;
                            if (cc instanceof com.logisim.model.LedComponent) leds++;
                        }
                        ((com.logisim.model.ModuleComponent)c).setInputCount(Math.max(1, switches));
                        ((com.logisim.model.ModuleComponent)c).setOutputCount(Math.max(1, leds));
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(frame, "Unable to load referenced circuit: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
                designPanel.repaint();
            }
        } else {
            int ok = JOptionPane.showConfirmDialog(frame, p, "Component Properties", JOptionPane.OK_CANCEL_OPTION);
            if (ok == JOptionPane.OK_OPTION) {
                c.setName(name.getText());
                designPanel.repaint();
            }
        }
    }
}

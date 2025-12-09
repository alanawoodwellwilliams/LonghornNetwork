//** NOTE: this is about a bit less than 50% of the lab grade covered, there will be a a bit of a stretch to get a 100.
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.*;

public class NetworkLabUI extends JFrame {
    private JComboBox<String> testCaseSelector; //combo box for selecting the testcase
    private JButton runTestsButton;
    private JTextArea testOutputArea;
    private GraphPanel graphPanel;
    private JTextArea roommateArea;
    private JComboBox<String> startStudentSelector;
    private JTextField targetCompanyField;
    private JTextArea referralArea;

    private List<List<UniversityStudent>> testCases;

    //
    private JComboBox<String> socialCaseSelector;
    private JComboBox<String> socialStudentSelector;
    private JTextArea friendArea;
    private JTextArea chatArea;


    public NetworkLabUI() {
        super("Longhorn Network Lab UI");

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {

        }

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 750);
        setLocationRelativeTo(null);

        // Prepare test cases
        testCases = Arrays.asList(
                Main.generateTestCase1(),
                Main.generateTestCase2(),
                Main.generateTestCase3()
        );

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Test Runner", createTestRunnerPanel());
        tabs.addTab("Graph Viewer", createGraphViewerPanel());
        tabs.addTab("Roommate Pairs", createRoommatePanel());
        tabs.addTab("Referral Path", createReferralPanel());
        tabs.addTab("Social Activity", createSocialPanel());

        add(tabs);
    }

    private JPanel createTestRunnerPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(245, 250, 255));

        JPanel top = new JPanel();
        top.setBackground(new Color(220, 235, 255));

        testCaseSelector = new JComboBox<>(new String[]{"Test Case 1", "Test Case 2", "Test Case 3", "All Test Cases"});
        runTestsButton = new JButton("Run Tests");
        runTestsButton.addActionListener(e -> onRunTests());
        top.add(new JLabel("Select Test Case:"));
        top.add(testCaseSelector);
        top.add(runTestsButton);
        panel.add(top, BorderLayout.NORTH);
        
        testOutputArea = new JTextArea();
        testOutputArea.setEditable(false);
        testOutputArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(testOutputArea);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createGraphViewerPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(250, 245, 255));

        JPanel controls = new JPanel();
        controls.setBackground(new Color (235, 220, 255));

        JComboBox<String> graphCaseSelector = new JComboBox<>(new String[]{"Test Case 1", "Test Case 2", "Test Case 3"});
        
        JComboBox<String> focusStudentSelector = new JComboBox<>();
        focusStudentSelector.setPreferredSize(new Dimension(150, 25));
        JLabel focusLabel = new JLabel("Focus on student:");

        graphCaseSelector.addActionListener(e -> {
            int index = graphCaseSelector.getSelectedIndex();
            List<UniversityStudent> data = testCases.get(index);
            focusStudentSelector.removeAllItems();
            data.forEach(s -> focusStudentSelector.addItem(s.getName()));
        });
        graphCaseSelector.setSelectedIndex(0);
        
        JButton loadGraphButton = new JButton("Load Graph");
        loadGraphButton.addActionListener(e -> {
            int index = graphCaseSelector.getSelectedIndex();
            List<UniversityStudent> data = testCases.get(index);
            StudentGraph graph = new StudentGraph(data);
            graphPanel.setGraph(graph, data);
            graphPanel.clearHighlights();
            String focus = (String) focusStudentSelector.getSelectedItem();
            graphPanel.setFocusedStudentName(focus);
        });
        
        focusStudentSelector.addActionListener(e -> {
            String focus = (String) focusStudentSelector.getSelectedItem();
            graphPanel.setFocusedStudentName(focus);
        });

        controls.add(new JLabel("Select Data:"));
        controls.add(graphCaseSelector);
        controls.add(loadGraphButton);
        controls.add(focusLabel);
        controls.add(focusStudentSelector);

        panel.add(controls, BorderLayout.NORTH);
        graphPanel = new GraphPanel();
        panel.add(graphPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createRoommatePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(245, 255, 245));

        JPanel controls = new JPanel();
        controls.setBackground(new Color(210, 240, 210));

        JComboBox<String> rmCaseSelector = new JComboBox<>(new String[]{"Test Case 1", "Test Case 2", "Test Case 3"});
        JButton computeButton = new JButton("Compute Roommates");
        
        computeButton.addActionListener(e -> {
            int idx = rmCaseSelector.getSelectedIndex();
            List<UniversityStudent> data = testCases.get(idx);
            // clear previous roommates
            data.forEach(s -> s.setRoommate(null));
            GaleShapley.assignRoommates(data);
            StringBuilder sb = new StringBuilder();
            for (UniversityStudent s : data) {
                if (s.getRoommate() != null && s.getName().compareTo(s.getRoommate().getName()) < 0) {
                    sb.append(s.getName()).append(" → ").append(s.getRoommate().getName()).append("\n");
                }
            }
            roommateArea.setText(sb.toString());

            StudentGraph graph = new StudentGraph(data);
            graphPanel.setGraph(graph, data);
            graphPanel.setHighlightRoommates(true);

        });

        controls.add(new JLabel("Select Data:"));
        controls.add(rmCaseSelector);
        controls.add(computeButton);
        panel.add(controls, BorderLayout.NORTH);
        
        roommateArea = new JTextArea();
        roommateArea.setEditable(false);
        panel.add(new JScrollPane(roommateArea), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createReferralPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(255, 245, 255));

        JPanel controls = new JPanel();
        controls.setBackground(new Color(255, 220, 220));

        JComboBox<String> refCaseSelector = new JComboBox<>(new String[]{"Test Case 1", "Test Case 2", "Test Case 3"});
        startStudentSelector = new JComboBox<>();
        targetCompanyField = new JTextField(10);
        JButton findButton = new JButton("Find Path");
        
        findButton.addActionListener(e -> {
            int idx = refCaseSelector.getSelectedIndex();
            List<UniversityStudent> data = testCases.get(idx);
            String selectedName = (String) startStudentSelector.getSelectedItem();
            UniversityStudent start = data.stream().filter(s -> s.getName().equals(selectedName)).findFirst().orElse(null);
            String target = targetCompanyField.getText().trim();
            
            if (start != null && !target.isEmpty()) {
                StudentGraph graph = new StudentGraph(data);
                ReferralPathFinder finder = new ReferralPathFinder(graph);
                List<UniversityStudent> path = finder.findReferralPath(start, target);
                
                if (path == null || path.isEmpty()) {
                    referralArea.setText("NO referral path found to company: " + target);
                    graphPanel.setGraph(graph, data);
                    graphPanel.setReferralPath(Collections.emptyList());
                } else {
                    StringBuilder sb = new StringBuilder();
                    path.forEach(s -> sb.append(s.getName()).append(" -> "));
                    if (!path.isEmpty()) sb.setLength(sb.length() - 4);
                    referralArea.setText("Referral path to " + target + ":\n" + sb.toString());
                    
                    graphPanel.setGraph(graph, data);
                    graphPanel.setReferralPath(path);
                }
                
            }
        });

        refCaseSelector.addActionListener(e -> {
            int idx = refCaseSelector.getSelectedIndex();
            List<UniversityStudent> data = testCases.get(idx);
            startStudentSelector.removeAllItems();
            data.forEach(s -> startStudentSelector.addItem(s.getName()));
        });
        refCaseSelector.setSelectedIndex(0); // trigger population
       
        controls.add(new JLabel("Data:"));
        controls.add(refCaseSelector);
        controls.add(new JLabel("Start:"));
        controls.add(startStudentSelector);
        controls.add(new JLabel("Target Company:"));
        controls.add(targetCompanyField);
        controls.add(findButton);
        panel.add(controls, BorderLayout.NORTH);
        referralArea = new JTextArea();
        referralArea.setEditable(false);
        panel.add(new JScrollPane(referralArea), BorderLayout.CENTER);
        return panel;
    }

    private void onRunTests() {
        testOutputArea.setText("");
        String sel = (String) testCaseSelector.getSelectedItem();
        if (sel.equals("All Test Cases")) {
            for (int i = 1; i <= testCases.size(); i++) runTests(i);
        } else {
            int num = Integer.parseInt(sel.split(" ")[2]);
            runTests(num);
        }
    }

    private void runTests(int caseNum) {
        testOutputArea.append("=== Test Case " + caseNum + " ===\n");
        List<UniversityStudent> data = testCases.get(caseNum - 1);
        // Print data
        data.forEach(s -> testOutputArea.append(s + "\n"));
        testOutputArea.append("\n");
        int score = Main.gradeLab(data, caseNum);
        testOutputArea.append("Test Case " + caseNum + " Score: " + score + "\n\n");
    }

    private JPanel createSocialPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(245, 245, 255));

        JPanel top = new JPanel();
        top.setBackground(new Color(220, 220, 255));

        socialCaseSelector = new JComboBox<>(new String[]{"Test Case 1", "Test Case 2", "Test Case 3"});
        socialStudentSelector = new JComboBox<>();

        JButton simulateButton = new JButton("Simulate Activity");
        JButton refreshButton = new JButton("Refresh View");

        socialCaseSelector.addActionListener(e -> {
            int index = socialCaseSelector.getSelectedIndex();
            List<UniversityStudent> data = testCases.get(index);
            socialStudentSelector.removeAllItems();
            data.forEach(s -> socialStudentSelector.addItem(s.getName()));
            if (socialStudentSelector.getItemCount() > 0) {
                socialStudentSelector.setSelectedIndex(0);
            }

            refreshSocialView();
        });

        simulateButton.addActionListener(e -> {
            int index = socialCaseSelector.getSelectedIndex();
            List<UniversityStudent> data = testCases.get(index);
            if (data.size() < 2) {
                return;
            }

            ExecutorService exec = Executors.newFixedThreadPool(4);
            UniversityStudent hub = data.get(0);
            for (int i = 1; i < data.size(); i++) {
                UniversityStudent other = data.get(i);
                exec.submit(new FriendRequestThread(other, hub));
                exec.submit(new ChatThread(other, hub, "Hi " + hub.getName() + ", I'm " + other.getName() + "!"));
            }
            exec.shutdown();

            try {
                exec.awaitTermination(3, TimeUnit.SECONDS);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }
            refreshSocialView();
        });

        refreshButton.addActionListener(e -> refreshSocialView());

        top.add(new JLabel("Data:"));
        top.add(socialCaseSelector);
        top.add(new JLabel("Student:"));
        top.add(socialStudentSelector);
        top.add(simulateButton);
        top.add(refreshButton);
        panel.add(top, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(1, 2, 10, 10));
        center.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        friendArea = new JTextArea(); 
        friendArea.setEditable(false);
        friendArea.setBorder(BorderFactory.createTitledBorder("Friend Requests / Friends"));

        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setBorder(BorderFactory.createTitledBorder("Chat History"));

        center.add(new JScrollPane(friendArea));
        center.add(new JScrollPane(chatArea));
        panel.add(center, BorderLayout.CENTER);

        socialCaseSelector.setSelectedIndex(0);

        return(panel);
    }   

    private void refreshSocialView() {
        if (socialStudentSelector == null || socialStudentSelector.getSelectedItem() == null) {
            if (friendArea != null) {
                friendArea.setText("None");
            }

            if (chatArea != null) {
                chatArea.setText("None");
            }
            return;
        }

        int index = socialCaseSelector.getSelectedIndex();
        List<UniversityStudent> data = testCases.get(index);
        String name = (String) socialStudentSelector.getSelectedItem();

        UniversityStudent selected = null;

        for (UniversityStudent s : data) {
            if (s.getName().equals(name)) {
                selected = s;
                break;
            }
        }

        if (selected == null) {
            friendArea.setText("None");
            chatArea.setText("None");
            return;
        }

        try {
            List<UniversityStudent> friends = selected.getFriends();
            if (friends == null || friends.isEmpty()) {
                friendArea.setText("None");
            } else {
                StringBuilder sb = new StringBuilder();
                for (UniversityStudent f : friends) {
                    sb.append(f.getName()).append("\n");
                }
                friendArea.setText(sb.toString());
            }
        } catch (Exception e) {
            friendArea.setText("Friend data not available.");
        }

        try {
            Map<UniversityStudent, List<String>> history = selected.getChatHistory();
            if (history == null || history.isEmpty()) {
                chatArea.setText("None");
            } else {
                StringBuilder sb = new StringBuilder();
                for (Map.Entry<UniversityStudent, List<String>> entry : history.entrySet()) {
                    sb.append("With ").append(entry.getKey().getName()).append(":\n");
                    for (String msg : entry.getValue()) {
                        sb.append("  ").append(msg).append("\n");
                    }
                    sb.append("\n");
                }
                chatArea.setText(sb.toString());
            }
        } catch (Exception e) {
            chatArea.setText("Chat history is not avilable.");
        }
    }

    // Custom panel to draw the graph
    private static class GraphPanel extends JPanel {
        private StudentGraph graph;
        private List<UniversityStudent> nodes;

        private List<UniversityStudent> referralPath = Collections.emptyList();
        private boolean highlightRoommates = false;
        private String focusedStudentName = null;

        void setGraph(StudentGraph g, List<UniversityStudent> data) {
            this.graph = g;
            this.nodes = data;
            repaint();
        }

        void setHighlightRoommates(boolean highlight) {
            this.highlightRoommates = highlight;
            repaint();
        }

        void setReferralPath(List<UniversityStudent> path) {
            this.referralPath = (path == null) ? Collections.emptyList() : new ArrayList<>(path);
            repaint();
        }

        void clearHighlights() {
            this.highlightRoommates = false;
            this.referralPath = Collections.emptyList();
            repaint();
        }

        void setFocusedStudentName(String name) {
            this.focusedStudentName = name;
            repaint(); 
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (graph == null || nodes == null) return;
            
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth(), height = getHeight();
            int r = Math.min(width, height) / 3;
            int cx = width / 2, cy = height / 2;
            Map<UniversityStudent, Point> coords = new HashMap<>();
            int n = nodes.size();
            for (int i = 0; i < n; i++) {
                double angle = 2 * Math.PI * i / n;
                int x = cx + (int) (r * Math.cos(angle));
                int y = cy + (int) (r * Math.sin(angle));
                coords.put(nodes.get(i), new Point(x, y));
            }
            
            Set<String> roomateEdges = new HashSet<>();
            if (highlightRoommates) {
                for (UniversityStudent s : nodes) {
                    UniversityStudent roommate = s.getRoommate();
                    if (roommate != null) {
                        roomateEdges.add(edgeKey(s.getName(), roommate.getName()));
                    }
                }
            }

            Set<String> pathEdges = new HashSet<>();
            if (referralPath != null && referralPath.size() > 1) {
                for (int i = 0; i < referralPath.size() - 1; i++) {
                    pathEdges.add(edgeKey(referralPath.get(i).getName(), referralPath.get(i+1).getName()));
                }
            }


            // Draw edges
            /*for (UniversityStudent s : nodes) {
                for (StudentGraph.Edge e : graph.getNeighbors(s)) {
                    UniversityStudent t = e.neighbor;
                    if (nodes.indexOf(t) <= nodes.indexOf(s)) continue; // draw once
                    
                    Point p1 = coords.get(s), p2 = coords.get(t);
                    String key = edgeKey(s.getName(), t.getName());

                    if (pathEdges.contains(key)) {
                        g2.drawLine(p1.x, p1.y, p2.x, p2.y);
                    
                        int mx = (p1.x + p2.x) / 2, my = (p1.y + p2.y) / 2;
                    g2.drawString(String.valueOf(e.weight), mx, my);
                }
            }
            // Draw nodes
            for (UniversityStudent s : nodes) {
                Point p = coords.get(s);
                g2.fillOval(p.x - 15, p.y - 15, 30, 30);
                g2.setColor(Color.WHITE);
                g2.drawString(s.getName(), p.x - 12, p.y + 4);
                g2.setColor(Color.BLACK);*/

            for (UniversityStudent s : nodes) {
                for (StudentGraph.Edge e : graph.getNeighbors(s)) {
                    UniversityStudent t = e.neighbor;
                    if (nodes.indexOf(t) <= nodes.indexOf(s)) continue; // draw once

                    Point p1 = coords.get(s), p2 = coords.get(t);
                    String key = edgeKey(s.getName(), t.getName()); // NEW

                    if (pathEdges.contains(key)) {
                        g2.setStroke(new BasicStroke(3f));          // NEW – thick for referral path
                    } else if (roomateEdges.contains(key)) {
                        g2.setStroke(new BasicStroke(2.5f));        // NEW – medium for roommate edges
                    } else {
                        g2.setStroke(new BasicStroke(1.2f));
                    }

                    if (pathEdges.contains(key)) {
                        g2.setColor(Color.RED);                    // NEW – referral path color
                    } else if (roomateEdges.contains(key)) {
                        g2.setColor(new Color(0, 120, 215));        // NEW – roommate color
                    } else {
                        g2.setColor(Color.DARK_GRAY);
                    }

                    g2.drawLine(p1.x, p1.y, p2.x, p2.y);

                    int mx = (p1.x + p2.x) / 2, my = (p1.y + p2.y) / 2;
                    g2.setColor(Color.BLACK);
                    g2.drawString(String.valueOf(e.weight), mx, my); // same as before
                }
            }

            // Draw nodes (with focus / path highlighting)
            for (UniversityStudent s : nodes) {
                Point p = coords.get(s);

                boolean isFocused = (focusedStudentName != null
                        && focusedStudentName.equals(s.getName())); // NEW
                boolean isOnPath = (referralPath != null
                        && referralPath.contains(s));               // NEW

                int radius = isFocused ? 20 : 16; // NEW – bigger if focused
                int x = p.x - radius, y = p.y - radius, d = radius * 2;

                if (isOnPath) {
                    g2.setColor(new Color(255, 230, 200)); // NEW – different fill for path nodes
                } else {
                    g2.setColor(new Color(255, 255, 210)); // NEW – node fill color
                }
                g2.fillOval(x, y, d, d);

                g2.setColor(Color.BLACK);
                g2.drawOval(x, y, d, d);

                // Draw name below node
                FontMetrics fm = g2.getFontMetrics();
                int textWidth = fm.stringWidth(s.getName());
                g2.drawString(s.getName(),
                        p.x - textWidth / 2,
                        p.y + radius + fm.getAscent());
            }
        }

        // NEW – normalize unordered edges to a unique key
        private String edgeKey(String a, String b) {
            return (a.compareTo(b) < 0) ? a + "->" + b : b + "->" + a;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new NetworkLabUI().setVisible(true));
    }
}


import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.RenderingHints;

public class Calculator extends JFrame {

    // ── Colors ──────────────────────────────────────────────────────────────
    private static final Color BG_DARK       = new Color(18, 18, 24);
    private static final Color BG_PANEL      = new Color(28, 28, 38);
    private static final Color DISPLAY_BG    = new Color(12, 12, 18);
    private static final Color ACCENT_PURPLE = new Color(124, 77, 255);
    private static final Color ACCENT_CYAN   = new Color(0, 220, 200);
    private static final Color BTN_DARK      = new Color(38, 38, 52);
    private static final Color BTN_HOVER     = new Color(55, 55, 75);
    private static final Color BTN_OPERATOR  = new Color(55, 38, 90);
    private static final Color BTN_OP_HOVER  = new Color(80, 55, 120);
    private static final Color BTN_EQUALS    = new Color(124, 77, 255);
    private static final Color BTN_EQ_HOVER  = new Color(150, 100, 255);
    private static final Color BTN_CLEAR     = new Color(90, 30, 55);
    private static final Color BTN_CLR_HOVER = new Color(130, 45, 75);
    private static final Color TEXT_PRIMARY  = new Color(240, 240, 255);
    private static final Color TEXT_SECONDARY= new Color(140, 140, 170);
    private static final Color TEXT_OPERATOR = new Color(190, 150, 255);
    private static final Color TEXT_DISPLAY  = new Color(255, 255, 255);

    // ── State ────────────────────────────────────────────────────────────────
    private double firstOperand  = 0;
    private double secondOperand = 0;
    private String operator      = "";
    private boolean newInput     = true;
    private boolean justCalculated = false;
    private String expression    = "";

    // ── UI Components ────────────────────────────────────────────────────────
    private JLabel displayLabel;
    private JLabel expressionLabel;
    private JLabel historyLabel;
    private String lastResult = "";

    // ════════════════════════════════════════════════════════════════════════
    public Calculator() {
        setupFrame();
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_DARK);
        root.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        root.add(buildDisplay(), BorderLayout.NORTH);
        root.add(buildButtonGrid(), BorderLayout.CENTER);

        add(root);
        setVisible(true);
    }

    // ── Frame setup ──────────────────────────────────────────────────────────
    private void setupFrame() {
        setTitle("Calculator");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(380, 620);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(BG_DARK);
        // Rounded window feel via undecorated + custom panel
        setUndecorated(true);
        // Add drag-to-move
        addMouseMotionListener(new DragListener());
        addMouseListener(new DragListener());
    }

    // ── Display panel ────────────────────────────────────────────────────────
    private JPanel buildDisplay() {
        JPanel panel = new RoundedPanel(20, DISPLAY_BG);
        panel.setLayout(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        panel.setPreferredSize(new Dimension(340, 160));

        // Close button
        JButton closeBtn = new JButton("✕");
        closeBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        closeBtn.setForeground(TEXT_SECONDARY);
        closeBtn.setBackground(new Color(60, 30, 45));
        closeBtn.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        closeBtn.setFocusPainted(false);
        closeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeBtn.addActionListener(e -> System.exit(0));
        closeBtn.addMouseListener(hoverEffect(closeBtn, new Color(60, 30, 45), new Color(200, 60, 80)));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        topBar.setOpaque(false);
        topBar.add(closeBtn);

        // History label
        historyLabel = new JLabel(" ");
        historyLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        historyLabel.setForeground(new Color(90, 90, 120));
        historyLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        // Expression label
        expressionLabel = new JLabel(" ");
        expressionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        expressionLabel.setForeground(TEXT_SECONDARY);
        expressionLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        // Main display
        displayLabel = new JLabel("0");
        displayLabel.setFont(new Font("Segoe UI Light", Font.PLAIN, 52));
        displayLabel.setForeground(TEXT_DISPLAY);
        displayLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        historyLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
        expressionLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
        displayLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
        textPanel.add(historyLabel);
        textPanel.add(expressionLabel);
        textPanel.add(Box.createVerticalGlue());
        textPanel.add(displayLabel);

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(textPanel, BorderLayout.CENTER);

        // Gradient top border
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(panel, BorderLayout.CENTER);
        wrapper.add(buildGradientBar(), BorderLayout.NORTH);
        return wrapper;
    }

    private JPanel buildGradientBar() {
        return new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, ACCENT_PURPLE, getWidth(), 0, ACCENT_CYAN);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), 4, 4, 4);
            }
            @Override public Dimension getPreferredSize() { return new Dimension(0, 4); }
        };
    }

    // ── Button grid ──────────────────────────────────────────────────────────
    private JPanel buildButtonGrid() {
        JPanel grid = new JPanel(new GridLayout(6, 4, 10, 10));
        grid.setBackground(BG_DARK);
        grid.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));

        String[][] buttons = {
            { "AC", "⌫",  "%",  "÷"  },
            { "7",  "8",  "9",  "×"  },
            { "4",  "5",  "6",  "−"  },
            { "1",  "2",  "3",  "+"  },
            { "±",  "0",  ".",  "="  },
            { "√",  "x²", "1/x","MC" }
        };

        for (String[] row : buttons) {
            for (String label : row) {
                grid.add(makeButton(label));
            }
        }
        return grid;
    }

    private CalcButton makeButton(String label) {
        Color bg, hover, fg;
        switch (label) {
            case "AC": bg = BTN_CLEAR;    hover = BTN_CLR_HOVER; fg = new Color(255, 100, 130); break;
            case "⌫":  bg = BTN_CLEAR;    hover = BTN_CLR_HOVER; fg = new Color(255, 150, 150); break;
            case "÷": case "×": case "−": case "+":
                       bg = BTN_OPERATOR; hover = BTN_OP_HOVER;  fg = TEXT_OPERATOR;            break;
            case "=":  bg = BTN_EQUALS;   hover = BTN_EQ_HOVER;  fg = Color.WHITE;              break;
            case "%": case "±": case "√": case "x²": case "1/x": case "MC":
                       bg = BTN_OPERATOR; hover = BTN_OP_HOVER;  fg = new Color(180, 200, 255); break;
            default:   bg = BTN_DARK;     hover = BTN_HOVER;     fg = TEXT_PRIMARY;             break;
        }
        CalcButton btn = new CalcButton(label, bg, hover, fg);
        btn.addActionListener(e -> handleInput(label));
        return btn;
    }

    // ── Input logic ──────────────────────────────────────────────────────────
    private void handleInput(String label) {
        String cur = displayLabel.getText();

        switch (label) {
            // Digits
            case "0": case "1": case "2": case "3": case "4":
            case "5": case "6": case "7": case "8": case "9":
                if (newInput || justCalculated) {
                    cur = label;
                    newInput = false;
                    justCalculated = false;
                } else {
                    cur = cur.equals("0") ? label : cur + label;
                }
                setDisplay(cur);
                break;

            case ".":
                if (newInput || justCalculated) { cur = "0."; newInput = false; justCalculated = false; }
                else if (!cur.contains(".")) cur += ".";
                setDisplay(cur);
                break;

            case "AC":
                firstOperand = 0; operator = ""; expression = "";
                newInput = true; justCalculated = false;
                setDisplay("0");
                expressionLabel.setText(" ");
                historyLabel.setText(" ");
                break;

            case "⌫":
                if (!newInput && cur.length() > 1) setDisplay(cur.substring(0, cur.length() - 1));
                else { setDisplay("0"); newInput = true; }
                break;

            case "±":
                if (!cur.equals("0")) setDisplay(cur.startsWith("-") ? cur.substring(1) : "-" + cur);
                break;

            case "%":
                setDisplay(format(Double.parseDouble(cur) / 100));
                newInput = true;
                break;

            case "√":
                double v = Double.parseDouble(cur);
                if (v < 0) { setDisplay("Error"); } else {
                    historyLabel.setText("√(" + format(v) + ") =");
                    setDisplay(format(Math.sqrt(v)));
                    expressionLabel.setText(" ");
                    newInput = true; justCalculated = true;
                }
                break;

            case "x²":
                double sq = Double.parseDouble(cur);
                historyLabel.setText("(" + format(sq) + ")² =");
                setDisplay(format(sq * sq));
                expressionLabel.setText(" ");
                newInput = true; justCalculated = true;
                break;

            case "1/x":
                double recip = Double.parseDouble(cur);
                if (recip == 0) { setDisplay("Error"); } else {
                    historyLabel.setText("1/" + format(recip) + " =");
                    setDisplay(format(1.0 / recip));
                    expressionLabel.setText(" ");
                    newInput = true; justCalculated = true;
                }
                break;

            case "MC":
                lastResult = ""; historyLabel.setText(" "); break;

            case "+": case "−": case "×": case "÷":
                if (!operator.isEmpty() && !newInput) {
                    secondOperand = Double.parseDouble(cur);
                    double res = calculate(firstOperand, secondOperand, operator);
                    setDisplay(format(res));
                    firstOperand = res;
                } else {
                    firstOperand = Double.parseDouble(cur);
                }
                operator = label;
                expression = format(firstOperand) + " " + label;
                expressionLabel.setText(expression);
                newInput = true; justCalculated = false;
                break;

            case "=":
                if (!operator.isEmpty()) {
                    secondOperand = Double.parseDouble(cur);
                    expression += " " + format(secondOperand) + " =";
                    expressionLabel.setText(expression);
                    double result = calculate(firstOperand, secondOperand, operator);
                    historyLabel.setText(expression);
                    lastResult = format(result);
                    setDisplay(format(result));
                    firstOperand = result;
                    operator = "";
                    expression = "";
                    expressionLabel.setText(" ");
                    newInput = true; justCalculated = true;
                }
                break;
        }
    }

    private double calculate(double a, double b, String op) {
        switch (op) {
            case "+": return a + b;
            case "−": return a - b;
            case "×": return a * b;
            case "÷": return b == 0 ? Double.NaN : a / b;
            default:  return 0;
        }
    }

    private void setDisplay(String val) {
        if (val.equals("NaN")) val = "Error";
        // Shrink font for long numbers
        int len = val.length();
        int size = len > 12 ? 28 : len > 9 ? 36 : len > 6 ? 44 : 52;
        displayLabel.setFont(new Font("Segoe UI Light", Font.PLAIN, size));
        displayLabel.setText(val);
    }

    private String format(double n) {
        if (Double.isNaN(n)) return "Error";
        if (n == Math.floor(n) && !Double.isInfinite(n) && Math.abs(n) < 1e12)
            return String.valueOf((long) n);
        return String.format("%.8f", n).replaceAll("0+$", "").replaceAll("\\.$", "");
    }

    // ── Hover helper ─────────────────────────────────────────────────────────
    private MouseAdapter hoverEffect(AbstractButton b, Color normal, Color hover) {
        return new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(hover); b.repaint(); }
            public void mouseExited(MouseEvent e)  { b.setBackground(normal); b.repaint(); }
        };
    }

    // ════════════════════════════════════════════════════════════════════════
    // Custom rounded button
    static class CalcButton extends JButton {
        private final Color normalBg, hoverBg, fgColor;
        private boolean hovered = false;

        CalcButton(String text, Color normalBg, Color hoverBg, Color fgColor) {
            super(text);
            this.normalBg = normalBg;
            this.hoverBg  = hoverBg;
            this.fgColor  = fgColor;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setFont(new Font("Segoe UI", Font.PLAIN, 20));
            setForeground(fgColor);
            setPreferredSize(new Dimension(78, 78));
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hovered = true;  repaint(); }
                public void mouseExited(MouseEvent e)  { hovered = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color bg = hovered ? hoverBg : normalBg;
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
            // Subtle inner glow on hover
            if (hovered) {
                g2.setColor(new Color(255, 255, 255, 20));
                g2.fillRoundRect(2, 2, getWidth() - 4, getHeight() / 2, 16, 16);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ── Rounded panel ────────────────────────────────────────────────────────
    static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color color;
        RoundedPanel(int radius, Color color) {
            this.radius = radius; this.color = color;
            setOpaque(false);
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ── Drag to move (undecorated window) ────────────────────────────────────
    class DragListener extends MouseAdapter {
        private Point origin;
        public void mousePressed(MouseEvent e)  { origin = e.getPoint(); }
        public void mouseDragged(MouseEvent e)  {
            if (origin == null) return;
            Point p = getLocation();
            setLocation(p.x + e.getX() - origin.x, p.y + e.getY() - origin.y);
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    public static void main(String[] args) {
        // Enable anti-aliasing system-wide
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(Calculator::new);
    }
}

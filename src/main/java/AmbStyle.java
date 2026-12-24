import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

final class AmbStyle {
    static final Color NAVY = new Color(0x071F3C);
    static final Color INK = new Color(0x0E2749);
    static final Color MUTED = new Color(0x4B6480);
    static final Color WHITE = Color.WHITE;
    static final Color CANVAS = new Color(0xF1F6FC);
    static final Color BORDER = new Color(0xD5E1EF);
    static final Color BLUE = new Color(0x075AC9);
    static final Color TURQUOISE = new Color(0x10D5CD);
    static final Color GREEN = new Color(0x12613D);
    static final Color RED = new Color(0xA32337);
    static final Color ORANGE = new Color(0x924700);
    static final Color PALE_BLUE = new Color(0xE4F1FF);
    static final Color PALE_GREEN = new Color(0xDCF7E8);
    static final Color PALE_RED = new Color(0xFFE5E9);
    static final Color PALE_ORANGE = new Color(0xFFF0D7);

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("MMM d, h:mm a", Locale.US);
    // Source coordinates of the standalone mark within the supplied image.
    private static final Rectangle MARK = new Rectangle(96, 449, 389, 388);
    private static final BufferedImage LOGO = loadLogo();

    private AmbStyle() {}

    static String money(double amount) {
        return NumberFormat.getCurrencyInstance(Locale.US).format(amount);
    }

    static JLabel label(String text, int size, boolean bold, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font(Font.SANS_SERIF, bold ? Font.BOLD : Font.PLAIN, size));
        label.setForeground(color);
        return label;
    }

    static JPanel stack() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        return panel;
    }

    static JPanel card(LayoutManager layout, int padding) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true), new EmptyBorder(padding, padding, padding, padding)));
        return panel;
    }

    static JButton button(String text, Color background, Color foreground) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fill = background;
                if (!isEnabled()) {
                    fill = CANVAS;
                } else if (getModel().isPressed()) {
                    fill = background.darker();
                } else if (getModel().isRollover()) {
                    fill = background.equals(BLUE) || background.equals(NAVY)
                            ? background.brighter() : background.darker();
                }
                g.setColor(fill);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 13, 13);
                if (isFocusOwner() || getRootPane() != null && getRootPane().getDefaultButton() == this) {
                    g.setColor(background.equals(BLUE) || background.equals(NAVY) ? TURQUOISE : BLUE);
                    g.setStroke(new BasicStroke(2));
                    g.drawRoundRect(2, 2, getWidth() - 5, getHeight() - 5, 10, 10);
                }
                g.dispose();
                super.paintComponent(graphics);
            }
        };
        button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        button.setForeground(foreground);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 15, 10, 15));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setRolloverEnabled(true);
        return button;
    }

    static JPanel field(String title, JComponent input, String hint) {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setOpaque(false);
        JLabel caption = label(title, 14, true, INK);
        caption.setLabelFor(input);
        panel.add(caption, BorderLayout.NORTH);
        input.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        input.setForeground(INK);
        input.setPreferredSize(new Dimension(180, 39));
        if (input instanceof JTextField) {
            input.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(BORDER, 1, true), new EmptyBorder(6, 10, 6, 10)));
        }
        panel.add(input, BorderLayout.CENTER);
        if (hint != null) {
            panel.add(label(hint, 12, false, MUTED), BorderLayout.SOUTH);
        }
        return panel;
    }

    static void status(JLabel label, String value) {
        label.setText(value);
        switch (value) {
            case "Verified" -> { label.setForeground(GREEN); label.setBackground(PALE_GREEN); }
            case "Suspended" -> { label.setForeground(ORANGE); label.setBackground(PALE_ORANGE); }
            case "Closed" -> { label.setForeground(RED); label.setBackground(PALE_RED); }
            default -> { label.setForeground(MUTED); label.setBackground(new Color(0xE9EDF3)); }
        }
    }

    static JLabel statusBadge() {
        JLabel label = new JLabel() {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(getBackground());
                g.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g.dispose();
                super.paintComponent(graphics);
            }
        };
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setBorder(new EmptyBorder(6, 11, 6, 11));
        return label;
    }

    static Icon logoMark(int size) {
        return new Icon() {
            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }

            @Override
            public void paintIcon(Component component, Graphics graphics, int x, int y) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                g.setClip(new java.awt.geom.RoundRectangle2D.Double(x, y, size, size, size / 2.1, size / 2.1));
                g.drawImage(LOGO, x, y, x + size, y + size, MARK.x, MARK.y,
                        MARK.x + MARK.width, MARK.y + MARK.height, null);
                g.dispose();
            }
        };
    }

    private static BufferedImage loadLogo() {
        try (var stream = AmbStyle.class.getResourceAsStream("/amb/logo.png")) {
            if (stream == null) {
                throw new IllegalStateException("Missing AMB logo resource");
            }
            return ImageIO.read(stream);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static JPanel wavePanel(LayoutManager layout, boolean dark) {
        return new JPanel(layout) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int width = getWidth();
                int height = getHeight();
                g.setPaint(new GradientPaint(0, 0, dark ? new Color(0x0D3A62) : PALE_BLUE,
                        width, height, dark ? NAVY : new Color(0xC9E5FF)));
                g.fillRect(0, 0, width, height);
                g.scale(width, height);
                Path2D wave = new Path2D.Double();
                wave.moveTo(0, 0.92);
                wave.curveTo(0.34, 0.54, 0.57, 1.2, 1, 0.55);
                wave.lineTo(1, 1);
                wave.lineTo(0, 1);
                wave.closePath();
                g.setColor(dark ? new Color(0x008B9F) : new Color(0x8ADFEB));
                g.fill(wave);
                Path2D lower = new Path2D.Double();
                lower.moveTo(0, 0.96);
                lower.curveTo(0.4, 0.69, 0.6, 1.27, 1, 0.72);
                lower.lineTo(1, 1);
                lower.lineTo(0, 1);
                lower.closePath();
                g.setColor(dark ? new Color(0x00B7BC) : new Color(0x52CBDE));
                g.fill(lower);
                g.dispose();
            }
        };
    }

    static JScrollPane entryList(DefaultListModel<AmbDemoSession.Entry> model, int height) {
        JList<AmbDemoSession.Entry> list = new JList<>(model);
        list.setFixedCellHeight(37);
        list.setCellRenderer((component, entry, index, selected, focus) -> {
            JPanel row = new JPanel(new BorderLayout(9, 0));
            row.setBackground(selected ? PALE_BLUE : index % 2 == 0 ? WHITE : CANVAS);
            row.setBorder(new EmptyBorder(0, 9, 0, 9));
            row.add(label(entry.success() ? "●" : "!", 13, true, entry.success() ? GREEN : RED),
                    BorderLayout.WEST);
            row.add(label(entry.message(), 13, false, INK), BorderLayout.CENTER);
            row.add(label(TIME.format(entry.time()), 12, false, MUTED), BorderLayout.EAST);
            return row;
        });
        JScrollPane scroll = new JScrollPane(list);
        scroll.setPreferredSize(new Dimension(0, height));
        scroll.setBorder(new LineBorder(BORDER, 1, true));
        scroll.getViewport().setBackground(WHITE);
        return scroll;
    }
}

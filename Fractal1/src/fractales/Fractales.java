/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package fractales;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import javax.swing.*;

public class Fractales extends JFrame {

    private final int MAX_ITER = 570;
    private double ZOOM = 200; // zoom dinámico
    private BufferedImage I;
    private double centerX = 0, centerY = 0; // centro dinámico

    public enum FractalType {
        MANDELBROT, JULIA, BURNING_SHIP, TRICORN
    }

    private FractalType type;
    private JComboBox<FractalType> comboBox;
    private FractalPanel fractalPanel;

    public Fractales() {
        super("Fractales interactivos");
        setBounds(100, 100, 800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // ComboBox arriba
        comboBox = new JComboBox<>(FractalType.values());
        comboBox.addActionListener(e -> {
            type = (FractalType) comboBox.getSelectedItem();
            drawFractal();
            fractalPanel.repaint();
        });

        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Selecciona fractal:"));
        topPanel.add(comboBox);
        add(topPanel, "North");

        // Panel para fractal
        fractalPanel = new FractalPanel();
        add(fractalPanel, "Center");

        // Inicializa con Mandelbrot
        type = FractalType.MANDELBROT;
        I = new BufferedImage(800, 550, BufferedImage.TYPE_INT_RGB);
        drawFractal();
    }

    private void drawFractal() {
        for (int y = 0; y < I.getHeight(); y++) {
            for (int x = 0; x < I.getWidth(); x++) {
                double zx = 0, zy = 0, tmp;
                double cX = (x - I.getWidth() / 2) / ZOOM + centerX;
                double cY = (y - I.getHeight() / 2) / ZOOM + centerY;
                int iter = MAX_ITER;

                switch (type) {
                    case MANDELBROT:
                        iter = mandelbrot(cX, cY);
                        break;
                    case JULIA:
                        iter = julia(cX, cY, -0.7, 0.27015);
                        break;
                    case BURNING_SHIP:
                        iter = burningShip(cX, cY);
                        break;
                    case TRICORN:
                        iter = tricorn(cX, cY);
                        break;
                }

                I.setRGB(x, y, iter | (iter << 8));
            }
        }
    }

    // Métodos fractales
    private int mandelbrot(double cX, double cY) {
        double zx = 0, zy = 0, tmp;
        int iter = MAX_ITER;
        while (zx * zx + zy * zy < 4 && iter > 0) {
            tmp = zx * zx - zy * zy + cX;
            zy = 2.0 * zx * zy + cY;
            zx = tmp;
            iter--;
        }
        return iter;
    }

    private int julia(double zx, double zy, double cX, double cY) {
        int iter = MAX_ITER;
        double tmp;
        while (zx * zx + zy * zy < 4 && iter > 0) {
            tmp = zx * zx - zy * zy + cX;
            zy = 2.0 * zx * zy + cY;
            zx = tmp;
            iter--;
        }
        return iter;
    }

    private int burningShip(double cX, double cY) {
        double zx = 0, zy = 0, tmp;
        int iter = MAX_ITER;
        while (zx * zx + zy * zy < 4 && iter > 0) {
            tmp = zx * zx - zy * zy + cX;
            zy = Math.abs(2.0 * zx * zy) + cY;
            zx = tmp;
            iter--;
        }
        return iter;
    }

    private int tricorn(double cX, double cY) {
        double zx = 0, zy = 0, tmp;
        int iter = MAX_ITER;
        while (zx * zx + zy * zy < 4 && iter > 0) {
            tmp = zx * zx - zy * zy + cX;
            zy = -2.0 * zx * zy + cY;
            zx = tmp;
            iter--;
        }
        return iter;
    }

    // Panel que dibuja el fractal y captura zoom
    private class FractalPanel extends JPanel {
        public FractalPanel() {
            // Zoom con clics
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    int x = e.getX();
                    int y = e.getY();

                    // Recalcula centro en base al clic
                    centerX += (x - I.getWidth() / 2) / ZOOM;
                    centerY += (y - I.getHeight() / 2) / ZOOM;

                    if (SwingUtilities.isLeftMouseButton(e)) {
                        ZOOM *= 1.5;
                    } else if (SwingUtilities.isRightMouseButton(e)) {
                        ZOOM /= 1.5;
                    }

                    drawFractal();
                    repaint();
                }
            });

            // Zoom con rueda del ratón
            addMouseWheelListener(e -> {
                int x = e.getX();
                int y = e.getY();

                // Recalcula centro en base al punto del ratón
                centerX += (x - I.getWidth() / 2) / ZOOM;
                centerY += (y - I.getHeight() / 2) / ZOOM;

                if (e.getWheelRotation() < 0) {
                    ZOOM *= 1.2; // acercar
                } else {
                    ZOOM /= 1.2; // alejar
                }

                drawFractal();
                repaint();
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.drawImage(I, 0, 0, this);
        }
    }

    public static void main(String[] args) {
        new Fractales().setVisible(true);
    }
}





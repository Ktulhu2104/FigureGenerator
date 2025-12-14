package com.drawinggenerator;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

class SingleFileDrawingApp {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            DrawingApp app = new DrawingApp();
            app.setVisible(true);
        });
    }
}

// ========== ГЛАВНОЕ ОКНО ПРИЛОЖЕНИЯ ==========
class DrawingApp extends JFrame {
    private DrawingPanel drawingPanel;
    private ControlPanel controlPanel;

    public DrawingApp() {
        setTitle("Генератор случайных рисунков - Курсовая работа");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        drawingPanel = new DrawingPanel();
        controlPanel = new ControlPanel(drawingPanel);

        add(controlPanel, BorderLayout.WEST);
        add(drawingPanel, BorderLayout.CENTER);

        setSize(1200, 800);
        setLocationRelativeTo(null);
    }
}

// ========== ПАРАМЕТРЫ ПРОГРАММЫ ==========
class Parameters {
    private int figureCount = 10;
    private List<FigureType> selectedFigureTypes = new ArrayList<>();
    private double xMin = -10;
    private double xMax = 10;
    private double yMin = -10;
    private double yMax = 10;
    private double density = 3.0;
    private boolean showGrid = true;

    public Parameters() {
        selectedFigureTypes.add(FigureType.LINE);
        selectedFigureTypes.add(FigureType.CIRCLE);
        selectedFigureTypes.add(FigureType.RECTANGLE);
        selectedFigureTypes.add(FigureType.TRIANGLE);
        selectedFigureTypes.add(FigureType.PARABOLA);
        selectedFigureTypes.add(FigureType.TRAPEZOID);
    }

    // Геттеры и сеттеры
    public int getFigureCount() { return figureCount; }
    public void setFigureCount(int count) { this.figureCount = count; }

    public List<FigureType> getSelectedFigureTypes() { return selectedFigureTypes; }
    public void setSelectedFigureTypes(List<FigureType> types) { this.selectedFigureTypes = types; }

    public double getXMin() { return xMin; }
    public void setXMin(double min) { this.xMin = min; }

    public double getXMax() { return xMax; }
    public void setXMax(double max) { this.xMax = max; }

    public double getYMin() { return yMin; }
    public void setYMin(double min) { this.yMin = min; }

    public double getYMax() { return yMax; }
    public void setYMax(double max) { this.yMax = max; }

    public double getDensity() { return density; }
    public void setDensity(double density) { this.density = density; }

    public boolean isShowGrid() { return showGrid; }
    public void setShowGrid(boolean show) { this.showGrid = show; }

    enum FigureType {
        LINE, CIRCLE, RECTANGLE, TRIANGLE, PARABOLA, TRAPEZOID
    }
}

// ========== АБСТРАКТНЫЙ КЛАСС ФИГУРЫ ==========
abstract class Figure {
    protected Color color;
    protected double x, y;
    protected double[] bounds; // [minX, maxX, minY, maxY] для определения границ фигуры

    public Figure(double x, double y) {
        this.x = x;
        this.y = y;
        Random rand = new Random();
        this.color = new Color(rand.nextInt(200), rand.nextInt(200), rand.nextInt(200));
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public abstract void draw(Graphics2D g2d, double scaleX, double scaleY,
                              double xMin, double yMin, int panelHeight,
                              double zoom, double offsetX, double offsetY);

    public double[] getBounds() {
        return bounds;
    }

    protected int toScreenX(double x, double scaleX, double xMin, double zoom, double offsetX) {
        return (int) (((x - offsetX) - xMin) * scaleX * zoom);
    }

    protected int toScreenY(double y, double scaleY, double yMin, int panelHeight, double zoom, double offsetY) {
        return panelHeight - (int) (((y - offsetY) - yMin) * scaleY * zoom);
    }

    protected double randomInRange(double min, double max, Random rand) {
        return min + rand.nextDouble() * (max - min);
    }

    // Проверка видимости фигуры при текущем масштабе и смещении
    public boolean isVisible(double viewMinX, double viewMaxX, double viewMinY, double viewMaxY) {
        if (bounds == null || bounds.length < 4) return true;

        double figMinX = bounds[0];
        double figMaxX = bounds[1];
        double figMinY = bounds[2];
        double figMaxY = bounds[3];

        // Проверяем пересечение прямоугольников
        return !(figMaxX < viewMinX || figMinX > viewMaxX ||
                figMaxY < viewMinY || figMinY > viewMaxY);
    }
}

// ========== КЛАССЫ КОНКРЕТНЫХ ФИГУР ==========
class Line extends Figure {
    private double x2, y2;

    public Line(double x1, double y1, double x2, double y2) {
        super(x1, y1);
        this.x2 = x2;
        this.y2 = y2;
        this.bounds = new double[]{
                Math.min(x1, x2), Math.max(x1, x2),
                Math.min(y1, y2), Math.max(y1, y2)
        };
    }

    @Override
    public void draw(Graphics2D g2d, double scaleX, double scaleY,
                     double xMin, double yMin, int panelHeight,
                     double zoom, double offsetX, double offsetY) {
        g2d.setColor(color);
        g2d.setStroke(new BasicStroke(2));

        int screenX1 = toScreenX(x, scaleX, xMin, zoom, offsetX);
        int screenY1 = toScreenY(y, scaleY, yMin, panelHeight, zoom, offsetY);
        int screenX2 = toScreenX(x2, scaleX, xMin, zoom, offsetX);
        int screenY2 = toScreenY(y2, scaleY, yMin, panelHeight, zoom, offsetY);

        g2d.drawLine(screenX1, screenY1, screenX2, screenY2);
    }
}

class Circle extends Figure {
    private double radius;

    public Circle(double centerX, double centerY, double radius) {
        super(centerX, centerY);
        this.radius = radius;
        this.bounds = new double[]{
                centerX - radius, centerX + radius,
                centerY - radius, centerY + radius
        };
    }

    @Override
    public void draw(Graphics2D g2d, double scaleX, double scaleY,
                     double xMin, double yMin, int panelHeight,
                     double zoom, double offsetX, double offsetY) {
        g2d.setColor(color);
        g2d.setStroke(new BasicStroke(2));

        int screenX = toScreenX(x - radius, scaleX, xMin, zoom, offsetX);
        int screenY = toScreenY(y + radius, scaleY, yMin, panelHeight, zoom, offsetY);
        int diameter = (int) (radius * 2 * scaleX * zoom);

        g2d.drawOval(screenX, screenY, diameter, diameter);
    }
}

class Rectangle extends Figure {
    private double width, height;

    public Rectangle(double x, double y, double width, double height) {
        super(x, y);
        this.width = width;
        this.height = height;
        this.bounds = new double[]{x, x + width, y, y + height};
    }

    @Override
    public void draw(Graphics2D g2d, double scaleX, double scaleY,
                     double xMin, double yMin, int panelHeight,
                     double zoom, double offsetX, double offsetY) {
        g2d.setColor(color);
        g2d.setStroke(new BasicStroke(2));

        int screenX = toScreenX(x, scaleX, xMin, zoom, offsetX);
        int screenY = toScreenY(y + height, scaleY, yMin, panelHeight, zoom, offsetY);
        int screenWidth = (int) (width * scaleX * zoom);
        int screenHeight = (int) (height * scaleY * zoom);

        g2d.drawRect(screenX, screenY, screenWidth, screenHeight);
    }
}

class Triangle extends Figure {
    private double x2, y2, x3, y3;

    public Triangle(double x1, double y1, double x2, double y2, double x3, double y3) {
        super(x1, y1);
        this.x2 = x2;
        this.y2 = y2;
        this.x3 = x3;
        this.y3 = y3;
        double minX = Math.min(Math.min(x1, x2), x3);
        double maxX = Math.max(Math.max(x1, x2), x3);
        double minY = Math.min(Math.min(y1, y2), y3);
        double maxY = Math.max(Math.max(y1, y2), y3);
        this.bounds = new double[]{minX, maxX, minY, maxY};
    }

    @Override
    public void draw(Graphics2D g2d, double scaleX, double scaleY,
                     double xMin, double yMin, int panelHeight,
                     double zoom, double offsetX, double offsetY) {
        g2d.setColor(color);
        g2d.setStroke(new BasicStroke(2));

        int[] xPoints = {
                toScreenX(x, scaleX, xMin, zoom, offsetX),
                toScreenX(x2, scaleX, xMin, zoom, offsetX),
                toScreenX(x3, scaleX, xMin, zoom, offsetX)
        };

        int[] yPoints = {
                toScreenY(y, scaleY, yMin, panelHeight, zoom, offsetY),
                toScreenY(y2, scaleY, yMin, panelHeight, zoom, offsetY),
                toScreenY(y3, scaleY, yMin, panelHeight, zoom, offsetY)
        };

        g2d.drawPolygon(xPoints, yPoints, 3);
    }
}

class Parabola extends Figure {
    private double a;
    private double width;

    public Parabola(double vertexX, double vertexY, double a, double width) {
        super(vertexX, vertexY);
        this.a = a;
        this.width = width;
        double halfWidth = width / 2;
        double maxY = Math.max(vertexY, vertexY + a * halfWidth * halfWidth);
        double minY = Math.min(vertexY, vertexY + a * halfWidth * halfWidth);
        this.bounds = new double[]{
                vertexX - halfWidth, vertexX + halfWidth,
                minY, maxY
        };
    }

    @Override
    public void draw(Graphics2D g2d, double scaleX, double scaleY,
                     double xMin, double yMin, int panelHeight,
                     double zoom, double offsetX, double offsetY) {
        g2d.setColor(color);
        g2d.setStroke(new BasicStroke(2));

        int steps = 50;
        int[] xPoints = new int[steps];
        int[] yPoints = new int[steps];

        for (int i = 0; i < steps; i++) {
            double t = (i / (double)(steps-1)) - 0.5;
            double px = x + t * width;
            double py = y + a * (t * width) * (t * width);

            xPoints[i] = toScreenX(px, scaleX, xMin, zoom, offsetX);
            yPoints[i] = toScreenY(py, scaleY, yMin, panelHeight, zoom, offsetY);
        }

        g2d.drawPolyline(xPoints, yPoints, steps);
    }
}

class Trapezoid extends Figure {
    private double base1, base2, height;
    private double angle;

    public Trapezoid(double centerX, double centerY, double base1, double base2,
                     double height, double angle) {
        super(centerX, centerY);
        this.base1 = base1;
        this.base2 = base2;
        this.height = height;
        this.angle = angle;

        double offset1 = (base2 - base1) / 2;
        double x1 = centerX - base1/2;
        double x2 = centerX + base1/2;
        double x3 = centerX + base2/2 + offset1 * Math.tan(angle);
        double x4 = centerX - base2/2 + offset1 * Math.tan(angle);

        double minX = Math.min(Math.min(x1, x2), Math.min(x3, x4));
        double maxX = Math.max(Math.max(x1, x2), Math.max(x3, x4));
        double minY = centerY - height/2;
        double maxY = centerY + height/2;

        this.bounds = new double[]{minX, maxX, minY, maxY};
    }

    @Override
    public void draw(Graphics2D g2d, double scaleX, double scaleY,
                     double xMin, double yMin, int panelHeight,
                     double zoom, double offsetX, double offsetY) {
        g2d.setColor(color);
        g2d.setStroke(new BasicStroke(2));

        double offset1 = (base2 - base1) / 2;

        double x1 = x - base1/2;
        double y1 = y - height/2;

        double x2 = x + base1/2;
        double y2 = y - height/2;

        double x3 = x + base2/2 + offset1 * Math.tan(angle);
        double y3 = y + height/2;

        double x4 = x - base2/2 + offset1 * Math.tan(angle);
        double y4 = y + height/2;

        int[] xPoints = {
                toScreenX(x1, scaleX, xMin, zoom, offsetX),
                toScreenX(x2, scaleX, xMin, zoom, offsetX),
                toScreenX(x3, scaleX, xMin, zoom, offsetX),
                toScreenX(x4, scaleX, xMin, zoom, offsetX)
        };

        int[] yPoints = {
                toScreenY(y1, scaleY, yMin, panelHeight, zoom, offsetY),
                toScreenY(y2, scaleY, yMin, panelHeight, zoom, offsetY),
                toScreenY(y3, scaleY, yMin, panelHeight, zoom, offsetY),
                toScreenY(y4, scaleY, yMin, panelHeight, zoom, offsetY)
        };

        g2d.drawPolygon(xPoints, yPoints, 4);
    }
}

// ========== ГЕНЕРАТОР ФИГУР ==========
class FigureGenerator {
    private Parameters params;
    private Random rand;

    public FigureGenerator(Parameters params) {
        this.params = params;
        this.rand = new Random();
    }

    public List<Figure> generateRandomFigures() {
        List<Figure> figures = new ArrayList<>();
        List<Parameters.FigureType> availableTypes = params.getSelectedFigureTypes();

        if (availableTypes.isEmpty()) {
            return figures;
        }

        List<double[]> clusterCenters = generateClusterCenters();

        for (int i = 0; i < params.getFigureCount(); i++) {
            Parameters.FigureType type = availableTypes.get(rand.nextInt(availableTypes.size()));
            double[] position = generatePositionWithDensity(clusterCenters);
            double posX = position[0];
            double posY = position[1];

            Figure figure = createRandomFigure(type, posX, posY);
            if (figure != null) {
                figures.add(figure);
            }
        }

        return figures;
    }

    private List<double[]> generateClusterCenters() {
        List<double[]> centers = new ArrayList<>();
        double density = params.getDensity();
        int clusterCount = (int) Math.max(1, density);

        for (int i = 0; i < clusterCount; i++) {
            double centerX = randomInRange(params.getXMin(), params.getXMax());
            double centerY = randomInRange(params.getYMin(), params.getYMax());
            centers.add(new double[]{centerX, centerY});
        }

        return centers;
    }

    private double[] generatePositionWithDensity(List<double[]> clusterCenters) {
        double density = params.getDensity();

        if (density < 0.5 || clusterCenters.isEmpty()) {
            double posX = randomInRange(params.getXMin(), params.getXMax());
            double posY = randomInRange(params.getYMin(), params.getYMax());
            return new double[]{posX, posY};
        } else {
            double[] center = clusterCenters.get(rand.nextInt(clusterCenters.size()));
            double spread = Math.min(params.getXMax() - params.getXMin(),
                    params.getYMax() - params.getYMin()) / (density * 2);

            double posX = center[0] + rand.nextGaussian() * spread;
            double posY = center[1] + rand.nextGaussian() * spread;

            posX = Math.max(params.getXMin(), Math.min(params.getXMax(), posX));
            posY = Math.max(params.getYMin(), Math.min(params.getYMax(), posY));

            return new double[]{posX, posY};
        }
    }

    private Figure createRandomFigure(Parameters.FigureType type, double posX, double posY) {
        double areaWidth = params.getXMax() - params.getXMin();
        double areaHeight = params.getYMax() - params.getYMin();

        switch (type) {
            case LINE:
                double length = randomInRange(areaWidth * 0.1, areaWidth * 0.3);
                double angle = rand.nextDouble() * 2 * Math.PI;
                double x2 = posX + Math.cos(angle) * length;
                double y2 = posY + Math.sin(angle) * length;
                x2 = Math.max(params.getXMin(), Math.min(params.getXMax(), x2));
                y2 = Math.max(params.getYMin(), Math.min(params.getYMax(), y2));
                return new Line(posX, posY, x2, y2);

            case CIRCLE:
                double maxRadius = Math.min(
                        Math.min(posX - params.getXMin(), params.getXMax() - posX),
                        Math.min(posY - params.getYMin(), params.getYMax() - posY)
                );
                double radius = randomInRange(maxRadius * 0.1, maxRadius * 0.5);
                return new Circle(posX, posY, radius);

            case RECTANGLE:
                double maxWidth = Math.min(areaWidth * 0.4, params.getXMax() - posX);
                double maxHeight = Math.min(areaHeight * 0.4, params.getYMax() - posY);
                double width = randomInRange(areaWidth * 0.05, maxWidth);
                double height = randomInRange(areaHeight * 0.05, maxHeight);
                return new Rectangle(posX, posY, width, height);

            case TRIANGLE:
                double size = areaWidth * 0.2;
                double x2_t = posX + randomInRange(-size, size);
                double y2_t = posY + randomInRange(-size, size);
                double x3_t = posX + randomInRange(-size, size);
                double y3_t = posY + randomInRange(-size, size);
                x2_t = Math.max(params.getXMin(), Math.min(params.getXMax(), x2_t));
                y2_t = Math.max(params.getYMin(), Math.min(params.getYMax(), y2_t));
                x3_t = Math.max(params.getXMin(), Math.min(params.getXMax(), x3_t));
                y3_t = Math.max(params.getYMin(), Math.min(params.getYMax(), y3_t));
                return new Triangle(posX, posY, x2_t, y2_t, x3_t, y3_t);

            case PARABOLA:
                double a = randomInRange(-2.0, 2.0);
                double parabolaWidth = randomInRange(areaWidth * 0.1, areaWidth * 0.4);
                return new Parabola(posX, posY, a, parabolaWidth);

            case TRAPEZOID:
                double base1 = randomInRange(areaWidth * 0.05, areaWidth * 0.3);
                double base2 = randomInRange(areaWidth * 0.05, areaWidth * 0.3);
                double trapezoidHeight = randomInRange(areaHeight * 0.05, areaHeight * 0.2);
                double trapezoidAngle = randomInRange(-Math.PI/6, Math.PI/6);
                return new Trapezoid(posX, posY, base1, base2, trapezoidHeight, trapezoidAngle);

            default:
                return new Circle(posX, posY, areaWidth * 0.1);
        }
    }

    private double randomInRange(double min, double max) {
        return min + rand.nextDouble() * (max - min);
    }
}

// ========== ПАНЕЛЬ ОТРИСОВКИ С МАСШТАБИРОВАНИЕМ ==========
class DrawingPanel extends JPanel {
    private List<Figure> figures = new ArrayList<>();
    private Parameters params = new Parameters();

    // Параметры масштабирования и перемещения
    private double zoom = 1.0;
    private double offsetX = 0.0;
    private double offsetY = 0.0;

    // Для перетаскивания мышкой
    private Point dragStart = null;

    public DrawingPanel() {
        setBackground(Color.WHITE);

        // Добавляем слушатели для масштабирования колесиком мыши
        addMouseWheelListener(new MouseWheelListener() {
            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                double zoomFactor = 1.1;
                double oldZoom = zoom;

                if (e.getWheelRotation() < 0) {
                    // Приближение
                    zoom *= zoomFactor;
                } else {
                    // Отдаление
                    zoom /= zoomFactor;
                }

                // Ограничиваем масштаб
                zoom = Math.max(0.1, Math.min(10.0, zoom));

                // Корректируем смещение для масштабирования относительно курсора
                if (oldZoom != zoom) {
                    Point mousePos = e.getPoint();
                    double worldX = offsetX + mousePos.x / (getWidth() / (params.getXMax() - params.getXMin()) / oldZoom);
                    double worldY = offsetY - mousePos.y / (getHeight() / (params.getYMax() - params.getYMin()) / oldZoom);

                    offsetX = worldX - mousePos.x / (getWidth() / (params.getXMax() - params.getXMin()) / zoom);
                    offsetY = worldY + mousePos.y / (getHeight() / (params.getYMax() - params.getYMin()) / zoom);
                }

                repaint();
            }
        });

        // Добавляем слушатели для перетаскивания
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON2 ||
                        (e.getButton() == MouseEvent.BUTTON1 && e.isControlDown())) {
                    dragStart = e.getPoint();
                    setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                dragStart = null;
                setCursor(Cursor.getDefaultCursor());
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (dragStart != null) {
                    Point dragEnd = e.getPoint();
                    double scaleX = getWidth() / (params.getXMax() - params.getXMin());
                    double scaleY = getHeight() / (params.getYMax() - params.getYMin());

                    offsetX -= (dragEnd.x - dragStart.x) / (scaleX * zoom);
                    offsetY += (dragEnd.y - dragStart.y) / (scaleY * zoom);

                    dragStart = dragEnd;
                    repaint();
                }
            }
        });

        // Добавляем слушатели для горячих клавиш
        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                double moveStep = (params.getXMax() - params.getXMin()) / 10 / zoom;

                switch (e.getKeyCode()) {
                    case KeyEvent.VK_UP:
                        offsetY -= moveStep;
                        break;
                    case KeyEvent.VK_DOWN:
                        offsetY += moveStep;
                        break;
                    case KeyEvent.VK_LEFT:
                        offsetX -= moveStep;
                        break;
                    case KeyEvent.VK_RIGHT:
                        offsetX += moveStep;
                        break;
                    case KeyEvent.VK_PLUS:
                    case KeyEvent.VK_EQUALS:
                        zoom *= 1.1;
                        zoom = Math.min(10.0, zoom);
                        break;
                    case KeyEvent.VK_MINUS:
                        zoom /= 1.1;
                        zoom = Math.max(0.1, zoom);
                        break;
                    case KeyEvent.VK_0:
                        zoom = 1.0;
                        offsetX = 0.0;
                        offsetY = 0.0;
                        break;
                }
                repaint();
            }
        });
    }

    public void generateRandomFigures(Parameters params) {
        this.params = params;
        FigureGenerator generator = new FigureGenerator(params);
        figures = generator.generateRandomFigures();
        // Сброс масштабирования и смещения при новой генерации
        zoom = 1.0;
        offsetX = 0.0;
        offsetY = 0.0;
        repaint();
        requestFocus(); // Получаем фокус для работы горячих клавиш
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        double baseScaleX = getWidth() / (params.getXMax() - params.getXMin());
        double baseScaleY = getHeight() / (params.getYMax() - params.getYMin());

        // Вычисляем видимую область с учетом масштаба и смещения
        double viewWidth = (params.getXMax() - params.getXMin()) / zoom;
        double viewHeight = (params.getYMax() - params.getYMin()) / zoom;
        double viewMinX = params.getXMin() + offsetX;
        double viewMaxX = viewMinX + viewWidth;
        double viewMinY = params.getYMin() + offsetY;
        double viewMaxY = viewMinY + viewHeight;

        if (params.isShowGrid()) {
            drawGrid(g2d, baseScaleX, baseScaleY, viewMinX, viewMaxX, viewMinY, viewMaxY);
        }

        drawAxes(g2d, baseScaleX, baseScaleY, viewMinX, viewMaxX, viewMinY, viewMaxY);

        // Рисуем только видимые фигуры
        int visibleCount = 0;
        for (Figure figure : figures) {
            if (figure.isVisible(viewMinX, viewMaxX, viewMinY, viewMaxY)) {
                figure.draw(g2d, baseScaleX, baseScaleY,
                        params.getXMin(), params.getYMin(), getHeight(),
                        zoom, offsetX, offsetY);
                visibleCount++;
            }
        }

        drawInfo(g2d, visibleCount, viewMinX, viewMaxX, viewMinY, viewMaxY);
    }

    private void drawGrid(Graphics2D g2d, double scaleX, double scaleY,
                          double viewMinX, double viewMaxX, double viewMinY, double viewMaxY) {
        g2d.setColor(new Color(220, 220, 220));
        g2d.setStroke(new BasicStroke(1));

        // Рисуем только линии в видимой области
        int startX = (int) Math.floor(viewMinX);
        int endX = (int) Math.ceil(viewMaxX);
        int startY = (int) Math.floor(viewMinY);
        int endY = (int) Math.ceil(viewMaxY);

        // Вертикальные линии
        for (int x = startX; x <= endX; x++) {
            int screenX = toScreenX(x, scaleX, params.getXMin(), zoom, offsetX);
            g2d.drawLine(screenX, 0, screenX, getHeight());
        }

        // Горизонтальные линии
        for (int y = startY; y <= endY; y++) {
            int screenY = toScreenY(y, scaleY, params.getYMin(), getHeight(), zoom, offsetY);
            g2d.drawLine(0, screenY, getWidth(), screenY);
        }
    }

    private void drawAxes(Graphics2D g2d, double scaleX, double scaleY,
                          double viewMinX, double viewMaxX, double viewMinY, double viewMaxY) {
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(2));

        // Рисуем оси, если они видны
        if (0 >= viewMinX && 0 <= viewMaxX) {
            int zeroX = toScreenX(0, scaleX, params.getXMin(), zoom, offsetX);
            if (zeroX >= 0 && zeroX <= getWidth()) {
                g2d.drawLine(zeroX, 0, zeroX, getHeight());
                g2d.setFont(new Font("Arial", Font.PLAIN, 12));
                g2d.drawString("Y", zeroX + 5, 15);
            }
        }

        if (0 >= viewMinY && 0 <= viewMaxY) {
            int zeroY = toScreenY(0, scaleY, params.getYMin(), getHeight(), zoom, offsetY);
            if (zeroY >= 0 && zeroY <= getHeight()) {
                g2d.drawLine(0, zeroY, getWidth(), zeroY);
                g2d.drawString("X", getWidth() - 20, zeroY - 5);
            }
        }
    }

    private void drawInfo(Graphics2D g2d, int visibleCount,
                          double viewMinX, double viewMaxX, double viewMinY, double viewMaxY) {
        g2d.setColor(Color.DARK_GRAY);
        g2d.setFont(new Font("Arial", Font.PLAIN, 12));

        String info = String.format("Фигур: %d/%d | Масштаб: %.2fx | Видимая область: [%.1f, %.1f]x[%.1f, %.1f]",
                visibleCount, figures.size(), zoom, viewMinX, viewMaxX, viewMinY, viewMaxY);
        g2d.drawString(info, 10, 20);

        // Подсказки по управлению
        String controls = "Управление: Ctrl+ЛКМ - перемещение | Колесо мыши - масштаб | Стрелки - движение | +/- - масштаб | 0 - сброс";
        g2d.drawString(controls, 10, getHeight() - 10);
    }

    private int toScreenX(double x, double scaleX, double xMin, double zoom, double offsetX) {
        return (int) (((x - offsetX) - xMin) * scaleX * zoom);
    }

    private int toScreenY(double y, double scaleY, double yMin, int panelHeight, double zoom, double offsetY) {
        return panelHeight - (int) (((y - offsetY) - yMin) * scaleY * zoom);
    }
}

// ========== ПАНЕЛЬ УПРАВЛЕНИЯ ==========
class ControlPanel extends JPanel {
    private DrawingPanel drawingPanel;
    private Parameters params;

    private JSpinner figureCountSpinner;
    private JTextField xMinField, xMaxField, yMinField, yMaxField;
    private JSlider densitySlider;
    private JCheckBox gridCheckBox;

    private JCheckBox lineCheckBox, circleCheckBox, rectangleCheckBox;
    private JCheckBox triangleCheckBox, parabolaCheckBox, trapezoidCheckBox;

    // Элементы для управления масштабом
    private JButton zoomInButton, zoomOutButton, resetViewButton;
    private JLabel zoomLabel;

    public ControlPanel(DrawingPanel drawingPanel) {
        this.drawingPanel = drawingPanel;
        this.params = new Parameters();

        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(350, 700));
        setBackground(new Color(245, 245, 245));

        JScrollPane scrollPane = new JScrollPane(createMainPanel());
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel createMainPanel() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(new Color(245, 245, 245));

        mainPanel.add(createGeneralParamsPanel());
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        mainPanel.add(createCoordinateAreaPanel());
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        mainPanel.add(createDensityPanel());
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        mainPanel.add(createFigureTypesPanel());
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        mainPanel.add(createZoomControlsPanel());
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        mainPanel.add(createGenerateButton());
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        mainPanel.add(createControlsHelpPanel());

        return mainPanel;
    }

    private JPanel createGeneralParamsPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Общие параметры"));
        panel.setBackground(Color.WHITE);

        panel.add(new JLabel("Количество фигур:"));
        figureCountSpinner = new JSpinner(new SpinnerNumberModel(10, 1, 200, 1));
        panel.add(figureCountSpinner);

        panel.add(new JLabel("Показать сетку:"));
        gridCheckBox = new JCheckBox("", true);
        panel.add(gridCheckBox);

        return panel;
    }

    private JPanel createCoordinateAreaPanel() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Координатная область"));
        panel.setBackground(Color.WHITE);

        panel.add(new JLabel("X min:"));
        xMinField = new JTextField("-20");
        panel.add(xMinField);

        panel.add(new JLabel("X max:"));
        xMaxField = new JTextField("20");
        panel.add(xMaxField);

        panel.add(new JLabel("Y min:"));
        yMinField = new JTextField("-20");
        panel.add(yMinField);

        panel.add(new JLabel("Y max:"));
        yMaxField = new JTextField("20");
        panel.add(yMaxField);

        return panel;
    }

    private JPanel createDensityPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Кучность распределения"));
        panel.setBackground(Color.WHITE);

        densitySlider = new JSlider(0, 10, 3);
        densitySlider.setMajorTickSpacing(2);
        densitySlider.setMinorTickSpacing(1);
        densitySlider.setPaintTicks(true);
        densitySlider.setPaintLabels(true);

        JLabel label = new JLabel("Кучность: 3.0 (средняя)");
        densitySlider.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                int value = densitySlider.getValue();
                String desc;
                if (value <= 2) desc = "равномерно";
                else if (value <= 4) desc = "слабая";
                else if (value <= 6) desc = "средняя";
                else if (value <= 8) desc = "сильная";
                else desc = "очень сильная";
                label.setText(String.format("Кучность: %.1f (%s)", value/2.0, desc));
            }
        });

        panel.add(label, BorderLayout.NORTH);
        panel.add(densitySlider, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createFigureTypesPanel() {
        JPanel panel = new JPanel(new GridLayout(6, 1, 5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Типы фигур для генерации"));
        panel.setBackground(Color.WHITE);

        lineCheckBox = new JCheckBox("Линии", true);
        circleCheckBox = new JCheckBox("Окружности", true);
        rectangleCheckBox = new JCheckBox("Прямоугольники", true);
        triangleCheckBox = new JCheckBox("Треугольники", true);
        parabolaCheckBox = new JCheckBox("Параболы", true);
        trapezoidCheckBox = new JCheckBox("Трапеции", true);

        panel.add(lineCheckBox);
        panel.add(circleCheckBox);
        panel.add(rectangleCheckBox);
        panel.add(triangleCheckBox);
        panel.add(parabolaCheckBox);
        panel.add(trapezoidCheckBox);

        return panel;
    }

    private JPanel createZoomControlsPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 3, 5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Управление видом"));
        panel.setBackground(Color.WHITE);

        zoomInButton = new JButton("+ Приблизить");
        zoomOutButton = new JButton("- Отдалить");
        resetViewButton = new JButton("Сброс вида");
        zoomLabel = new JLabel("Масштаб: 1.0x", SwingConstants.CENTER);

        zoomInButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                drawingPanel.requestFocus();
                // Симулируем нажатие клавиши "+"
                KeyEvent keyEvent = new KeyEvent(drawingPanel, KeyEvent.KEY_PRESSED,
                        System.currentTimeMillis(), 0, KeyEvent.VK_PLUS, '+');
                drawingPanel.dispatchEvent(keyEvent);
            }
        });

        zoomOutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                drawingPanel.requestFocus();
                // Симулируем нажатие клавиши "-"
                KeyEvent keyEvent = new KeyEvent(drawingPanel, KeyEvent.KEY_PRESSED,
                        System.currentTimeMillis(), 0, KeyEvent.VK_MINUS, '-');
                drawingPanel.dispatchEvent(keyEvent);
            }
        });

        resetViewButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                drawingPanel.requestFocus();
                // Симулируем нажатие клавиши "0"
                KeyEvent keyEvent = new KeyEvent(drawingPanel, KeyEvent.KEY_PRESSED,
                        System.currentTimeMillis(), 0, KeyEvent.VK_0, '0');
                drawingPanel.dispatchEvent(keyEvent);
            }
        });

        panel.add(zoomInButton);
        panel.add(zoomLabel);
        panel.add(zoomOutButton);
        panel.add(resetViewButton);
        panel.add(new JLabel(""));
        panel.add(new JLabel(""));

        // Таймер для обновления информации о масштабе
        Timer timer = new Timer(100, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Можно добавить отображение текущего масштаба, если нужно
            }
        });
        timer.start();

        return panel;
    }

    private JPanel createControlsHelpPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("Управление просмотром"));
        panel.setBackground(Color.WHITE);

        JTextArea helpText = new JTextArea();
        helpText.setText("Управление в области просмотра:\n" +
                "• Колесо мыши - масштабирование\n" +
                "• Ctrl + ЛКМ - перемещение\n" +
                "• Стрелки - перемещение\n" +
                "• +/- - масштабирование\n" +
                "• 0 - сброс вида\n" +
                "• Клик в область - фокус для клавиш");
        helpText.setEditable(false);
        helpText.setBackground(Color.WHITE);
        helpText.setFont(new Font("Monospaced", Font.PLAIN, 11));

        panel.add(helpText);
        return panel;
    }

    private JPanel createGenerateButton() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);

        JButton generateButton = new JButton("СГЕНЕРИРОВАТЬ СЛУЧАЙНЫЙ РИСУНОК");
        generateButton.setFont(new Font("Arial", Font.BOLD, 14));
        generateButton.setBackground(new Color(70, 130, 180));
        generateButton.setForeground(Color.WHITE);
        generateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateParameters();
                drawingPanel.generateRandomFigures(params);
            }
        });

        panel.add(generateButton);
        return panel;
    }

    private void updateParameters() {
        params.setFigureCount((Integer) figureCountSpinner.getValue());
        params.setShowGrid(gridCheckBox.isSelected());

        try {
            params.setXMin(Double.parseDouble(xMinField.getText()));
            params.setXMax(Double.parseDouble(xMaxField.getText()));
            params.setYMin(Double.parseDouble(yMinField.getText()));
            params.setYMax(Double.parseDouble(yMaxField.getText()));

            if (params.getXMin() >= params.getXMax() || params.getYMin() >= params.getYMax()) {
                throw new NumberFormatException("Некорректные границы области");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка в координатах! Убедитесь, что min < max.",
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
            return;
        }

        params.setDensity(densitySlider.getValue() / 2.0);

        List<Parameters.FigureType> selectedTypes = new ArrayList<>();

        if (lineCheckBox.isSelected()) selectedTypes.add(Parameters.FigureType.LINE);
        if (circleCheckBox.isSelected()) selectedTypes.add(Parameters.FigureType.CIRCLE);
        if (rectangleCheckBox.isSelected()) selectedTypes.add(Parameters.FigureType.RECTANGLE);
        if (triangleCheckBox.isSelected()) selectedTypes.add(Parameters.FigureType.TRIANGLE);
        if (parabolaCheckBox.isSelected()) selectedTypes.add(Parameters.FigureType.PARABOLA);
        if (trapezoidCheckBox.isSelected()) selectedTypes.add(Parameters.FigureType.TRAPEZOID);

        if (selectedTypes.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Выберите хотя бы один тип фигуры!",
                    "Ошибка", JOptionPane.WARNING_MESSAGE);
            return;
        }

        params.setSelectedFigureTypes(selectedTypes);
    }
}
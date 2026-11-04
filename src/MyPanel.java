import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.security.cert.PolicyNode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;

public class MyPanel extends JPanel implements ActionListener, KeyListener ,MouseListener {

    int panelS = 400;
    int PANEL_WIDTH = panelS;
    int PANEL_HEIGHT = panelS;
    int rows = 2;
    int cols = rows;
    double repeat = 1;
    double layers = 6;
    double lacunarity = 2;
    double amplitude = 1;
    double persistance = .3;
    double scaleX = (double) PANEL_WIDTH / cols;
    double scaleY = (double) PANEL_HEIGHT / rows;
    double max,min;
    BufferedImage[] terrains = new BufferedImage[7];
    int[] counts = new int[7];
    Vector[][] rays = new Vector[rows+1][cols+1];
    double[][] speed = new double[rows+1][cols+1];
    double[][] grid = new double[PANEL_WIDTH][PANEL_HEIGHT];
    int tick = 0;
    double startTime = System.currentTimeMillis();
    Timer timer;
    Random rand = new Random(12);


    MyPanel() throws IOException {
        for (int i = 0; i < rows+1; i++) {
            for (int j = 0; j < cols+1; j++) {
                double random = rand.nextDouble();
                rays[i][j] = new Vector(Math.cos(random*360),Math.sin(random*360));
                speed[i][j] = .1;
            }
        }
        terrains[0] = ImageIO.read(new File("textures/ocean.png"));
        terrains[1] = ImageIO.read(new File("textures/shallow.png"));
        terrains[2] = ImageIO.read(new File("textures/sand.png"));
        terrains[3] = ImageIO.read(new File("textures/dirt.png"));
        terrains[4] = ImageIO.read(new File("textures/grass.png"));
        terrains[5] = ImageIO.read(new File("textures/rock.png"));
        terrains[6] = ImageIO.read(new File("textures/snow.png"));
        this.setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        this.setBackground(Color.BLACK);
        this.setFocusable(true);
        this.addKeyListener(this);
        this.addMouseListener(this);
        timer = new Timer(1, this);
        timer.start();
    }

    public void paint(Graphics g) {
        super.paint(g);
        Graphics2D g2d = (Graphics2D) g;
        //drawTerrainImage(g2d);
        drawTerrainColor(g2d);
        //drawRays(g2d);

    }

    private void drawTerrainColor(Graphics2D g2d) {
        for(int i = 0; i < PANEL_WIDTH; i++) {
            for(int j = 0; j < PANEL_HEIGHT; j++) {
                double noise = (map(grid[i][j])*7);
                int idx = (int) noise;
                Color pixel = rainbow(noise/2);
                g2d.setColor(pixel);
                g2d.fillRect(i, j, 1, 1);
            }
        }
    }

    private void drawTerrainImage(Graphics2D g2d) {
        for(int i = 0; i < PANEL_WIDTH; i++) {
            for(int j = 0; j < PANEL_HEIGHT; j++) {
                double noise = (map(grid[i][j])*7);
                int idx = (int) noise;
                Color pixel = new Color(terrains[idx].getRGB(i,j));
                double close = noise%1;
                if(idx!=0){
                    pixel = mix(new Color(terrains[idx-1].getRGB(i,j)),pixel,1-close,close);
                }
                g2d.setColor(pixel);
                g2d.fillRect(i, j, 1, 1);
            }
        }
    }

    private void drawRays(Graphics2D g2d) {
        g2d.setColor(Color.WHITE);
        for(int i = 0 ; i < rows+1;i ++) {
            for(int j = 0 ; j < cols+1;j ++) {
                g2d.drawLine((int) (scaleX*i), (int) (scaleY*j), (int) (10*rays[i][j].x+scaleX*i), (int) (10*rays[i][j].y+scaleY*j));
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        tick++;
        perlin();
        repaint();
        for(int i = 0; i < rows+1;i++){
            for(int j = 0; j < cols+1; j++){
                rays[i][j] = rays[i][j].rotate(speed[i][j]);
            }
        }
        //layer();
        PANEL_WIDTH = super.getWidth();
        PANEL_HEIGHT = super.getHeight();
    }

    private void layer() {
        if(tick%repeat==0){
            amplitude *= persistance;
            rows *= (int) lacunarity;
            cols *= (int) lacunarity;
            scaleX = (double) PANEL_WIDTH / cols;
            scaleY = (double) PANEL_HEIGHT / rows;
            rays = new Vector[rows+1][cols+1];
        }
        for (int i = 0; i < rows+1; i++) {
            for (int j = 0; j < cols+1; j++) {
                rays[i][j] = new Vector(Math.cos(rand.nextDouble()*360),Math.sin(rand.nextDouble()*360));
            }
        }
        if(tick==layers*repeat){
            System.out.println(System.currentTimeMillis()-startTime);
            Arrays.stream(counts).forEach(System.out::println);
            timer.stop();
        }
    }

    private void perlin() {
        max = grid[0][0];
        min = grid[0][0];
        for(int i = 0; i < PANEL_WIDTH; i++) {
            for(int j = 0; j < PANEL_HEIGHT; j++) {
                int rayX = (int) ((1.0*i)/PANEL_WIDTH*(rows));
                int rayY = (int) ((1.0*j)/PANEL_HEIGHT*(cols));
                double leftX = ((i%scaleX)/scaleX);
                double rightX = ((i%scaleX-scaleX)/scaleY);
                double topY = ((j%scaleY)/scaleX);
                double bottomY = ((j%scaleY-scaleY)/scaleY);
                double q = rays[rayX][rayY].dotProd(leftX,topY);
                double r = rays[rayX+1][rayY].dotProd(rightX,topY);
                double s = rays[rayX][rayY+1].dotProd(leftX,bottomY);
                double t = rays[rayX+1][rayY+1].dotProd(rightX,bottomY);

                double st = lerp(s,t,smooth( leftX ));
                double qr = lerp(q,r,smooth( leftX ));
                double prod = lerp(qr,st,smooth( topY ));
                grid[i][j] = prod*amplitude;
                max = Math.max(max,grid[i][j]);
                min = Math.min(min,grid[i][j]);
            }
        }
    }

    public double map(double a){
        double n = (a-min)/(max-min);
        return n-0.00000001;
    }
    public double lerp(double x,double y,double a) {
        return x+(y-x)*a;
    }
    public double smooth(double x) {
        return 6*x*x*x*x*x -15*x*x*x*x + 10*x*x*x;
    }
    public Color rainbow(double x){
        int red = (int) (255*(Math.cos(x)+1)/2);
        int green = (int) (255*(Math.cos(x+2*Math.PI/3)+1)/2);
        int blue = (int) (255*(Math.cos(x+4*Math.PI/3)+1)/2);
        return new Color(red,green,blue);
    }
    public Color mix(Color c1, Color c2,double s1, double s2) {
        int r = (int) (c1.getRed()*s1 + c2.getRed()*s2);
        int g = (int) (c1.getGreen()*s1 + c2.getGreen()*s2);
        int b = (int) (c1.getBlue()*s1 + c2.getBlue()*s2);
        return new Color(r, g, b);
    }
    public BufferedImage gaussian(BufferedImage img){
        float[] matrix = {
                1/273f, 4/273f, 7/273f, 4/273f, 1/273f,
                4/273f, 16/273f, 26/273f, 16/273f, 4/273f,
                7/273f, 26/273f, 41/273f, 26/273f, 7/273f,
                4/273f, 16/273f, 26/273f, 16/273f, 4/273f,
                1/273f, 4/273f, 7/273f, 4/273f, 1/273f

        };
        Kernel kernel = new Kernel(5, 5, matrix);
        ConvolveOp op = new ConvolveOp(kernel, ConvolveOp.EDGE_NO_OP, null);
        return op.filter(img,null);
    }


    @Override
    public void keyTyped(KeyEvent e) {

    }

    @Override
    public void keyPressed(KeyEvent e) {
        switch(e.getKeyCode())
        {
        }
        System.out.println(e.getKeyCode());
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }

    @Override
    public void mouseClicked(MouseEvent e) {

    }

    @Override
    public void mousePressed(MouseEvent e) {
    }

    @Override
    public void mouseReleased(MouseEvent e) {
    }

    @Override
    public void mouseEntered(MouseEvent e) {

    }

    @Override
    public void mouseExited(MouseEvent e) {

    }
}
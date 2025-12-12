package proyecto;

import com.jogamp.opengl.glu.GLU;
import com.jogamp.opengl.util.gl2.GLUT;
import com.jogamp.opengl.GL;
import static com.jogamp.opengl.GL.GL_DEPTH_TEST;
import static com.jogamp.opengl.GL.GL_LEQUAL;
import static com.jogamp.opengl.GL.GL_TEXTURE_2D;
import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLAutoDrawable;
import com.jogamp.opengl.GLEventListener;
import com.jogamp.opengl.util.texture.Texture;
import com.jogamp.opengl.util.texture.TextureIO;

import com.jogamp.opengl.awt.GLJPanel;
import static com.jogamp.opengl.fixedfunc.GLLightingFunc.GL_SMOOTH;
import static com.jogamp.opengl.fixedfunc.GLMatrixFunc.GL_MODELVIEW;
import static com.jogamp.opengl.fixedfunc.GLMatrixFunc.GL_PROJECTION;
import com.jogamp.opengl.util.FPSAnimator;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.io.InputStream;

class Proyecto extends GLJPanel implements GLEventListener, KeyListener {

    private static String TITLE = "Among Us";
    private static final int CANVAS_WIDTH = 800;
    private static final int CANVAS_HEIGHT = 600;
    private static final int FPS = 60;
    
    // Variables de iluminación
    private float lightX = 5.0f;
    private float lightY = 5.0f;
    private float lightZ = 5.0f;
    private float lightSpeed = 0.2f;
    
    // Variables de cámara
    private float camX = 0.0f;
    private float camY = 2.0f;
    private float camZ = 15.0f;
    
    // Variables de animación
    private float rotationAngle = 0.0f;
    private float rotationSpeed = 1.0f;
    private float bounceOffset = 0.0f;
    private float bounceSpeed = 0.03f;
    private float bounceDirection = 1.0f;
    
    // Variables de movimiento del Among Us
    private float amongUsX = 0.0f;
    private float amongUsY = 0.0f;
    private float amongUsZ = 0.0f;
    private float moveSpeed = 0.3f;
    
    // Variables de textura
    private Texture amongUsTexture;
    private boolean textureLoaded = false;
    
    // Colores para materiales
    final float[] colorRed = {0.86f, 0.08f, 0.24f, 1.0f};    // Rojo Among Us
    final float[] colorDarkRed = {0.6f, 0.0f, 0.1f, 1.0f};   // Rojo oscuro para patas
    final float[] colorVisor = {0.53f, 0.81f, 0.92f, 1.0f};  // Azul visor
    final float[] colorBlack = {0.1f, 0.1f, 0.1f, 1.0f};     // Negro
    
    private GLU glu;
    private GLUT glut;
    private float aspect;
    
    public Proyecto() {
        this.addGLEventListener(this);
        this.addKeyListener(this);
        this.setFocusable(true);
        this.requestFocusInWindow();
    }
    
    @Override
    public void init(GLAutoDrawable drawable) {
        GL2 gl = drawable.getGL().getGL2();
        
        // Configuración básica
        gl.glClearColor(0.2f, 0.3f, 0.4f, 1.0f);  // Color de fondo azul
        gl.glClearDepth(1.0f);
        gl.glEnable(GL_DEPTH_TEST);
        gl.glDepthFunc(GL_LEQUAL);
        gl.glShadeModel(GL_SMOOTH);
        
        // Habilitar iluminación
        gl.glEnable(GL2.GL_LIGHTING);
        gl.glEnable(GL2.GL_LIGHT0);
        gl.glEnable(GL2.GL_NORMALIZE); 
        
        // Configurar luz
        float light0_position[] = {lightX, lightY, lightZ, 1.0f};
        float light0_diffuse[] = {1.0f, 1.0f, 1.0f, 1.0f};
        float light0_ambient[] = {0.3f, 0.3f, 0.3f, 1.0f};
        
        gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_POSITION, light0_position, 0);
        gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_DIFFUSE, light0_diffuse, 0);
        gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_AMBIENT, light0_ambient, 0);
        
        // Habilitar color material
        gl.glEnable(GL2.GL_COLOR_MATERIAL);
        gl.glColorMaterial(GL2.GL_FRONT_AND_BACK, GL2.GL_AMBIENT_AND_DIFFUSE);
        
        // Intentar cargar textura
        try {
            InputStream stream = getClass().getResourceAsStream("/amongus.jpg");
            if (stream != null) {
                amongUsTexture = TextureIO.newTexture(stream, true, TextureIO.JPG);
                textureLoaded = true;
                System.out.println("Textura cargada exitosamente");
            }
        } catch (Exception e) {
            System.out.println("No se pudo cargar textura: " + e.getMessage());
        }
        
        glu = new GLU();
        glut = new GLUT();
    }
    
    @Override
    public void display(GLAutoDrawable drawable) {
        GL2 gl = drawable.getGL().getGL2();
        
        // Limpiar buffers
        gl.glClear(GL.GL_COLOR_BUFFER_BIT | GL.GL_DEPTH_BUFFER_BIT);
        
        // Configurar proyección
        gl.glMatrixMode(GL_PROJECTION);
        gl.glLoadIdentity();
        glu.gluPerspective(45.0f, aspect, 0.1f, 100.0f);
        
        // Configurar vista (cámara)
        gl.glMatrixMode(GL_MODELVIEW);
        gl.glLoadIdentity();
        glu.gluLookAt(camX, camY, camZ, 
                     amongUsX, amongUsY, amongUsZ, 
                     0.0f, 1.0f, 0.0f);
        
        // Actualizar posición de la luz
        float light0_position[] = {lightX, lightY, lightZ, 1.0f};
        gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_POSITION, light0_position, 0);
        
        // Dibujar la luz
        drawLightSource(gl);
        
        // Actualizar animaciones
        updateAnimations();
        
        // Patitas
        gl.glPushMatrix();
        gl.glTranslatef(amongUsX, amongUsY + bounceOffset, amongUsZ);
        gl.glRotatef(rotationAngle, 0.0f, 1.0f, 0.0f);
        drawAmongUsPatitas(gl);
        gl.glPopMatrix();
        
        // Dibujar piso
        drawFloorVerdePasto(gl);
        
        gl.glFlush();
    }
    
    private void updateAnimations() {
        // Animación de rebote
        bounceOffset += bounceSpeed * bounceDirection;
        if (Math.abs(bounceOffset) > 0.5f) {
            bounceDirection *= -1;
        }
        
        // Rotación continua
        rotationAngle += rotationSpeed;
        if (rotationAngle > 360.0f) {
            rotationAngle -= 360.0f;
        }
    }
    
    private void drawLightSource(GL2 gl) {
        gl.glPushMatrix();
        gl.glTranslatef(lightX, lightY, lightZ);
        
        // Deshabilitar iluminación temporalmente para la esfera de luz
        gl.glDisable(GL2.GL_LIGHTING);
        gl.glColor3f(1.0f, 1.0f, 0.0f);
        glut.glutSolidSphere(0.3f, 10, 10);
        gl.glEnable(GL2.GL_LIGHTING);
        
        gl.glPopMatrix();
    }
    
    private void drawAmongUsPatitas(GL2 gl) {
        // Among Us en forma de cubo/cuadrado CON PATITAS GRANDES
        
        // Cuerpo principal (cubo rojo)
        gl.glPushMatrix();
        gl.glColor3f(0.86f, 0.08f, 0.24f);  // Rojo Among Us
        
        // Material para el cuerpo
        float[] mat_specular = {0.5f, 0.5f, 0.5f, 1.0f};
        float[] mat_shininess = {50.0f};
        
        gl.glMaterialfv(GL2.GL_FRONT, GL2.GL_SPECULAR, mat_specular, 0);
        gl.glMaterialfv(GL2.GL_FRONT, GL2.GL_SHININESS, mat_shininess, 0);
        
        // Cuerpo principal - cubo escalado para forma rectangular
        gl.glScalef(1.0f, 1.5f, 0.8f);  // Más alto que ancho
        glut.glutSolidCube(2.0f);
        gl.glPopMatrix();
        
        // Mochila (cubo pequeño atrás)
        gl.glPushMatrix();
        gl.glTranslatef(0.0f, 0.0f, -1.2f);
        gl.glScalef(0.8f, 0.9f, 0.4f);
        gl.glColor3f(0.7f, 0.1f, 0.2f);  // Rojo oscuro
        glut.glutSolidCube(1.5f);
        gl.glPopMatrix();
        
        // Visor (cara frontal azul)
        gl.glPushMatrix();
        gl.glTranslatef(0.0f, 0.3f, 1.1f);
        gl.glScalef(1.2f, 0.6f, 0.1f);
        gl.glColor3f(0.53f, 0.81f, 0.92f);  // Azul visor
        
        // Material brillante para el visor
        float[] visor_specular = {0.8f, 0.9f, 1.0f, 1.0f};
        float[] visor_shininess = {100.0f};
        
        gl.glMaterialfv(GL2.GL_FRONT, GL2.GL_SPECULAR, visor_specular, 0);
        gl.glMaterialfv(GL2.GL_FRONT, GL2.GL_SHININESS, visor_shininess, 0);
        
        glut.glutSolidCube(1.0f);
        gl.glPopMatrix();
        
        // PATITAS GRANDES - Piernas (parte superior)
        gl.glPushMatrix();
        gl.glColor3f(0.6f, 0.0f, 0.1f);  // Rojo oscuro para patitas
        
        // Patita izquierda (pierna)
        gl.glPushMatrix();
        gl.glTranslatef(-0.6f, -1.2f, 0.0f);
        gl.glScalef(0.6f, 0.5f, 0.6f);
        glut.glutSolidCube(1.0f);
        gl.glPopMatrix();
        
        // Patita derecha (pierna)
        gl.glPushMatrix();
        gl.glTranslatef(0.6f, -1.2f, 0.0f);
        gl.glScalef(0.6f, 0.5f, 0.6f);
        glut.glutSolidCube(1.0f);
        gl.glPopMatrix();
        
        gl.glPopMatrix();
        
        // PIES - Cubitos en la parte inferior de las patas
        gl.glPushMatrix();
        gl.glColor3f(0.5f, 0.0f, 0.08f);  // Rojo aún más oscuro para pies
        
        // Pie izquierdo (cubito en la base de la pata izquierda)
        gl.glPushMatrix();
        gl.glTranslatef(-0.6f, -1.5f, 0.25f);
        gl.glScalef(0.7f, 0.15f, 0.8f);
        glut.glutSolidCube(1.0f);
        gl.glPopMatrix();
        
        // Pie derecho (cubito en la base de la pata derecha)
        gl.glPushMatrix();
        gl.glTranslatef(0.6f, -1.5f, 0.25f);
        gl.glScalef(0.7f, 0.15f, 0.8f);
        glut.glutSolidCube(1.0f);
        gl.glPopMatrix();
        
        gl.glPopMatrix();
    }
    
    private void drawFloorVerdePasto(GL2 gl) {
        gl.glPushMatrix();
        gl.glTranslatef(0.0f, -3.0f, 0.0f);
        
        // Deshabilitar iluminación temporalmente para el piso
        gl.glDisable(GL2.GL_LIGHTING);
        
        // Dibujar piso con color VERDE PASTO (diferentes tonos de verde)
        gl.glBegin(GL2.GL_QUADS);
        for (int x = -20; x < 20; x += 2) {
            for (int z = -20; z < 20; z += 2) {
                // Alternar tonos de verde pasto para efecto natural
                if ((x + z) % 4 == 0) {
                    // Verde pasto claro
                    gl.glColor3f(0.4f, 0.7f, 0.3f);
                } else {
                    // Verde pasto oscuro
                    gl.glColor3f(0.3f, 0.6f, 0.2f);
                }
                
                gl.glVertex3f(x, 0.0f, z);
                gl.glVertex3f(x + 2, 0.0f, z);
                gl.glVertex3f(x + 2, 0.0f, z + 2);
                gl.glVertex3f(x, 0.0f, z + 2);
            }
        }
        gl.glEnd();
        
        gl.glEnable(GL2.GL_LIGHTING);
        gl.glPopMatrix();
    }
    
    @Override
    public void reshape(GLAutoDrawable drawable, int x, int y, int width, int height) {
        GL2 gl = drawable.getGL().getGL2();
        
        if (height == 0) height = 1;
        aspect = (float) width / height;
        
        gl.glViewport(0, 0, width, height);
    }
    
    @Override
    public void dispose(GLAutoDrawable drawable) {
        // Liberar recursos
    }
    
    @Override
    public void keyPressed(KeyEvent e) {
        int keyCode = e.getKeyCode();
        
        // Movimiento del Among Us - SOLO WASD
        switch (keyCode) {
            case KeyEvent.VK_W: // Adelante
                amongUsZ -= moveSpeed;
                break;
            case KeyEvent.VK_S: // Atrás
                amongUsZ += moveSpeed;
                break;
            case KeyEvent.VK_A: // Izquierda
                amongUsX -= moveSpeed;
                break;
            case KeyEvent.VK_D: // Derecha
                amongUsX += moveSpeed;
                break;
            // Q y E ya no hacen nada
                
            // Movimiento de la cámara - SÓLO FLECHAS
            case KeyEvent.VK_UP:
                camY += 0.5f;
                break;
            case KeyEvent.VK_DOWN:
                camY -= 0.5f;
                break;
            case KeyEvent.VK_LEFT:
                camX -= 0.5f;
                break;
            case KeyEvent.VK_RIGHT:
                camX += 0.5f;
                break;
            // PageUp y PageDown ya no hacen nada
                
            // Movimiento de la luz - SOLO IJKL UO
            case KeyEvent.VK_I:
                lightY += lightSpeed;
                break;
            case KeyEvent.VK_K:
                lightY -= lightSpeed;
                break;
            case KeyEvent.VK_J:
                lightX -= lightSpeed;
                break;
            case KeyEvent.VK_L:
                lightX += lightSpeed;
                break;
            case KeyEvent.VK_U:
                lightZ -= lightSpeed;
                break;
            case KeyEvent.VK_O:
                lightZ += lightSpeed;
                break;
        }
        
        // Forzar redibujado
        this.repaint();
    }
    
    @Override
    public void keyReleased(KeyEvent e) {
    }
    
    @Override
    public void keyTyped(KeyEvent e) {
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                // Crear el canvas OpenGL
                Proyecto canvas = new Proyecto();
                canvas.setPreferredSize(new Dimension(CANVAS_WIDTH, CANVAS_HEIGHT));
                
                // Crear animador
                final FPSAnimator animator = new FPSAnimator(canvas, FPS, true);
                
                // Crear ventana
                final JFrame frame = new JFrame();
                frame.setLayout(new FlowLayout());
                frame.getContentPane().add(canvas);
                frame.addKeyListener(canvas);
                
                // Configurar cierre de ventana
                frame.addWindowListener(new WindowAdapter() {
                    @Override
                    public void windowClosing(WindowEvent e) {
                        new Thread() {
                            @Override
                            public void run() {
                                if (animator.isStarted()) {
                                    animator.stop();
                                }
                                System.exit(0);
                            }
                        }.start();
                    }
                });
                
                frame.setTitle(TITLE);
                frame.pack();
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);
                
                // Iniciar animación
                animator.start();
                
                // Enfocar el canvas para que capte las teclas
                canvas.requestFocusInWindow();
            }
        });
    }
}
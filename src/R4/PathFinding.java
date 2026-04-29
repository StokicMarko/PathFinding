package R4;
import java.awt.Canvas;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionAdapter;
import java.awt.image.BufferStrategy;


import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class PathFinding extends Canvas implements Runnable
{
	private static final long serialVersionUID = 6340956893890918916L;

	private static int width  = 800;
	private static int height = 650;

	private final static Color [] COLORI = {Color.GREEN, Color.RED, Color.BLUE};
	private final static float [] PESI_G  = {1f, 0.001f, 100f} ;

	private final static int N_FINDER = 3;

	private static int col = 40;
	private static int rig = 40;

	private static float w = width /col;
	private static float h = height/rig;

	private static Punto inizio;
	private static Punto fine;

	private static Punto[][] punti;
	private static Punto[][][] copie;


	boolean first = true;

	private static JFrame fr;

	public boolean occupato = false;

	private static boolean inizioPressed;
	private static boolean finePressed;


	private static Finder[] finders;
	private static Thread[] ts;

	private static Thread t ;


	public PathFinding() {
		fr.add(this);

		t = new Thread(this);
		this.addMouseMotionListener(new MouseMotionAdapter() {
			@Override
			public void mouseDragged(MouseEvent e) {

				boolean set = false;
				int stato = 4;
				if(SwingUtilities.isLeftMouseButton(e)) {
					set = true;
					stato = 3;
				}
				int dx = (int) (e.getX()/w);
				int dy = (int) (e.getY()/h);
				if(e.getX() >= 0 && e.getX() < col*w && e.getY() >= 0 && e.getY() < rig*h && punti[dx][dy].stato > 2) {
					punti[dx][dy].muro = set;
					punti[dx][dy].stato = stato;
					render();
				}	
			}
		});

		this.addMouseListener(new MouseListener() {

			@Override
			public void mouseReleased(MouseEvent e) {
				// TODO Auto-generated method stub

			}

			@Override
			public void mousePressed(MouseEvent e) {
			}

			@Override
			public void mouseExited(MouseEvent e) {
			}

			@Override
			public void mouseEntered(MouseEvent e) {
				// TODO Auto-generated method stub

			}

			@Override
			public void mouseClicked(MouseEvent e) {
				int dx = (int) (e.getX()/w);
				int dy = (int) (e.getY()/h);
				int stato = 4;
				
				boolean set = false;
				
				
				if(SwingUtilities.isLeftMouseButton(e)) {
					set = true;
					stato = 3;
				}


				if(inizioPressed) {
					punti[dx][dy].inizio = true;
					punti[dx][dy].stato  = 0;
					inizioPressed = false;
					render();
					return;
				}
				if(finePressed) {
					punti[dx][dy].fine = true;
					punti[dx][dy].stato  = 1;
					finePressed = false;
					render();
					return;
				}

				punti[dx][dy].muro = set;
				punti[dx][dy].stato = stato;
				render();
			}
		});
	}

	public static void main(String[] args) {
		fr = new JFrame("PathFinding-Stokic");
		fr.setSize(width+16, height+20);
		fr.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		fr.setVisible(true);


		punti  = new Punto[col][rig];
		copie  = new Punto[N_FINDER][col][rig];

		finders = new Finder[N_FINDER];
		ts      = new Thread[N_FINDER];

		initPunti();
		//		setCapi();	

		Canvas cv = new PathFinding();

		cv.requestFocusInWindow();

		cv.addKeyListener(new KeyListener() {

			@Override
			public void keyTyped(KeyEvent e) {
			}

			@Override
			public void keyReleased(KeyEvent e) {
			}

			@Override
			public void keyPressed(KeyEvent e) {
				if(e.getKeyCode() == KeyEvent.VK_ENTER) {
					//					setCapi();
					creaCopie();	
					t.run();
				} else if(e.getKeyCode() == KeyEvent.VK_I) {
					inizioPressed = true;
				} else if(e.getKeyCode() == KeyEvent.VK_F) {
					finePressed = true;
				}
			}
		});
	}

	private void draw(Graphics g, int n) {
		for(int i = 0; i < col; i ++) {
			for(int j = 0; j < rig; j ++) {
				Punto p = punti[i][j];
				if(finders[n].finish) {
					for(Punto c : finders[n].getPath()) {
						if(c.x == p.x && c.y == p.y) {
							p.finito = true;
							p.coloreFinito = COLORI[n];
						}
					}
				}
				p.draw(g);
			}
		}	
		for(Punto c : finders[n].getPath()) {
			c.setColor(COLORI[n]);
			c.draw(g);
		}
	}

	@Override
	public void run() {
		boolean allFinshed = false;
		while(!allFinshed) {
			allFinshed = true;
			for(int i = 0; i < N_FINDER; i++) {
				ts[i].run();
				render(i);			
				allFinshed = allFinshed && finders[i].finish;
			}
		}
		if(finders[0].getPath().get(0).x == fine.x && finders[0].getPath().get(0).y == fine.y)
			for(int i = 0; i < N_FINDER; i++) {
				System.out.println("Lunghezza percorso n� " + (i+1) + " = "  + finders[i].getPath().size());
			}
		else
			System.out.println("Nessun percorso trovato");
	}


	public void paint(Graphics g) {
		for(int i = 0; i < col; i ++) {
			for(int j = 0; j < rig; j ++) {
				Punto p = punti[i][j];
				p.draw(g);
			}
		}	
	}

	public void render(int i) {
		BufferStrategy bs = this.getBufferStrategy();
		if(bs == null) {
			this.createBufferStrategy(3);
			return;
		}

		Graphics g = bs.getDrawGraphics();

		g.setColor(new Color(0));
		g.fillRect(0, 0, 2000, 2000);

		draw(g, i);

		g.dispose();
		bs.show();
	}

	private void render() {
		BufferStrategy bs = this.getBufferStrategy();
		if(bs == null) {
			this.createBufferStrategy(3);
			return;
		}

		Graphics g = bs.getDrawGraphics();

		g.setColor(new Color(0));
		g.fillRect(0, 0, 2000, 2000);

		for(int i = 0; i < col; i ++) {
			for(int j = 0; j < rig; j ++) {
				Punto p = punti[i][j];
				p.draw(g);
			}
		}	
		g.dispose();
		bs.show();
	}

	private static void creaCopie() {
		for(int c = 0; c < N_FINDER; c ++) {
			for(int i = 0; i < col; i ++) {
				for(int j = 0; j < rig; j ++) {
					copie [c][i][j] =  new Punto(i, j, w, h, punti[i][j].stato);
				}
			}
			finders[c] = new Finder(copie[c], PESI_G[c], COLORI[c]);
			ts     [c] = new Thread(finders[c]);
		}
	}
	private static void initPunti() {
		int stato = 4;
		for(int i = 0; i < col; i ++) {
			for(int j = 0; j < rig; j ++) {
				double rand = Math.random()*1;
				if(rand < 0 && !(i == col && i == rig))
					stato = 3;
				else 
					stato = 4;
				punti[i][j] = new Punto(i, j, w, h, stato);
			}
		}		
	}
}


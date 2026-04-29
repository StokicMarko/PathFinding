package R3;

import java.awt.Canvas;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionAdapter;
import java.awt.image.BufferStrategy;
import java.security.Key;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class PathFinding extends Canvas implements Runnable
{
	/**
	 * 
	 */
	private static final long serialVersionUID = 6340956893890918916L;


	private static int width  = 800;
	private static int height = 650;

	private static int col = 40;
	private static int rig = 40;

	private static float w = width /col;
	private static float h = height/rig;

	private static Punto inizio;
	private static Punto fine;

	private static Punto corrente;

	private static Punto[][] punti;
	private static List<Punto> openP;
	private static List<Punto> closeP;
	private static List<Punto> path;

	boolean first = true;

	protected static boolean inizioPressed;
	protected static boolean finePressed;


	private static boolean running = false;;

	protected static Point origin = new Point();
	protected static Point mousePt = new Point();

	private static Thread t;

	public PathFinding() {
		init();

		corrente = new Punto();		

		t = new Thread(this);

		this.addMouseMotionListener(new MouseMotionAdapter() {
			@Override
			public void mouseDragged(MouseEvent e) {
				int dx = (int) (e.getX()/w);
				int dy = (int) (e.getY()/h);
				boolean set = false;
				int stato = 4;
				if(SwingUtilities.isLeftMouseButton(e)) {
					set = true;
					stato = 3;
				}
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
			}

			@Override
			public void mousePressed(MouseEvent e) {
			}

			@Override
			public void mouseExited(MouseEvent e) {
			}

			@Override
			public void mouseEntered(MouseEvent e) {
			}

			@Override
			public void mouseClicked(MouseEvent e) {

				int dx = (int) (e.getX()/w);
				int dy = (int) (e.getY()/h);
				if(!(e.getX() >= 0 && e.getX() < col*w && e.getY() >= 0 && e.getY() < rig*h && punti[dx][dy].stato > 2))
					return;
				
				boolean set = false;
				int stato = 4;
				if(SwingUtilities.isLeftMouseButton(e)) {
					set = true;
					stato = 3;
				}

				if(inizioPressed) {
					clean();
					inizio.inizio = false;
					inizio.stato = 4;
					inizio = punti[dx][dy];
					
					inizio.inizio = true;
					inizio.stato = 0;
					
					inizio.getE(fine);
					openP = new ArrayList<Punto>();
//					path  = new ArrayList<Punto>();
//					closeP = new ArrayList<Punto>();
					openP.add(inizio);
					render();
					inizioPressed = false;
					return;
				}
				if(finePressed) {
					fine.fine  = false;
					fine.stato = 4;
					punti[dx][dy].fine = true;
					punti[dx][dy].stato  = 1;
					fine = punti[dx][dy];
					render();
					finePressed = false;
					return;
				}

				punti[dx][dy].muro  = set;
				punti[dx][dy].stato = stato;
				render();
			}
		});


	}

	private static void init() {
		punti  = new Punto[col][rig];
		openP  = new ArrayList<Punto>();
		closeP = new ArrayList<Punto>();
		path   = new ArrayList<Punto>();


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

	public static void main(String[] args) {
		JFrame fr = new JFrame("PathFinding-Stokic");
		fr.setSize(width+16, height+20);
		fr.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		fr.setVisible(true);

		Canvas cv = new PathFinding();
		fr.getContentPane().add(cv);
		((PathFinding) cv).render();


		cv.requestFocusInWindow();

		inizio = new Punto(0, 0, w, h, 0);
		fine   = new Punto((col-1), (rig-1), w, h, 1);

		punti[0]	[0] 	= inizio;
		punti[col-1][rig-1] = fine;

		corrente = new Punto();

		inizio.getE(fine);
		openP.add(inizio);	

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
//					clean();
					t.run();
				} else if(e.getKeyCode() == KeyEvent.VK_I) {
					inizioPressed = true;
				} else if(e.getKeyCode() == KeyEvent.VK_F) {
					finePressed = true;
				}
			}
		});
	}

	protected static void clean() {
		closeP = new ArrayList<Punto>();
		path   = new ArrayList<Punto>();

		for(int i = 0; i < col; i ++) {
			for(int j = 0; j < rig; j ++) {
				punti[i][j].precedente = null;;
			}
		}	
		
	}

	private void draw(Graphics g) {
		g.setColor(Color.BLACK);
		g.fillRect(0, 0, width, height);
		for(int i = 0; i < col; i ++) {
			for(int j = 0; j < rig; j ++) {
				Punto p = punti[i][j];

				if(openP.contains(p))	
					p.setColor(Color.GREEN);
				if(closeP.contains(p)) 
					p.setColor(Color.RED);
				p.draw(g);
			}
		}


		if(!path.isEmpty()) {
			for(Punto c : path) {
				c.setColor(Color.BLUE);
				c.draw(g);
			}
		}
	}


	@Override
	public void run() {
		running = true;
		while(!openP.isEmpty() && !corrente.equals(fine) && first) {
			corrente.corr = false;
			corrente.f = Integer.MAX_VALUE;
			for(Punto p : openP)
				if(p.f < corrente.f)
					corrente = p;
			corrente.corr = true;

			openP.remove(corrente);
			closeP.add(corrente);

			for(Punto p : corrente.getVicini(punti)) {
				if(p != null && !closeP.contains(p) && !p.isMuro()) {
					boolean migliore = false;
					float tentativoP = corrente.g + corrente.getDist(p);

					if(!openP.contains(p)) {
						openP.add(p);
						migliore = true;
					} else if (tentativoP < p.g) {
						migliore = true;
					} else {
						migliore = false;
					}

					if(migliore)  {
						p.precedente = corrente;
						p.g = tentativoP;
						p.e = p.getDist(fine);
						p.f = p.g+p.e;
					}
				}

				corrente.corr = false;
				Punto temp = corrente;
				path = new ArrayList<Punto>();
				path.add(temp);
				while(temp.precedente != null) {
					path.add(temp.precedente);
					temp = temp.precedente;
				}
				render();
			}
		}
		render();
	}

	public void paint(Graphics g) {

		draw(g);
	}

	private void render() {
		BufferStrategy bs = this.getBufferStrategy();
		if(bs == null) {
			this.createBufferStrategy(4);
			return;
		}

		Graphics g = bs.getDrawGraphics();


		draw(g);
		g.dispose();
		bs.show();
	}

}


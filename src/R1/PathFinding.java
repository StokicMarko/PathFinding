package R1;

import java.awt.Canvas;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferStrategy;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JFrame;

public class PathFinding extends Canvas implements Runnable
{
	/**
	 * 
	 */
	private static final long serialVersionUID = 6340956893890918916L;

	private static int width  = 800;
	private static int height = 650;

	private int col = 120;
	private int rig = 120;

	private float w = width /col;
	private float h = height/rig;

	private Punto inizio;
	private Punto fine;

	private Punto corrente;


	private Punto[][] punti;
	private List<Punto> openP;
	private List<Punto> closeP;
	private List<Punto> path;

	boolean first = true;

	private static Thread t;

	public PathFinding() {
		punti = new Punto[col][rig];
		openP  = new ArrayList<Punto>();
		closeP = new ArrayList<Punto>();


		int stato = 4;
		for(int i = 0; i < col; i ++) {
			for(int j = 0; j < rig; j ++) {
				double rand = Math.random()*1;
				if(rand < 0.15 && !(i == col && i == rig))
					stato = 3;
				else 
					stato = 4;
				punti[i][j] = new Punto(i, j, w, h, stato);
			}
		}

		inizio = new Punto(0, 0, w, h, 0);
		fine   = new Punto((col-1), (rig-1), w, h, 1);

		punti[0]	[0] 	= inizio;
		punti[col-1][rig-1] = fine;

		corrente = new Punto();

		inizio.getE(fine);
		openP.add(inizio);		
		

		t = new Thread(this);
	}

	public static void main(String[] args) {
		JFrame fr = new JFrame("PathFinding-Stokic");
		fr.setSize(width+16, height+20);
		fr.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		fr.setVisible(true);

		Canvas cv = new PathFinding();
		fr.getContentPane().add(cv);

		t.run();
	}

	private void draw(Graphics g) {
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
		first = true;


		render();
	}
	
	public void paint(Graphics g) {
		draw(g);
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
		draw(g);
		g.dispose();
		bs.show();
	}

}


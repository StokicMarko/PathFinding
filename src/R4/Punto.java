package R4;
import java.awt.Color;
import java.awt.Graphics;
import java.util.ArrayList;
import java.util.List;

public class Punto {
	public int x;
	public int y;
	public float w;
	public float h;

	public float g = 0;
	public float e;
	public float f;

	public boolean inizio = false;
	public boolean fine   = false;
	public boolean muro   = false;
	public boolean corr   = false;
	public int stato;
	
	public Punto precedente;
	
	public Color color;
	public boolean finito = false;
	public Color coloreFinito;

	public Punto(int x, int y, float w, float h) {
		this();
		this.x = x;
		this.y = y;
		this.w = w;
		this.h = h;
	}

	public Punto(int x, int y, float w, float h, int stato) {
		this(x, y, w, h);
		
		this.stato = stato;

		switch(stato) {
		case 0: 
			inizio = true;
			break;
		case 1: 
			fine = true;
			break;
		case 3:
			muro = true;
			break;
		}
	}

	public Punto() {
		this.color = Color.WHITE;
	}

	public List<Punto> getVicini(Punto[][] punti) {
		List<Punto> vicini = new ArrayList<Punto>();
		for(int i = -1; i < 2; i++) {
			for(int j = -1; j < 2; j++) {
				if(x+i >= 0 && x+i < punti.length
					&& y+j >= 0 && y+j < punti.length
					&& !punti[x+i][y+j].equals(this)) {
					if(!punti[x+i][y+j].isMuro() && (!punti[x][y+j].isMuro() && !punti[x+i][y].isMuro()))
						vicini.add(punti[x+i][y+j]);
				}
			}
		}
		return vicini;
	}

	public float getE(Punto t) {
		e = (int) Math.sqrt(Math.pow(Math.abs((t.x-x)), 2) + Math.pow(Math.abs((t.y-y)), 2));
		return e;
	}

	public void setColor() {
		if(inizio)
			this.color = Color.ORANGE;
		if(fine)
			this.color = Color.MAGENTA;
		if(muro)
			this.color = Color.BLACK;
		if(corr)
			this.color = Color.ORANGE;
		if(finito)
			this.color = coloreFinito;
	}

	public int getDist(Punto p) {
		return (int) Math.sqrt(Math.pow(Math.abs((p.x*w-x*w)), 2) + Math.pow(Math.abs((p.y*h-y*h)), 2));
	}

	public boolean isMuro() {
		return muro;
	}

	public void draw(Graphics g) {
		setColor();
		g.setColor(color);
		g.fillRect((int)(x*(w)), (int)(y*(h)), (int) w, (int)h);
		g.setColor(Color.BLACK);
		g.drawRect((int)(x*(w)), (int)(y*(h)), (int) w, (int)h);
		color = Color.WHITE;
//		g.drawString(" " + this.g, x*w, y*h+20);
//		g.drawString(" " + e, x*w + 20, y*h+20);
		
	}

	public void setColor(Color color) {
		this.color = color;
		
	}
}

package R4;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Finder implements Runnable 
{
	private Punto corrente;

	private Punto[][] punti;

	private List<Punto> openP;
	private List<Punto> closeP;
	private List<Punto> path;

	private Punto fine;
	private Punto inizio;

	boolean finish = false;

	public boolean running = false;

	private Float pesoG;
	
	public Color color;


	public Finder(Punto[][] punti, Float pesoG, Color color) {
		this.punti 	= punti;
		this.pesoG  = pesoG;
		this.color  = color;

		openP  = Collections.synchronizedList(new ArrayList<Punto>());
		closeP = Collections.synchronizedList(new ArrayList<Punto>());


		setCapi();
		corrente = inizio;
		openP.add(inizio);	

		path = new ArrayList<Punto>();
	}

	private void setCapi() {
		for(int i = 0; i < punti.length; i ++) {
			for(int j = 0; j < punti[i].length; j ++) {
				Punto p = punti[i][j];

				if(p.fine)
					fine = p;
				if(p.inizio)
					inizio = p;
			}	
		}
	}

	@Override
	public void run() {
		running = true;
		if(!openP.isEmpty() && !corrente.equals(fine) && !finish) {
			corrente.corr = false;
			corrente.f = Integer.MAX_VALUE;
			for(Punto p : openP)
				if(p.f < corrente.f)
					corrente = p;
			corrente.corr = true;

			openP.remove(corrente);
			closeP.add(corrente);

			for(Punto p : corrente.getVicini(punti)) {
				if(p != null && !closeP.contains(p)) {
					boolean migliore = false;
					float tentativoP = corrente.g + corrente.getDist(p);

					if(!openP.contains(p)) {
						try {
							openP.add(p);
						} catch (Exception e) {
							System.out.println(p.x + "  " + p.y);
						}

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
						p.f = p.g*pesoG+p.e;
					}
				}

				corrente.corr = false;
				Punto temp = corrente;
				path = Collections.synchronizedList(new ArrayList<Punto>());
				path.add(temp);
				while(temp.precedente != null) {
					path.add(temp.precedente);
					temp = temp.precedente;
				}	
			}
		}
		else{
			finish = true;
		}
		running = false;
		
	}

	public List<Punto> getPath() {
		return path;
	}

	public boolean isRunning() {
		return running ;
	}

	public void running() {
		running = true;

	}
	public float getPesoG() {
		return pesoG;
	}

	public boolean isFinished() {
		return finish;
	}
}



package io.github.andrearadivo.gymtracker.model;

public class EsercizioCardio extends Esercizio{

	private int minuti;
	private int zonaCardio;

	public EsercizioCardio(String nome, int minuti, int zonaCardio){

		super(nome, "Cardio");
		this.minuti = minuti;
		this.zonaCardio = zonaCardio;

	}
	public void setZonaCardio(int zonaCardio){
		if(zonaCardio>0 && zonaCardio<6){
			this.zonaCardio = zonaCardio;
		}
	}

	public void setMinuti(int minuti){
		if(minuti>0){
			this.minuti = minuti;
		}
	}

	public int getZonaCardio(){
		return zonaCardio;
	}

	public int getMinuti(){
		return minuti;
	}

	@Override
	public double calcolaVolume(){
		double moltiplicatore;
		switch(zonaCardio){
		case 1:
			moltiplicatore = 0.8;
			break;
		case 2:
			moltiplicatore = 1.0;
			break;
		case 3:
			moltiplicatore = 1.2;
			break;
		case 4:
			moltiplicatore = 1.5;
			break;
		case 5:
			moltiplicatore = 2.0;
			break;
		default:
			moltiplicatore = 1.0;
		}


		return minuti*moltiplicatore;
	}

	@Override
	public String toString(){
		return super.toString() + "->" + minuti + "min in Zona " +zonaCardio; 
	}

}
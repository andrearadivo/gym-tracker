package io.github.andrearadivo.gymtracker.model;

public class EsercizioPesi extends Esercizio{
	private int serie;
	private int ripetizioni;
	private double carico;

	public EsercizioPesi(String nome, String gruppoMuscolare, int serie, int ripetizioni, double carico){
		super(nome, gruppoMuscolare);
		this.serie = serie;
		this.ripetizioni = ripetizioni;
		this.carico = carico;
	}

	public void aggiungiCarico(){
		carico = carico + 2.5;
	}

	public void aggiungiCarico(double kgExtra){
			carico = carico + kgExtra;
	}

	public void setSerie(int serie){
		this.serie = serie;
	}

	public void setRipetizioni(int ripetizioni){
		this.ripetizioni = ripetizioni;
	}

	public void setCarico(double carico){
		this.carico = carico;
	}

	public int getSerie(){
		return serie;
	}

	public int getRipetizioni(){
		return ripetizioni;
	}

	public double getCarico(){
		return carico;
	}	

	@Override
	public double calcolaVolume(){
		return serie * ripetizioni;
	} 

	public double calcolaTonnellaggio(){
		return serie*ripetizioni*carico;
	}

	@Override
	public String toString(){
		return super.toString() + "->" + serie + 'x' + ripetizioni + " @ " + carico +"kg";
	}
}
package io.github.andrearadivo.gymtracker.model;

public abstract class Esercizio{

	private String nome;
	private String gruppoMuscolare;

	public Esercizio(String nome, String gruppoMuscolare){

		this.nome = nome;
		this.gruppoMuscolare = gruppoMuscolare;

	}


	public String getNome(){

		return nome;

	}

	public String getGruppoMuscolare(){

		return gruppoMuscolare;

	}

	public void setNome(String nome){

		this.nome = nome;

	}

	public void setGruppoMuscolare(String gruppoMuscolare){

		this.gruppoMuscolare = gruppoMuscolare;

	}

	public abstract double calcolaVolume();

	@Override
	public String toString(){

		return nome + '[' + gruppoMuscolare +']';

	}


}
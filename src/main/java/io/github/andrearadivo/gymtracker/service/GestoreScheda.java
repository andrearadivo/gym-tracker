package io.github.andrearadivo.gymtracker.service;

import io.github.andrearadivo.gymtracker.model.Esercizio;

public class GestoreScheda{

	private Esercizio[] scheda = new Esercizio[100];
	private int contatore = 0;

	public int getContatore(){
		return contatore;
	}

	public void aggiungiEsercizio(Esercizio es){

		if(contatore<scheda.length){
			scheda[contatore] = es;
			contatore++;
			System.out.println("Esercizio aggiunto correttamente!");
		}else{
			System.err.println("Errore: la scheda è al completo!");
		}

	}

	public void mostraScheda(){

		for (int i = 0; i<contatore; i++){
			System.out.println("-"+scheda[i].toString());
		}

	}

	public void eliminaEsercizio(String esDaEliminare){

		for(int i = 0; i<contatore; i++){
			if(scheda[i].getNome().equalsIgnoreCase(esDaEliminare)){
				for(int j = i; j<contatore-1; j++){
					scheda[j] = scheda[j+1];

				}
				scheda[contatore-1] = null;
				contatore--;
				System.out.println("Esercizio eliminato con successo!");
				return;
			}
		}
		System.out.println("ERRORE: esercizio non trovato!");
	}

	public double calcolaVolumeTotale(){
		double volumeTotale = 0;
		for(int i = 0; i<contatore; i++){
			volumeTotale += scheda[i].calcolaVolume();
		}
		return volumeTotale;
	}

	public Esercizio getEsercizio(int indice){
		return scheda[indice];
	}


}
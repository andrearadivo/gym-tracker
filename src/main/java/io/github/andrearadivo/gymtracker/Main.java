package io.github.andrearadivo.gymtracker;

import io.github.andrearadivo.gymtracker.model.Esercizio;
import io.github.andrearadivo.gymtracker.model.EsercizioCardio;
import io.github.andrearadivo.gymtracker.model.EsercizioPesi;
import io.github.andrearadivo.gymtracker.persistence.GestoreFile;
import io.github.andrearadivo.gymtracker.service.GestoreScheda;

import java.util.Scanner;
public class Main{
	public static void main(String[] args){
		GestoreScheda mioGestore = new GestoreScheda();
		Scanner sc = new Scanner(System.in);
		int scelta;

		do{
			System.out.println("\n--- GYM TRACKER ---");
			System.out.println("1) Aggiungi Esercizio Pesi.");
			System.out.println("2) Aggiungi Esercizio Cardio.");
			System.out.println("3) Mostra Scheda Attuale.");
			System.out.println("4) Elimina Esercizio per Nome");
    		System.out.println("5) Calcola Volume Totale della Sessione.");
    		System.out.println("6) Salva Scheda su File.");
    		System.out.println("7) Carica Scheda da File.");
    		System.out.println("8) Modifica il Carico di un Esercizio.");
    		System.out.println("0) Esci dal Programma.");
    		System.out.print("Scegli un'opzione: ");


			try {
			    scelta = Integer.parseInt(sc.nextLine());
			} 
			catch (Exception e) {
			    scelta = -1; 
			}
    		int continuare;
    		String nomeFile;

    		switch(scelta){
    		case 1: 
    			System.out.print("Inserire il nome dell'esercizio: ");
    			String nomeEs = sc.nextLine();
    			System.out.print("Inserire il gruppo muscolare coinvolto principalmente: ");
    			String gruppoEs = sc.nextLine();
    			int serieEs = 0;
    			int repsEs = 0;
    			double kgEs = 0.0;

    			do{
    				System.out.print("Inserire il numero di serie eseguite: ");
    				try{
    					serieEs = Integer.parseInt(sc.nextLine());
    					if(serieEs <= 0){
    						System.out.println("ERRORE: Il numero di serie non è valido!");
    			    	}
    			    }
    			    catch(Exception e){
    					System.out.println("ERRORE: Inserire un numero valido!");
    					serieEs = 0;
    			    }	
    			}
    			while(serieEs <= 0);
    			do{
    				System.out.print("Inserire il numero di ripetizioni eseguite: ");
    				try{
    					repsEs = Integer.parseInt(sc.nextLine());
	    				if(repsEs <= 0){
	    					System.out.println("ERRORE: Il numero di ripetizioni non è valido!");
	    				}
    				}
    				catch(Exception e){
    					System.out.println("ERRORE: Inserire un numero valido!");
    					repsEs = 0;
    				}
    			}
    			while(repsEs <= 0);
    			do{
    				System.out.print("Inserire il carico utilizzato per le serie (kg): ");
    				try{
    					kgEs = Double.parseDouble(sc.nextLine());
	    				if(kgEs < 0){
	    					System.out.println("ERRORE: Il carico non è valido!");
	    				}
    				}
    				catch(Exception e){
    					System.out.println("ERRORE: Inserire un numero valido!");
    					kgEs = -1.0;
    				}
    			}
    			while(kgEs < 0);

    			EsercizioPesi nuovoEsercizio = new EsercizioPesi(nomeEs, gruppoEs, serieEs, repsEs, kgEs);
    			mioGestore.aggiungiEsercizio(nuovoEsercizio);
    			System.out.println("--------------------------");
    			break;

    		case 2:
    			System.out.print("Inserire il nome dell'esercizio: ");
    			String nomeCardio = sc.nextLine();
    			int minutiCardio = 0;
    			int zCardio = 0;
    			do{
    				System.out.print("Inserire la durata dell'esercizio in minuti: ");
    				try{
    					minutiCardio = Integer.parseInt(sc.nextLine());
	    				if(minutiCardio <= 0){
	    					System.out.println("ERRORE: Il minutaggio non è valido!");
	    				}
    				}
    				catch(Exception e){
    					System.out.println("ERRORE: Inserire un numero valido!");
    					minutiCardio = 0;
    				}
    			}
    			while(minutiCardio <= 0);
    			do{
    				System.out.print("Inserire la zona cardio in cui si è svolta la maggior parte dell'esercizio: ");
    				try{
	    				zCardio = Integer.parseInt(sc.nextLine());
	    				if(zCardio <= 0 || zCardio > 5){
	    					System.out.println("ERRORE: La zona cardio non è valida!");
	    				}
    				}
    				catch(Exception e){
    					System.out.println("ERRORE: Inserire un numero valido!");
    					zCardio = 0;
    				}
    			}
    			while(zCardio <= 0 || zCardio > 5);

    			EsercizioCardio nuovoCardio = new EsercizioCardio(nomeCardio, minutiCardio, zCardio);
    			mioGestore.aggiungiEsercizio(nuovoCardio);
    			System.out.println("--------------------------");
    			break;

    		case 3:
    			System.out.println("\n--------------------------");
    			mioGestore.mostraScheda();
    			System.out.println("--------------------------");
    			break;
    			
    		case 4:
    			String nomeEliminare;
    			do{
	    			System.out.print("Inserire il nome dell'esercizio da eliminare: ");
	    			nomeEliminare = sc.nextLine();
	    			System.out.println("Il nome dell'esercizio da eliminare è: "+ nomeEliminare + " corretto?");
	    			do{
		    			System.out.print("Digitare 1 per confermare o 2 per digitare il nome nuovamente: ");
		    			try{
		    				continuare = Integer.parseInt(sc.nextLine());
		    				if(continuare != 1 && continuare != 2){
		    					System.out.println("ERRORE: La scelta non è valida!");
		    				}
	    				}
	    				catch(Exception e){
	    					System.out.println("ERRORE: Il carattere inserito è errato!");
	    					continuare = 0;
	    				}
    				}while(continuare != 1 && continuare != 2);
    			}
    			while(continuare != 1);

    			mioGestore.eliminaEsercizio(nomeEliminare);
    			System.out.println("--------------------------");
    			break;

    		case 5:
    			System.out.println("Il volume della sessione corrente vale: " + mioGestore.calcolaVolumeTotale() + ".");
    			System.out.println("--------------------------");
    			break;
    		case 6:
       			System.out.println("Salvataggio della sessione in corso...");
    			do{
    				System.out.print("Inserire il nome del file in cui si vuole salvare la sessione(Senza estensione!): ");
    				nomeFile = sc.nextLine();
    				System.out.println("Il nome del file da salvare è: "+ nomeFile + " corretto?");
    				do{
	    				System.out.print("Digitare 1 per confermare o 2 per digitare il nome nuovamente: ");
	    				try{
	    					continuare = Integer.parseInt(sc.nextLine());
	    					if(continuare != 1 && continuare != 2){
		    					System.out.println("ERRORE: La scelta non è valida!");
		    				}
	    				}
	    				catch(Exception e){
	    					System.out.println("ERRORE: Il carattere inserito è errato!");
	    					continuare = 0;
	    				}
    				}
    				while(continuare != 1 && continuare != 2);
    			}	    			
    			while(continuare != 1);
    			GestoreFile.salvaSuFile(nomeFile+".txt", mioGestore);
    			System.out.println("--------------------------");
    			break;

    		case 7:

    			do{
    				System.out.print("Inserire il nome del file di cui si vuole apire la sessione(senza estensione!): ");
    				nomeFile = sc.nextLine();
    				System.out.println("Il nome del file da aprire è: "+ nomeFile + " corretto?");
    				do{
	    				System.out.print("Digitare 1 per confermare o 2 per digitare il nome nuovamente: ");
	    				try{
	    					continuare = Integer.parseInt(sc.nextLine());
	    					if(continuare != 1 && continuare != 2){
		    					System.out.println("ERRORE: La scelta non è valida!");
	    					}
	    				
	    				}
	    				catch(Exception e){
	    					System.out.println("ERRORE: Il carattere inserito è errato!");
	    					continuare = 0;	
	    				}
	    			}
	    			while(continuare != 1 && continuare != 2);
    			}
    			while(continuare != 1);
    			GestoreFile.caricaDaFile(nomeFile+".txt", mioGestore);
    			System.out.println("--------------------------");
    			break;

    		case 8:
    			String nomeCambioKg;
    			boolean trovato = false;
    			do{
    				System.out.print("Inserire il nome dell'esercizio a cui cambiare il carico: ");
    				nomeCambioKg = sc.nextLine();
    				System.out.println("Il nome dell'esercizio è: "+ nomeCambioKg + " corretto?");
    				do{
	    				System.out.print("Digitare 1 per confermare o 2 per digitare il nome nuovamente: ");
	    				try{
		    				continuare = Integer.parseInt(sc.nextLine());
		    				if(continuare != 1 && continuare != 2){
		    					System.out.println("ERRORE: Inserire un numero valido!");
		    				}
	    				}
	    				catch(Exception e){
	  		    			System.out.println("ERRORE: Inserire un numero valido!");
	  		    			continuare = 0;
	    				}
	    			}
	    			while(continuare != 1 && continuare != 2);

    			}
    			while(continuare != 1);

    			for(int i = 0; i<mioGestore.getContatore(); i++){
    				Esercizio es = mioGestore.getEsercizio(i);
    				if(es.getNome().equalsIgnoreCase(nomeCambioKg)){
    					trovato = true;

    					if(es instanceof EsercizioPesi){
    						EsercizioPesi ep = (EsercizioPesi) es;
    						int sceltaCarico = 0;
    						do{
	    						System.out.println("Carico attuale: " + ep.getCarico() + " kg");
	                			System.out.println("1) Aggiungi micro-carico standard (+2.5 kg)");
	                			System.out.println("2) Aggiungi/sottrai carico");
	                			System.out.print("Scelta: ");
	                			try{
	                				sceltaCarico = Integer.parseInt(sc.nextLine());
	                				if(sceltaCarico != 1 && sceltaCarico != 2){
	                					System.out.println("ERRORE: La scelta non è valida!");
	                				}
	               	 			}

	               	 			catch(Exception e){
	               	 				System.out.println("ERRORE: Il numero inserito non è valido!");
	               	 				sceltaCarico = 0;
	               	 			}
	               	 		}
               	 			while(sceltaCarico != 1 && sceltaCarico != 2);

               	 			if (sceltaCarico == 1) {
                    			ep.aggiungiCarico(); 
                    			System.out.println("Aggiunti 2.5 kg! Nuovo carico: " + ep.getCarico() + " kg.");
                			}			
                		 	else if (sceltaCarico == 2) {
                    			System.out.print("Quanti kg vuoi variare? (Usa il segno meno '-' per sottrarre carico):");

                    			try{
	                    			double variazioneKg = Double.parseDouble(sc.nextLine());
									if (ep.getCarico() + variazioneKg < 0) {
									    System.err.println("ERRORE: La sottrazione porterebbe il carico sotto zero!");
									} 
									else{
									    ep.aggiungiCarico(variazioneKg);
									    System.out.println("Aggiornamento completato. Nuovo carico: " + ep.getCarico() + " kg.");
									}
								}
								catch(Exception e){
									System.out.println("ERRORE: Inserire un numero valido!");
								}
    						}
    						else{
    							System.out.println("ERRORE: Scelta non valida.");
    						}
    					}
    					else{
    						System.err.println("ERRORE: L'esercizio selezionato è di tipo Cardio, non ha un carico in kg!");
    					}
    					break;
    				}
    			}
    			if (!trovato) {
        			System.out.println("Nessun esercizio trovato con questo nome nella scheda corrente.");
    			}
    
    			System.out.println("--------------------------");
    			break;

    		case 0:
    			System.out.println("Chiusura GYM TRACKER.");
    			System.out.println("Programma chiuso con successo!");
    			break;

    		default: 
    			System.err.println("ERRORE: Il numero inserito è errato!");
    			System.out.println("--------------------------");
    		}
		}
		while(scelta != 0);
		sc.close();
	}
}
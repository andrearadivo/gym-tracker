package io.github.andrearadivo.gymtracker.persistence;

import io.github.andrearadivo.gymtracker.model.Esercizio;
import io.github.andrearadivo.gymtracker.model.EsercizioCardio;
import io.github.andrearadivo.gymtracker.model.EsercizioPesi;
import io.github.andrearadivo.gymtracker.service.GestoreScheda;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.FileReader;
import java.io.BufferedReader;
import java.io.IOException;
public class GestoreFile{
	
	public static void salvaSuFile(String nomeFile, GestoreScheda gestore){
		try{
			FileWriter fw = new FileWriter(nomeFile);
			PrintWriter writer = new PrintWriter(fw);
			for(int i = 0; i < gestore.getContatore(); i++){
				Esercizio es = gestore.getEsercizio(i);
				if(es instanceof EsercizioPesi){
					EsercizioPesi ep = (EsercizioPesi) es; // Downcasting
					writer.println("PESI;" + ep.getNome() + ";" + ep.getGruppoMuscolare() +";"+ ep.getSerie() + ";" + ep.getRipetizioni() + ";" + ep.getCarico()+ ";"  );
				}
				else if(es instanceof EsercizioCardio){
				EsercizioCardio ec = (EsercizioCardio) es;
				writer.println("CARDIO;" + ec.getNome() + ";" +  ec.getMinuti() + ";" + ec.getZonaCardio() + ";" );
				}
			}
			writer.close();
			System.out.println("Salvataggio effettuato con successo!");
		}
		catch(IOException e){
			System.err.println("ERRORE: Impossibile salvare sul file, errore: "+ e.getMessage());
		}
		

	}
	public static void caricaDaFile(String nomeFile, GestoreScheda gestore){
		try{
			FileReader fr = new FileReader(nomeFile);
			BufferedReader lettore = new BufferedReader(fr);
			String riga;
			while((riga = lettore.readLine())!= null){
				try{
					String[] parti = riga.split(";");

					if(gestore.getContatore() >= 100){
		                System.err.println("ATTENZIONE: Raggiunto il limite massimo di 100 esercizi. " + 
		                	               "I restanti esercizi nel file non verranno caricati.");
		                break;
	            	}

					if(parti[0].equals("PESI")){
						String nomePesi = parti[1];
						String gruppoPesi = parti[2];
						int seriePesi = Integer.parseInt(parti[3]);
						int repsPesi = Integer.parseInt(parti[4]);
						double caricoPesi = Double.parseDouble(parti[5]);

						EsercizioPesi nuovoPesi = new EsercizioPesi(nomePesi, gruppoPesi, seriePesi, repsPesi, caricoPesi);
						gestore.aggiungiEsercizio(nuovoPesi);

					}
					else if(parti[0].equals("CARDIO")){
						String nomeCardio = parti[1];
						int minutiCardio = Integer.parseInt(parti[2]);
						int zonaCardio = Integer.parseInt(parti[3]);

						EsercizioCardio nuovoCardio = new EsercizioCardio(nomeCardio, minutiCardio, zonaCardio);
						gestore.aggiungiEsercizio(nuovoCardio);

					}
			}
			catch(Exception e){
				System.err.println("ATTENZIONE: Trovata una riga corrotta nel file. L'esercizio è stato saltato.");
			}
		}
		lettore.close();
		}
		catch(IOException e){
			System.err.println("ERRORE: Impossibile leggere il file, errore: " +e.getMessage());
        }
	}
}
package ai;
//imports
import npc.*;
import player.*;
import event.*;
import room.*;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class Killer {
	//Member variables
	private NPC identity;
	private PartySchedule partySchedule;
	private Event previousEvent;
	private Room previousRoom;
	private boolean comped;
	private Random rand;
	private List<String> deathText;
	private String previousDeath;
	
	//Constructor
	public Killer(NPC id, PartySchedule schedule)
	{
		identity = id;
		comped = false;
		rand = new Random();
		previousEvent = PartySchedule.dinner;
		previousRoom = PartySchedule.diningHall;
		partySchedule = schedule;
		deathText = new ArrayList<String>();
		initDeathText();
	}
	
	public NPC getID()
	{
		return identity;
	}
	
	
	//Function to read death descriptions from a text file
	private void initDeathText()
	{
		previousDeath = "Killed by assassins";
		
		//Read from file to get all the text
		File namesFile = new File("CausesOfDeath.txt");
		try(Scanner scanner = new Scanner(namesFile))
		{
			while(scanner.hasNextLine())
			{
				deathText.add(scanner.nextLine());
			}
		} catch (FileNotFoundException error)
		{
			System.out.println("Error: NPCNames.txt file not found");
			error.printStackTrace();
			return;
		}
		
	}
	
	
	//This killer function updates local values when a new kill takes place and also stores if Rule 4 was required
	private void updateValues(Event e, boolean comp)
	{
		previousEvent = e;
		previousDeath = deathText.get(rand.nextInt(0,deathText.size()));
		if(comp)
		{
			previousRoom = partySchedule.getBiggestRoom(e);
		}
		else
		{
			previousRoom = PartySchedule.allEvents.get(e).get(identity);
		}
		comped = comp;

		//System.out.println(getDeathReport());
	}
	
	
	
	//This killer function is for AI Rule 1: only kill targets in a room with other people
	private List<Event> getSharedRooms(NPC id)
	{
		List<Event> temp = new ArrayList<>();
		for(Event e : partySchedule.eventSequence)
		{
			if(!partySchedule.isAloneNPC(id, e) || (e == PartySchedule.prep))
			{
				temp.add(e);
			}
		}
		return temp;
	}
	
	//This killer function gets a list of all Events the killer doesn't have a matching room for
	private List<Event> getSoloRooms(NPC id)
	{
		List<Event> temp = new ArrayList<>();
		for(Event e : partySchedule.eventSequence)
		{
			if(partySchedule.isAloneNPC(id, e) && (e != PartySchedule.prep))
			{
				temp.add(e);
			}
		}
		
		return temp;
	}
	
	
	//function gets the room the player was killed in
	public void getNewKill()
	{

		//Check Rule 1 first: see if there are any matching rooms
		List<Event> matchingEvents = new ArrayList<>();
		List<Event> soloEvents = new ArrayList<>();
		matchingEvents = getSharedRooms(identity);
		
		//Check Rule 4 next to see if we need to use the solo events and move positions
		//Checks if there's the bare minimum shared rooms
		if(matchingEvents.size() <= 3 && previousEvent != null)
		{
			//By checking if dinner was the location of the previous kill, this tells us if compromises need to be made this cycle
			if(previousEvent == PartySchedule.dinner)
			{
				//Check if Rule 4 is needed to keep Rule 3 true
				soloEvents = getSoloRooms(identity);
				soloEvents.remove(previousEvent);
				//Checks if there's a room to shift to
				if(soloEvents.size() > 0)
				{
					//Rule 4 is active and the next kill will break cover
					Event tresspass = soloEvents.get(0);
					
					//For each solo event, randomly decides on one event to tresspass and kill
					for(Event e : soloEvents)
					{
						if(rand.nextInt(0,soloEvents.size()) == 0)
						{
							tresspass = e;
							break;
						}
					}
					
					//Send the new event when the killer strikes
					updateValues(tresspass, true);
					return;
					
				}
				//If there's no room to trespass to, Rule 5 activates and compromises Rule 2
				else
				{
					//Send the new event when the killer strikes
					updateValues(PartySchedule.welcome,false);
					return;
				}
			}
			//If dinner wasn't the last kill return the classic dinner murder
			else
			{
				//Send the new event when the killer strikes
				updateValues(PartySchedule.dinner,false);
				return;
			}
		}
		
		//If first party is minimal, return dinner to maintain Rules 1,2,&3
		else if(matchingEvents.size() <= 3)
		{
			//Send the new event when the killer strikes
			updateValues(PartySchedule.dinner,false);
			return;
		}
		
		//If rule 4 is not needed, remove all the events that would compromise Rule 2 and Rule 3, and get a random event to kill the player
		else
		{
			//Removing prep and welcome satisfies Rule 2
			matchingEvents.remove(PartySchedule.prep);
			matchingEvents.remove(PartySchedule.welcome);
			//Removing previous Event satisfies Rule 3
			matchingEvents.remove(previousEvent);
			
			//Rule 1 is satisfied through using matchingEvents list
			//Get the index of the event killer will strike
			int temp = rand.nextInt(0,matchingEvents.size());
			
			//Send the new event when the killer strikes
			updateValues(matchingEvents.get(temp), false);
			return;
		}
		
		//This should never be called
		//System.out.println("ERROR: OUT OF CONDITIONS BUG");
		//return;
	}
	
	
	
	
	
	
	
	//function to return text of death
	public String getDeathReport()
	{
		String temp = "This is the first time you died!  Your servants didn't get to put together a death report!";
		if(previousEvent != null)
		{
			
			temp = "Cause of death: " + previousDeath + '\n' + "Time of death: " + previousEvent.name() + " event." + '\n' + "Location of death: " + previousRoom.name() + ".  ";
			if(comped)
			{
				temp += "There seemed to be more people around than expected... maybe the killer got desparate.";
			}
		}
		
		return(temp);
	}
}

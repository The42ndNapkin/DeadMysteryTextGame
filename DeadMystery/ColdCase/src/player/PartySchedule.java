package player;
//Imports
import npc.*;
import room.*;
import event.*;
import ai.*;

import java.util.List;
import java.util.Random;
import java.util.ArrayList;
import java.util.HashMap;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;


public class PartySchedule {
	
///////////////////All static stuff first//////////////////////////////////////////////
	
//-------------Init all rooms as static variables---------------------------------------------
	public static Ballroom ballroom = new Ballroom();
	public static DiningHall diningHall = new DiningHall();
	public static EntryHall entryHall = new EntryHall();
	public static Kitchen kitchen = new Kitchen();
	public static Lounge lounge = new Lounge();
	public static NotHere notHere = new NotHere();
	public static ServantQuarters servantQuarters = new ServantQuarters();
	public static Theater theater = new Theater();
//-----------Init all static npc type references----------------------------------------
	public static ActorNPC actor = new ActorNPC();
	public static CookNPC cook = new CookNPC();
	public static GuardNPC guard = new GuardNPC();
	public static GuestNPC guest = new GuestNPC();
	public static MusicianNPC musician = new MusicianNPC();
	public static WaiterNPC waiter = new WaiterNPC();
//----------Init all static event type references------------------------------------------
	public static Concert concert = new Concert();
	public static Dinner dinner = new Dinner();
	public static DramaPlay drama = new DramaPlay();
	public static FormalDance dance = new FormalDance();
	public static FreeTime freeTime = new FreeTime();
	public static Preparation prep = new Preparation();
	public static WelcomeCeremony welcome = new WelcomeCeremony();
	
	//Static hashmap initialization links all NPCs to their rooms for each individual event
	public static HashMap<Event, HashMap<NPC,Room>> allEvents;
	public static HashMap<NPC,Room> concertMap, dinnerMap, dramaMap, danceMap, freeTimeMap, prepMap, welcomeMap;
	
	static {
		allEvents = new HashMap<Event, HashMap<NPC,Room>>();
		concertMap = new HashMap<NPC, Room>();
		dinnerMap = new HashMap<NPC, Room>();
		dramaMap = new HashMap<NPC,Room>();
		danceMap = new HashMap<NPC,Room>();
		freeTimeMap = new HashMap<NPC,Room>();
		prepMap = new HashMap<NPC,Room>();
		welcomeMap = new HashMap<NPC,Room>();
		//Concert event
		concertMap.put(actor, theater);
		concertMap.put(cook, servantQuarters);
		concertMap.put(guard, entryHall);
		concertMap.put(guest, theater);
		concertMap.put(musician, theater);
		concertMap.put(waiter, servantQuarters);
		allEvents.put(concert, concertMap);
		//Dinner event
		dinnerMap.put(actor, diningHall);
		dinnerMap.put(cook, kitchen);
		dinnerMap.put(guard, servantQuarters);
		dinnerMap.put(guest, diningHall);
		dinnerMap.put(musician, diningHall);
		dinnerMap.put(waiter, diningHall);
		allEvents.put(dinner, dinnerMap);
		//Play event
		dramaMap.put(actor, theater);
		dramaMap.put(cook, kitchen);
		dramaMap.put(guard, entryHall);
		dramaMap.put(guest, theater);
		dramaMap.put(musician, theater);
		dramaMap.put(waiter, kitchen);
		allEvents.put(drama, dramaMap);
		//Dance event
		danceMap.put(actor, lounge);
		danceMap.put(cook, kitchen);
		danceMap.put(guard, entryHall);
		danceMap.put(guest, ballroom);
		danceMap.put(musician, ballroom);
		danceMap.put(waiter, ballroom);
		allEvents.put(dance, danceMap);
		//Free time event
		freeTimeMap.put(actor, lounge);
		freeTimeMap.put(cook, servantQuarters);
		freeTimeMap.put(guard, servantQuarters);
		freeTimeMap.put(guest, lounge);
		freeTimeMap.put(musician, lounge);
		freeTimeMap.put(waiter, servantQuarters);
		allEvents.put(freeTime,freeTimeMap);
		//Preparation event
		prepMap.put(actor, theater);
		prepMap.put(cook, kitchen);
		prepMap.put(guard, entryHall);
		prepMap.put(guest, notHere);
		prepMap.put(musician, ballroom);
		prepMap.put(waiter, servantQuarters);
		allEvents.put(prep, prepMap);
		//Welcome ceremony event
		welcomeMap.put(actor, entryHall);
		welcomeMap.put(cook, entryHall);
		welcomeMap.put(guard, entryHall);
		welcomeMap.put(guest, entryHall);
		welcomeMap.put(musician, entryHall);
		welcomeMap.put(waiter, entryHall);
		allEvents.put(welcome, welcomeMap);
	}
//////////////////////End of static declarations///////////////////////////////////////////////////

	//Member Variables
	private List<String> allNPCNames;
	public List<Event> eventSequence;
	public List<NPC> totalNPCs;
	public int numOfNPCs = 6;
	private Random rand;
	private Killer killer;
	private Room killedRoom;
	private Event killedEvent;
	
	//constructor
	public PartySchedule()
	{
		//init member variables
		allNPCNames = new ArrayList<>();
		eventSequence = new ArrayList<>();
		totalNPCs = new ArrayList<>();
		rand = new Random();
		//initial function calls
		try {
			initNPCs();
			setKiller();
			resetEvents();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			System.out.println("ERROR: Cannot read from text file");
			e.printStackTrace();
		}
	}
	
	
	
//-------------------Init functions---------------------------------------------------------
	//Inits NPC names by grabbing names randomly from NPCNames.txt
	public void initNPCs() throws Exception
	{
		//Read from file and setup game NPCs
		File namesFile = new File("NPCNames.txt");
		try(Scanner scanner = new Scanner(namesFile))
		{
			while(scanner.hasNextLine())
			{
				allNPCNames.add(scanner.nextLine());
			}
		} catch (FileNotFoundException error)
		{
			System.out.println("Error: NPCNames.txt file not found");
			error.printStackTrace();
			return;
		}
		
		actor.setName(allNPCNames.remove(rand.nextInt(0,allNPCNames.size())));
		cook.setName(allNPCNames.remove(rand.nextInt(0,allNPCNames.size())));
		guard.setName(allNPCNames.remove(rand.nextInt(0,allNPCNames.size())));
		guest.setName(allNPCNames.remove(rand.nextInt(0,allNPCNames.size())));
		musician.setName(allNPCNames.remove(rand.nextInt(0,allNPCNames.size())));
		waiter.setName(allNPCNames.remove(rand.nextInt(0,allNPCNames.size())));
		//Create NPC objects
		totalNPCs.add(actor);
		totalNPCs.add(cook);
		totalNPCs.add(guard);
		totalNPCs.add(guest);
		totalNPCs.add(musician);
		totalNPCs.add(waiter);
	}
	
	//Sets killer identity to a random npc
	private void setKiller()
	{
		int temp = rand.nextInt(totalNPCs.size());
		killer = new Killer(totalNPCs.get(temp), this);
	}
	
	//Empties event list and fills it with the default values
	public void resetEvents()
	{
		System.out.println("Events cleared");
		eventSequence.clear();
		eventSequence.add(prep);
		eventSequence.add(welcome);
		eventSequence.add(dinner);
	}
//--------------------------End of Init functions--------------------------------------------------------
	
	
	//Function to validate if the player's schedule is legal in the game rules
	public boolean validateSchedule()
	{
		boolean test = eventSequence.contains(dinner) && eventSequence.contains(welcome) && eventSequence.contains(prep);
		test = (test && (eventSequence.indexOf(prep) == 0) && (eventSequence.indexOf(welcome) == 1));
		
		return test;
	}
	
	
	
//-----------------------------------Player Input functions--------------------------------
	
	//For text-only build: places event 
	public void moveEvent(Event event, int newIndex)
	{
		if(eventSequence.remove(event))
		{
			//Event has been removed from it's spot on the list
		}
		//add event to the schedule at the specific point in time
		eventSequence.add(newIndex, event);
	}
	
	//for text-only build: inserts event into slot
	public void insertEvent(Event event, int index)
	{
		List<Event> temp = new ArrayList();
		for(int i = 0; i < index; i++)
		{
			temp.add(eventSequence.get(i));
		}
		temp.add(event);
		for(int i = index; i < eventSequence.size(); i++)
		{
			temp.add(eventSequence.get(i));
		}
		eventSequence.clear();
		for(Event e : temp)
		{
			eventSequence.add(e);
		}
	}
	
	//for text-only build: removes event from index
	public void removeEvent(int index)
	{
		eventSequence.remove(index);
	}
	
	//function to start party.  This indicates killer to get room and event to kill player
	public void startKiller()
	{
		killer.getNewKill();
		System.out.println(killer.getDeathReport());
		System.out.println();
	}
	
	//function to get death report of last night
	public void getDeathReport()
	{
		System.out.println(killer.getDeathReport());
		System.out.println();
	}
	
	//Function to print out all NPCs and their locations at time of Event E
	public String getNPCPositions(Event e)
	{
		String s = "";
		for(NPC n : allEvents.get(e).keySet())
		{
			s = s + n.name() + " should be at the " + allEvents.get(e).get(n).name() + '\n';
		}
		
		return s;
	}
	
	//Function to compare player accusation to killer identity
	public boolean accuseKiller(int i)
	{
		return (totalNPCs.get(i) == killer.getID());
	}
	
//-----------------------------------------End of Player Input Functions------------------------------------
	
//------------------------------------------Info functions for killer AI interface-----------------------------
	//Function tells if NPC is alone during a specific event
	public boolean isAloneNPC(NPC n, Event e)
	{
		for(NPC other : allEvents.get(e).keySet())
		{
			//Checks if NPCs aren't the same person and if they are in the same room together, returning false if so
			if((other != n) && (allEvents.get(e).get(other) == allEvents.get(e).get(n)))
			{
				return false;
			}
		}
		return true;
	}
	
	
	//Function gets list of all most populated rooms
	public Room getBiggestRoom(Event e)
	{
		HashMap<Room, List<NPC>> checkMap = new HashMap<Room, List<NPC>>();
		
		//For each NPC, places them in a new hashmap of Room, List<NPC> pairings to get the specific rooms they were in for Event e
		for(NPC n : allEvents.get(e).keySet())
		{
			if(!checkMap.containsKey(allEvents.get(e).get(n)))
			{
				checkMap.put(allEvents.get(e).get(n), new ArrayList<NPC>());
			}
			checkMap.get(allEvents.get(e).get(n)).add(n);
		}
		
		Room temp = null;
		int big = -1;
		//Iterates over rooms and checks to see which one is the most populated
		for(Room r : checkMap.keySet())
		{
			if(checkMap.get(r).size() > big)
			{
				temp = r;
				big = checkMap.get(r).size();
			}
		}
		
		return temp;
	}
	
	
//--------------------------------------------End of info functions for killer AI-----------------------------------
	
	//free function to test anything
	public void test()
	{
		System.out.println(killer.getID().name());
	}
	
	
	
}

package player;
import npc.*;

import java.util.InputMismatchException;
import java.util.Scanner;
import event.*;
import ai.Killer;

public class Narrator {
	//member variables
	private PartySchedule partySchedule;
	private boolean gaming;
	
	//Constructor
	public Narrator()
	{
		partySchedule = new PartySchedule();
		gaming = true;
		
	}
	
	//Getter functions
	public PartySchedule schedule()
	{
		return partySchedule;
	}
	
//----------------------------Talking functions-----------------------
	
	//Intro dialogue
	public void playIntro()
	{
		//partySchedule.test();
		System.out.println("Welcome to Dead Manor!  You are the lord of this fine estate, and you have been for well over 5,000 years now.");
		System.out.println("However, during one of your noble parties just last month, someone tried to assassinate you!");
		System.out.println("Which would have been quite concerning if not for the fact that you're a zombie and death doesn't really tend to stick...");
		System.out.println("Honestly you weren't even sure it was an assassination when you woke up in the dining hall until you looked in the mirror and saw the giant mace in your caved skull.");
		System.out.println("So now you need to determine who is out to kill you, but a formal investigation would just raise attention, this needs to be sneaky...");
		System.out.println("Thankfully death is more of an inconvienence than an actual concern, so finding the rebellious party is not an urgent matter.");
		System.out.println("The path forward is obvious: keep hosting your parties, and keep getting killed by your assassin.  Organize the party schedules and use your death location(s) to find the connecting link!");
		System.out.println();
	}
	
	//Prints out the list of NPC names and their classes
	public void printNPCNames()
	{
		System.out.println("A list of the suspect names and jobs: ");
		for(NPC n : partySchedule.totalNPCs)
		{
			System.out.println(n.name() + ".  Job: " + n.job());
		}
		System.out.println();
	}
	
	
	
	//Prints out the assassin rules the player is aware of
	public void printAssassinBook()
	{
		System.out.println("AN ASSASSIN'S GUIDE TO KILLING A NOBLE");
		System.out.println("1. Only kill your target when other potential suspects are around.");
		System.out.println("2. Never kill your target right away, wait a couple hours before your first contact to execute the job.");
		System.out.println("3. Never attempt an assassination in the same spot twice in a row.");  //Workshop wording
		System.out.println("4. Be prepared to break cover before compromising on these rules.  If you need to tresspass and move locations to be in a crowded area, do so.");
		System.out.println("5. If moving locations still doesn't help, and you must compromise a rule, compromise on rule 2.");
		System.out.println();
	}
	
	
	
	
//-------------------------------End of talking functions----------------------------------

//-------------------------------Menu functions-------------------------------------------------
	//Prints out the current itenerary for the party
	public boolean printCurrentSchedule(Scanner input)
	{
		int i = 0;
		System.out.println("Current Schedule: ");
		for(Event e : partySchedule.eventSequence)
		{
			i++;
			System.out.println(i + ": " + e.name());
		}
		System.out.println();
		//Print out menu so player can see where people are supposed to be for each event
		System.out.println("Type the number of the event to see the assigned locations for each person, type 0 to exit");
		
		int g;
		if(input.hasNextInt())
		{
			g = input.nextInt();
			
			if(g == 0)
			{
				return false;
			}
			else if(g <= partySchedule.eventSequence.size())
			{
				System.out.println(partySchedule.getNPCPositions(partySchedule.eventSequence.get(g-1)));
				return true;
			}
			else
			{
				System.out.println("ERROR: Number not in sequence!");
				return true;
			}
		}
		else
		{
			System.out.println("ERROR: choice not found");
			input.next();
		}
		
		return true;
	}
	
	
	//prints menu of slots to remove
	public boolean printEventRemoveMenu(Scanner input)
	{
		System.out.println("Type the number of the slot you want to insert the new event:");
		int i = 1;
		for(i = 1; i <= partySchedule.eventSequence.size(); i++)
		{
			System.out.println(i + ".  Current Slot: " + partySchedule.eventSequence.get(i-1).name() );
		}
		System.out.println("0: Quit");
		int g;
		
		if(input.hasNextInt())
		{
			g = input.nextInt();
			
			if(g == 1)
			{
				System.out.println("ERROR: Prep event cannot be removed!");
			}
			else if (g == 2)
			{
				System.out.println("ERROR: Welcome Ceremony event cannot be removed!");
			}
			else if (g == 0)
			{
				return false;
			}
			else if (g == partySchedule.eventSequence.indexOf(PartySchedule.dinner) + 1)
			{
				System.out.println("ERROR: Dinner event cannot be removed!");
			}
			else if (g <= partySchedule.eventSequence.size())
			{
				partySchedule.removeEvent(g-1);
				return false;
			}
			else
			{
				System.out.println("ERROR: Slot doesn't exist");
			}
		}
		else
		{
			System.out.println("ERROR: choice not found");
			input.next();
		}
		
		return true;
	}
	
	
	//Prints out menu of slots
	public boolean printEventSlotMenu(Scanner input, Event e)
	{
		System.out.println("Type the number of the slot you want to insert the new event:");
		int i = 1;
		for(i = 1; i <= partySchedule.eventSequence.size(); i++)
		{
			System.out.println(i + ".  Current Slot: " + partySchedule.eventSequence.get(i-1).name() );
		}
		System.out.println(i + ".  Current Slot: None");
		System.out.println("0: Quit");
		int g;
		if(input.hasNextInt())
		{
			g = input.nextInt();
			
			if(g == 1)
			{
				System.out.println("ERROR: Prep event cannot be moved!");
			}
			else if (g == 2)
			{
				System.out.println("ERROR: Welcome Ceremony event cannot be moved!");
			}
			else if (g == 0)
			{
				return false;
			}
			else if (g <= partySchedule.eventSequence.size() + 1)
			{
				partySchedule.insertEvent(e, g-1);
				return false;
			}
			else
			{
				System.out.println("ERROR: Slot not available");
			}
		}
		else
		{
			System.out.println("ERROR: choice not found");
			input.next();
		}
		
		return true;
	}
	
	
	//Prints out menu with event add options
	public boolean printAddEventMenu(Scanner input)
	{
			System.out.println("1: Concert");
			System.out.println("2: Theater Play");
			System.out.println("3: Royal Ball");
			System.out.println("4: Socializing Free Time");
			System.out.println("0: Back");
			int i;
			if(input.hasNextInt())
			{
				i = input.nextInt();
				
				//Switch statement for menu options
				switch(i)
				{
				case 1:
					if(partySchedule.eventSequence.indexOf(PartySchedule.concert) >= 0)
					{
						System.out.println("ERROR: Event is already in itenerary");
						return false;
					}
					//pull up menu to add concert
					while(printEventSlotMenu(input, PartySchedule.concert))
					{
						//menu
					}
					return false;
				case 2:
					if(partySchedule.eventSequence.indexOf(PartySchedule.drama) >= 0)
					{
						System.out.println("ERROR: Event is already in itenerary");
						return false;
					}
					//pull up menu to add play
					while(printEventSlotMenu(input, PartySchedule.drama))
					{
						//menu
					}
					return false;
				case 3:
					if(partySchedule.eventSequence.indexOf(PartySchedule.dance) >= 0)
					{
						System.out.println("ERROR: Event is already in itenerary");
						return false;
					}
					//pull up menu to add dance
					while(printEventSlotMenu(input, PartySchedule.dance))
					{
						//menu
					}
					return false;
				case 4:
					if(partySchedule.eventSequence.indexOf(PartySchedule.freeTime) >= 0)
					{
						System.out.println("ERROR: Event is already in itenerary");
						return false;
					}
					//pull up menu to add free time
					while(printEventSlotMenu(input, PartySchedule.freeTime))
					{
						//menu
					}
					return false;
				case 0:
					//quit out of menu
					return false;
				default:
					System.out.println("ERROR: Value not recognized");
				}
			}
			else
			{
				System.out.println("ERROR: choice not found");
				input.next();
			}
			
			return true;
	}
	
	
	//Function to print out accusation menu
	public boolean printAccusationMenu(Scanner input)
	{
		System.out.println("Here's the list of suspects.  Type the number next to the one you want to accuse");
		int i = 1;
		
		//Print out the suspect names
		for(NPC n : partySchedule.totalNPCs)
		{
			System.out.println(i + ": " + n.name() + ".  Job: " + n.job());
			i++;
		}
		
		if(input.hasNextInt())
		{
			i = input.nextInt() - 1;
			if(i < partySchedule.totalNPCs.size())
			{
				//accuse person
				if(partySchedule.accuseKiller(i))
				{
					//If they were the killer you win
					System.out.println("Congrats!  You win!");
					gaming = false;
					return false;
				}
				else
				{
					//If not, keep going
					System.out.println("Too bad!  You guessed wrong!");
					return false;
				}
			}
			else
			{
				System.out.println("ERROR: Value not recognized");
				return true;
			}
		}
		else
		{
			System.out.println("ERROR: choice not found");
			return true;
		}
		
	}
	
	
	//Prints out player main options
		public boolean printMainMenu(Scanner input)
		{
			while(gaming)
			{
				System.out.println("1: Start the party");
				System.out.println("2: View the party schedule");
				System.out.println("3: Add event to the schedule");
				System.out.println("4: Remove event from the schedule");
				System.out.println("5: View the list of suspects");
				System.out.println("6: Check the assassin playbook");
				System.out.println("7: View the latest death report");
				System.out.println("8: Make an accusation");
				System.out.println("0: Quit");
				int i;
				if(input.hasNextInt())
				{
					i = input.nextInt();
					//Switch statement on next player input
					switch(i)
					{
					case 1:
						//Start the party
						System.out.println("Starting the party...");
						System.out.println();
						System.out.println("Getting assassinated...");
						System.out.println();
						partySchedule.startKiller();
						break;
					case 2:
						//Print out the party schedule
						while(printCurrentSchedule(input))
						{
							//check schedule menu
						}
						break;
					case 3:
						//Add event to party schedule
						while(printAddEventMenu(input))
						{
							//event menu
						}
						break;
					case 4:
						//Remove event from party schedule
						while(printEventRemoveMenu(input))
						{
							//remove event menu
						}
						break;
					case 5:
						//Prints out all suspect NPC names
						printNPCNames();
						break;
					case 6:
						//Prints out assassin logic for the enemy AI
						printAssassinBook();
						break;
					case 7:
						//Prints out latest death report
						partySchedule.getDeathReport();
						break;
					case 8:
						//prints out accusation menu
						while(printAccusationMenu(input))
						{
							
						}
						break;
					case 0:
						//quit game
						gaming = false;
						System.out.println("Quitting...");
						return false;
					default:
						System.out.println("ERROR: choice not found");
						break;
					}
				}
				else
				{
					System.out.println("ERROR: choice not found");
					input.next();
				}
			}
			
			return true;
		}
		
		
//--------------------------------End of menu functions--------------------------------------------------
}

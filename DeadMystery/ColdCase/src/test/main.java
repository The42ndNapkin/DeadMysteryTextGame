package test;
import player.*;
//Hopefully removing these dependencies in the end
import npc.*;
import event.*;
import room.*;
import java.util.Scanner;

public class main {

	public static void main(String[] args){
		//Create all universal objects and instantiations here
		Narrator n = new Narrator();
		boolean playing = true;
		Scanner input = new Scanner(System.in);
		
		//n.schedule().test();
		n.playIntro();
		n.printNPCNames();
		
		
		while(playing)
		{
			if(n.printMainMenu(input))
			{
				
			}
			else
			{
				playing = false;
			}
		}
		
	}

}

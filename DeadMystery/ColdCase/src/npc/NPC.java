package npc;
//imports
import java.util.List;
import room.Room;

//NPC base class
public class NPC {
	//Member variables
	protected String name;
	protected String job;
	
	//constructors
	public NPC(String name, String job)
	{
		this.name = name;
		this.job = job;
	}
	public NPC()
	{
		name = "";
		job = "";
	}
	public NPC(String job)
	{
		name = "";
		this.job = job;
	}
	
	//universal functions
	public String name()
	{
		return name;
	}
	public String job()
	{
		return job;
	}
	
	public void setName(String na)
	{
		name = na;
	}
	
}

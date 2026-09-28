public class Server
{

    private String id;

    private int meanTimeBetweenFailures;


    private boolean up;


    private int lastStateChangeTime;
    private int nextFailureTime;
    private int recoveryTime;


    private int totalUptime;
    private int totalDowntime;
    private int failureCount;
    private int totalTimeBetweenFailures;



    public Server(String id, int meanTimeBetweenFailures) 
    {
        this.id = id;
        this.meanTimeBetweenFailures = meanTimeBetweenFailures;

        this.up = true;

        this.lastStateChangeTime = 0;
        this.nextFailureTime = 0;
        this.recoveryTime = -1;

        this.totalUptime = 0;
        this.totalDowntime = 0;
        this.failureCount = 0;
        this.totalTimeBetweenFailures = 0;
    }

    public String getId()
    {
        return id;
    }

    public int getMeanTimeBetweenFailures()
    {
        return meanTimeBetweenFailures;
    }

    public boolean isUp()
    {
        return up;
    }

    

    public static void main(String [] args)
    {

    }
}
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
        return this.id;
    }

    public int getMeanTimeBetweenFailures()
    {
        return this.meanTimeBetweenFailures;
    }

    public boolean isUp()
    {
        return this.up;
    }

    public int getRecoveryTime()
    {
        return this.recoveryTime;
    }

    public void fail(int currentTime) 
    {
        if (!this.up) 
        {
            return;
        }

        this.totalUptime += currentTime - this.lastStateChangeTime;

        up = false;

        this.failureCount++;

        this.lastStateChangeTime = currentTime;

        this.recoveryTime = currentTime + 2;
    }

    public void recover(int currentTime) 
    {
        if (this.up) 
        {
            return;
        }

        this.totalDowntime += currentTime - this.lastStateChangeTime;


        this.up = true;

        this.lastStateChangeTime = currentTime;

        this.recoveryTime = -1;
    }

    public static void main(String [] args)
    {

    }
}
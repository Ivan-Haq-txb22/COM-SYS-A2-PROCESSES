import java.util.Random;

public class Server
{

    private String id;

    private int meanTimeBetweenFailures;
    private static Random random = new Random();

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
        this.nextFailureTime = generateFailureInterval();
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

    public int getNextFailureTime()
    {
        return this.nextFailureTime;
    }

    public int getTotalUptime()
    {
        return this.totalUptime;
    }

    public int getTotalDowntime()
    {
        return this.totalDowntime;
    }

    public int getFailureCount()
    {
        return failureCount;
    }

    public void setNextFailureTime(int nextFailureTime)
    {
        this.nextFailureTime = nextFailureTime;
    }

    public static int generateMeanTimeBetweenFailures()
    {
        return random.nextInt(11) + 10;
    }

    private int generateFailureInterval() 
    {
        double lambda = 1.0 / this.meanTimeBetweenFailures;

        double u = random.nextDouble();

        double interval = -Math.log(u) / lambda;

        return Math.max(1, (int) Math.round(interval));
    }

    public void scheduleNextFailure(int currentTime) 
    {
        int interval = generateFailureInterval();

        nextFailureTime = currentTime + interval;
    }

    public void finishSimulation(int finalTime) 
    {
        if (up) 
        {
            totalUptime += finalTime - lastStateChangeTime;
        }
        else
        {
            totalDowntime += finalTime - lastStateChangeTime;
        }
    }

    public double getAvailability() 
    {

        int totalTime = totalUptime + totalDowntime;

        if (totalTime == 0) 
        {
            return 0.0;
        }

        return (double) totalUptime / totalTime;
    }

    public double getMTBF() 
    {
        if (failureCount <= 1)
        {
            return 0.0;
        }

        return (double) totalTimeBetweenFailures / (failureCount - 1);
    }

    public void fail(int currentTime) 
    {

        if (!up) 
        {
            return;
        }

        totalUptime += currentTime - lastStateChangeTime;

        up = false;

        failureCount++;

        lastStateChangeTime = currentTime;

        recoveryTime = currentTime + 2;
    }

    public void recover(int currentTime) 
    {

        if (up) 
        {
            return;
        }

        totalDowntime += currentTime - lastStateChangeTime;

        up = true;

        lastStateChangeTime = currentTime;

        recoveryTime = -1;

    
        scheduleNextFailure(currentTime);
    }



    public static void main(String [] args)
    {

    }
}
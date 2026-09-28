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
    private int previousFailureTime;



    public Server(String id, int meanTimeBetweenFailures, Random random) 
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
        this.previousFailureTime = -1;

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

        if (previousFailureTime != -1) 
        {
            totalTimeBetweenFailures += currentTime - previousFailureTime;
        }

        previousFailureTime = currentTime;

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
        Random random = new Random();
        int N = 2;
        int numberOfRuns = 5;

        Server[] servers = new Server[N];

        for (int i = 0; i < N; i++) 
        {

            int T = generateMeanTimeBetweenFailures();

            String id = String.format("S%02d", i);

            servers[i] = new Server(id, T, random);
        }

        System.out.println("Server Configuration");
        System.out.println("--------------------");

        for (Server server : servers) 
        {
            System.out.printf("%s | %d |%n", server.getId(), server.getMeanTimeBetweenFailures());
        }

        double totalSystemFailureTime = 0;
        double[] totalUptime = new double[N];
        double[] totalDowntime = new double[N];
        double[] totalAvailability = new double[N];
        double[] totalMTBF = new double[N];

        for (int run = 1; run <= numberOfRuns; run++) 
        {
            System.out.println();
            System.out.println("Simulation " + run);

            Server[] runServers = new Server[N];

            for (int i = 0; i < N; i++) 
            {
                runServers[i] = new Server(servers[i].getId(), servers[i].getMeanTimeBetweenFailures(), random);
            }
            int systemFailureTime = simulate(runServers);

            System.out.println("System failure time: " + systemFailureTime);

            totalSystemFailureTime += systemFailureTime;

            for (int i = 0; i < N; i++)
            {
                totalUptime[i] += runServers[i].getTotalUptime();
                totalDowntime[i] += runServers[i].getTotalDowntime();
                totalAvailability[i] += runServers[i].getAvailability();
                totalMTBF[i] += runServers[i].getMTBF();
            }
        }

        System.out.println();
        System.out.println("========================================");
        System.out.println("           SIMULATION STATISTICS");
        System.out.println("========================================");
        System.out.printf("%-10s | %-15s%n","Statistic", "Average");
        System.out.println("----------------------------------------");
        System.out.printf("%-10s | %.2f hours%n","Uptime", average(totalUptime));
        System.out.printf("%-10s | %.2f hours%n","Downtime", average(totalDowntime));
        System.out.printf("%-10s | %.4f%n","Availability", average(totalAvailability));
        System.out.printf("%-10s | %.2f hours%n","MTBF", average(totalMTBF));
        System.out.printf("%-10s | %.2f hours%n", "System Failure", totalSystemFailureTime / numberOfRuns);
        System.out.println("========================================");
    }

    public static double average(double[] values)
    {
        double sum = 0;

        for (double value : values)
        {
            sum += value;
        }

        return sum / values.length;
    }

    public static int simulate(Server[] servers) 
    {

        int currentTime = 0;

        System.out.print("       ");

        for (Server server : servers) {
            System.out.printf(
                    "| %-4s ",
                    server.getId()
            );
        }

        System.out.println("|");

        printState(currentTime, servers);


        while (true) 
        {
            int nextEventTime = Integer.MAX_VALUE;

            for (Server server : servers) 
            {
                if (server.isUp()) 
                {
                    if (server.getNextFailureTime() < nextEventTime) 
                    {
                        nextEventTime = server.getNextFailureTime();
                    }
                }
                else 
                {
                    if (server.getRecoveryTime() < nextEventTime) 
                    {
                        nextEventTime = server.getRecoveryTime();
                    }
                }
            }


            currentTime = nextEventTime;


            for (Server server : servers) 
            {
                if (!server.isUp() && server.getRecoveryTime() == currentTime) 
                {
                    server.recover(currentTime);
                }
            }

            for (Server server : servers)
            {

                if (server.isUp() && server.getNextFailureTime() == currentTime) 
                {
                    server.fail(currentTime);
                }
            }

            if (allServersDown(servers)) 
            {
                for (Server server : servers) 
                {
                    server.finishSimulation(currentTime);
                }

                printState(currentTime, servers);

                return currentTime;
            }


            printState(currentTime, servers);
        }
    }

    public static boolean allServersDown(Server[] servers) 
    {

        for (Server server : servers) 
        {

            if (server.isUp()) 
            {
                return false;
            }
        }
        return true;
    }

     public static void printState(int currentTime,Server[] servers) 
     {

        System.out.printf("%5d  ", currentTime);

        for (Server server : servers) 
        {
            System.out.printf("| %-4s ", server.isUp() ? "UP" : "DOWN");
        }
        System.out.println("|");
    }
}
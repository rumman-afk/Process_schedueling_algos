package osproject;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        CPUScheduling cpu = new CPUScheduling();

        int n, choice, runAgain = 1;

        while (runAgain == 1) {
            System.out.print("Enter number of processes: ");
            n = sc.nextInt();

            Process[] p = new Process[n];

            for (int i = 0; i < n; i++) {
                p[i] = new Process(i + 1, 0, 0);
                System.out.print("Enter arrival time for P" + (i + 1) + ": ");
                p[i].arrival_time = sc.nextInt();
                System.out.print("Enter burst time for P" + (i + 1) + ": ");
                p[i].burst_time = sc.nextInt();
            }

            System.out.println("\nSelect Scheduling Algorithm:");
            System.out.println("1. FCFS\n2. SJF\n3. Round Robin\n4. Priority");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    cpu.fcfs(p, n);
                    break;
                case 2:
                    cpu.sjf(p, n);
                    break;
                case 3:
                    cpu.roundRobin(p, n, 3);  // Assume quantum of 3
                    break;
                case 4:
                    for (int i = 0; i < n; i++) {
                        System.out.print("Enter priority for P" + (i + 1) + ": ");
                        p[i].priority = sc.nextInt();
                    }
                    cpu.priorityScheduling(p, n);
                    break;
                default:
                    System.out.println("Invalid choice.");
            }

            System.out.print("\nDo you want to schedule more processes? (1 = Yes, 0 = No): ");
            runAgain = sc.nextInt();
        }

        System.out.println("Exiting CPU Scheduler...");
    }
}

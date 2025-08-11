package osproject;
import java.util.*;

public class CPUScheduling {

    // Sort by arrival time for FCFS
    public void sortByArrivalTime(Process[] p, int n) {
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (p[j].arrival_time < p[i].arrival_time) {
                    Process temp = p[i];
                    p[i] = p[j];
                    p[j] = temp;
                }
            }
        }
    }
    public String multilevelQueueScheduling(Process[] p, int n, int quantum) {
        List<Process> queue1 = new ArrayList<>();
        List<Process> queue2 = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (p[i].priority < 5)
                queue1.add(p[i]);
            else
                queue2.add(p[i]);
        }

        StringBuilder result = new StringBuilder();
        result.append("\n--- Executing Queue 1 (Round Robin, priority < 5) ---\n");
        result.append(roundRobin(queue1.toArray(new Process[0]), queue1.size(), quantum)).append("\n");

        result.append("\n--- Executing Queue 2 (FCFS, priority >= 5) ---\n");
        result.append(fcfs(queue2.toArray(new Process[0]), queue2.size()));

        return result.toString();
    }

    // Sort by burst time for SJF
    public void sortByBurstTime(Process[] p, int n) {
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (p[j].burst_time < p[i].burst_time) {
                    Process temp = p[i];
                    p[i] = p[j];
                    p[j] = temp;
                }
            }
        }
    }

    // First Come First Serve (FCFS) Scheduling
    public String fcfs(Process[] p, int n) {
        sortByArrivalTime(p, n);
        int Turnaround_time = 0, Waiting_time = 0, Response_time = 0, time = 0;
        StringBuilder result = new StringBuilder("------- FCFS Scheduling -------\n");

        for (int i = 0; i < n; i++) {
            if (time < p[i].arrival_time) {
                time = p[i].arrival_time;
            }

            int WT = time - p[i].arrival_time;
            int TAT = WT + p[i].burst_time;
            int RT = time - p[i].arrival_time;

            time += p[i].burst_time;

            Waiting_time += WT;
            Turnaround_time += TAT;
            Response_time += RT;

            // Store results in Process object for GUI display
            p[i].waiting_time = WT;
            p[i].turnaround_time = TAT;
            p[i].response_time = RT;
            p[i].completion_time = time;

            result.append("P").append(p[i].ID)
                  .append(": Waiting Time = ").append(WT)
                  .append(", Turnaround Time = ").append(TAT)
                  .append(", Response Time = ").append(RT)
                  .append("\n");
        }
        
        double avgWaitingTime = (double) Waiting_time / n;
        double avgTurnaroundTime = (double) Turnaround_time / n;
        double avgResponseTime = (double) Response_time / n;
        
        result.append("Average Waiting Time: ").append(String.format("%.2f", avgWaitingTime)).append("\n");
        result.append("Average Turnaround Time: ").append(String.format("%.2f", avgTurnaroundTime)).append("\n");
        result.append("Average Response Time: ").append(String.format("%.2f", avgResponseTime));
        
        return result.toString();
    }

    // Shortest Job First (Non-preemptive) Scheduling
    public String sjf(Process[] p, int n) {
        int completed = 0, time = 0;
        int Turnaround_time = 0, Waiting_time = 0, Response_time = 0;
        boolean[] is_completed = new boolean[n];
        StringBuilder result = new StringBuilder("------- SJF Scheduling (Non-preemptive) -------\n");

        while (completed < n) {
            int idx = -1;
            int min_burst = Integer.MAX_VALUE;

            for (int i = 0; i < n; i++) {
                if (p[i].arrival_time <= time && !is_completed[i]) {
                    if (p[i].burst_time < min_burst) {
                        min_burst = p[i].burst_time;
                        idx = i;
                    }
                }
            }

            if (idx != -1) {
                int WT = time - p[idx].arrival_time;
                int TAT = WT + p[idx].burst_time;
                int RT = time - p[idx].arrival_time;

                time += p[idx].burst_time;
                is_completed[idx] = true;
                completed++;

                Waiting_time += WT;
                Turnaround_time += TAT;
                Response_time += RT;

                // Store results in Process object for GUI display
                p[idx].waiting_time = WT;
                p[idx].turnaround_time = TAT;
                p[idx].response_time = RT;
                p[idx].completion_time = time;

                result.append("P").append(p[idx].ID)
                      .append(": Waiting Time = ").append(WT)
                      .append(", Turnaround Time = ").append(TAT)
                      .append(", Response Time = ").append(RT)
                      .append("\n");
            } else {
                time++;  // CPU is idle, move forward
            }
        }

        double avgWaitingTime = (double) Waiting_time / n;
        double avgTurnaroundTime = (double) Turnaround_time / n;
        double avgResponseTime = (double) Response_time / n;
        
        result.append("Average Waiting Time: ").append(String.format("%.2f", avgWaitingTime)).append("\n");
        result.append("Average Turnaround Time: ").append(String.format("%.2f", avgTurnaroundTime)).append("\n");
        result.append("Average Response Time: ").append(String.format("%.2f", avgResponseTime));
        
        return result.toString();
    }

    // Priority Scheduling (Preemptive)
    public String priorityScheduling(Process[] p, int n) {
        int completed = 0, time = 0;
        int Turnaround_time = 0, Waiting_time = 0, Response_time = 0;
        boolean[] is_completed = new boolean[n];
        StringBuilder result = new StringBuilder("------- Priority Scheduling (Preemptive) -------\n");

        while (completed < n) {
            int idx = -1;
            int highest_priority = Integer.MIN_VALUE;

            for (int i = 0; i < n; i++) {
                if (p[i].arrival_time <= time && !is_completed[i]) {
                    if (p[i].priority > highest_priority) {
                        highest_priority = p[i].priority;
                        idx = i;
                    }
                }
            }

            if (idx != -1) {
                int WT = time - p[idx].arrival_time;
                int TAT = WT + p[idx].burst_time;
                int RT = time - p[idx].arrival_time;

                time += p[idx].burst_time;
                is_completed[idx] = true;
                completed++;

                Waiting_time += WT;
                Turnaround_time += TAT;
                Response_time += RT;

                // Store results in Process object for GUI display
                p[idx].waiting_time = WT;
                p[idx].turnaround_time = TAT;
                p[idx].response_time = RT;
                p[idx].completion_time = time;

                result.append("P").append(p[idx].ID)
                      .append(": Waiting Time = ").append(WT)
                      .append(", Turnaround Time = ").append(TAT)
                      .append(", Response Time = ").append(RT)
                      .append("\n");
            } else {
                time++;  // CPU is idle, move forward
            }
        }

        double avgWaitingTime = (double) Waiting_time / n;
        double avgTurnaroundTime = (double) Turnaround_time / n;
        double avgResponseTime = (double) Response_time / n;
        
        result.append("Average Waiting Time: ").append(String.format("%.2f", avgWaitingTime)).append("\n");
        result.append("Average Turnaround Time: ").append(String.format("%.2f", avgTurnaroundTime)).append("\n");
        result.append("Average Response Time: ").append(String.format("%.2f", avgResponseTime));
        
        return result.toString();
    }

    // Round Robin Scheduling
    public String roundRobin(Process[] p, int n, int quantum) {
        Queue<Integer> q = new LinkedList<>();
        boolean[] in_queue = new boolean[n];
        int time = 0, completed = 0;
        int Waiting_time = 0, Turnaround_time = 0, Response_time = 0;
        int[] response_time = new int[n];
        StringBuilder result = new StringBuilder("------- Round Robin Scheduling (Quantum = " + quantum + ") -------\n");

        Arrays.fill(response_time, -1);

        for (int i = 0; i < n; i++) {
            p[i].remaining_time = p[i].burst_time;
        }

        // Enqueue processes that have arrived at time 0
        for (int i = 0; i < n; i++) {
            if (p[i].arrival_time <= time && !in_queue[i]) {
                q.add(i);
                in_queue[i] = true;
            }
        }

        while (completed < n) {
            if (!q.isEmpty()) {
                int idx = q.poll();

                // Record response time
                if (response_time[idx] == -1)
                    response_time[idx] = time - p[idx].arrival_time;

                int exec_time = Math.min(quantum, p[idx].remaining_time);
                time += exec_time;
                p[idx].remaining_time -= exec_time;

                // Check for new arrivals during this quantum
                for (int i = 0; i < n; i++) {
                    if (p[i].arrival_time <= time && !in_queue[i] && p[i].remaining_time > 0) {
                        q.add(i);
                        in_queue[i] = true;
                    }
                }

                if (p[idx].remaining_time > 0) {
                    q.add(idx);
                } else {
                    completed++;
                    int TAT = time - p[idx].arrival_time;
                    int WT = TAT - p[idx].burst_time;
                    int RT = response_time[idx];

                    Waiting_time += WT;
                    Turnaround_time += TAT;
                    Response_time += RT;

                    // Store results in Process object for GUI display
                    p[idx].waiting_time = WT;
                    p[idx].turnaround_time = TAT;
                    p[idx].response_time = RT;
                    p[idx].completion_time = time;

                    result.append("P").append(p[idx].ID)
                          .append(": Waiting Time = ").append(WT)
                          .append(", Turnaround Time = ").append(TAT)
                          .append(", Response Time = ").append(RT)
                          .append("\n");
                }
            } else {
                time++;
                for (int i = 0; i < n; i++) {
                    if (p[i].arrival_time <= time && !in_queue[i] && p[i].remaining_time > 0) {
                        q.add(i);
                        in_queue[i] = true;
                    }
                }
            }
        }

        double avgWaitingTime = (double) Waiting_time / n;
        double avgTurnaroundTime = (double) Turnaround_time / n;
        double avgResponseTime = (double) Response_time / n;
        
        result.append("Average Waiting Time: ").append(String.format("%.2f", avgWaitingTime)).append("\n");
        result.append("Average Turnaround Time: ").append(String.format("%.2f", avgTurnaroundTime)).append("\n");
        result.append("Average Response Time: ").append(String.format("%.2f", avgResponseTime));
        
        return result.toString();
    }
}
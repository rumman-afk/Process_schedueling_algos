package osproject;

public class Process {
    int ID;
    int arrival_time;
    int burst_time;
    int remaining_time;
    int priority;
    int queue_level;
    
    // Fields needed for GUI display
    int waiting_time;
    int turnaround_time;
    int completion_time;
    int response_time;
    
    public Process(int ID, int arrival_time, int burst_time) {
        this.ID = ID;
        this.arrival_time = arrival_time;
        this.burst_time = burst_time;
        this.remaining_time = burst_time;
        this.priority = 0; // Default priority is 0
        this.queue_level = 0; // Default queue level
        
        // Initialize GUI-related fields
        this.waiting_time = 0;
        this.turnaround_time = 0;
        this.completion_time = 0;
        this.response_time = 0;
    }
}
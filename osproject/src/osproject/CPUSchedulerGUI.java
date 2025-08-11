package osproject;

import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Group;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Spinner;
import org.eclipse.swt.widgets.Table;
import org.eclipse.swt.widgets.TableColumn;
import org.eclipse.swt.widgets.TableItem;
import org.eclipse.swt.widgets.Text;
import org.eclipse.swt.custom.TableEditor;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.widgets.Canvas;
import org.eclipse.swt.widgets.Composite;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class CPUSchedulerGUI {
    protected Shell shell;
    private Spinner processCountSpinner;
    private Table processTable;
    private Table resultsTable;
    private Text resultsText;
    private Combo algorithmCombo;
    private Spinner quantumSpinner;
    private Canvas ganttChart;
    private CPUScheduling cpu = new CPUScheduling();
    private List<Process> processes = new ArrayList<>();
    private List<GanttChartItem> ganttItems = new ArrayList<>();
    
    // For storing process execution order for Gantt chart
    private class GanttChartItem {
        int processId;
        int startTime;
        int endTime;
        Color color;
        
        public GanttChartItem(int processId, int startTime, int endTime) {
            this.processId = processId;
            this.startTime = startTime;
            this.endTime = endTime;
            // Generate a random color for this process
            Random rand = new Random(processId * 100);
            this.color = new Color(Display.getCurrent(), 
                    100 + rand.nextInt(155), 
                    100 + rand.nextInt(155), 
                    100 + rand.nextInt(155));
        }
    }
    
    /**
     * Launch the application.
     * @param args
     */
    public static void main(String[] args) {
        try {
            CPUSchedulerGUI window = new CPUSchedulerGUI();
            window.open();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Open the window.
     */
    public void open() {
        Display display = Display.getDefault();
        createContents();
        shell.open();
        shell.layout();
        while (!shell.isDisposed()) {
            if (!display.readAndDispatch()) {
                display.sleep();
            }
        }
    }
    
    /**
     * Create contents of the window.
     */
    protected void createContents() {
        shell = new Shell();
        shell.setSize(2000, 700);
        shell.setText("CPU Scheduling Simulator");
        shell.setLayout(new GridLayout(1, false));
        
        // Top section with two columns
        Composite topSection = new Composite(shell, SWT.NONE);
        topSection.setLayout(new GridLayout(2, false));
        topSection.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
        
        // Left side - Input area
        Group inputGroup = new Group(topSection, SWT.NONE);
        inputGroup.setText("Input Parameters");
        inputGroup.setLayout(new GridLayout(2, false));
        inputGroup.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
        
        // Process count input
        Label lblProcessCount = new Label(inputGroup, SWT.NONE);
        lblProcessCount.setText("Number of Processes:");
        
        processCountSpinner = new Spinner(inputGroup, SWT.BORDER);
        processCountSpinner.setMinimum(1);
        processCountSpinner.setMaximum(20);
        processCountSpinner.setSelection(3);
        processCountSpinner.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
        
        // Algorithm selection
        Label lblAlgorithm = new Label(inputGroup, SWT.NONE);
        lblAlgorithm.setText("Scheduling Algorithm:");
        
        algorithmCombo = new Combo(inputGroup, SWT.READ_ONLY);
        algorithmCombo.setItems(new String[] {"FCFS", "SJF", "Round Robin", "Priority", "Multilevel Queue"});
        algorithmCombo.select(0);
        algorithmCombo.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
        
        // Time quantum for Round Robin and Multilevel Queue
        Label lblQuantum = new Label(inputGroup, SWT.NONE);
        lblQuantum.setText("Time Quantum (for RR/MLQ):");
        
        quantumSpinner = new Spinner(inputGroup, SWT.BORDER);
        quantumSpinner.setMinimum(1);
        quantumSpinner.setMaximum(20);
        quantumSpinner.setSelection(3);
        quantumSpinner.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
        
        // Generate process table button
        Button btnGenerateTable = new Button(inputGroup, SWT.PUSH);
        btnGenerateTable.setText("Generate Process Table");
        GridData btnGridData = new GridData(SWT.FILL, SWT.CENTER, true, false);
        btnGridData.horizontalSpan = 2;
        btnGenerateTable.setLayoutData(btnGridData);
        
        // Process table
        processTable = new Table(inputGroup, SWT.BORDER | SWT.FULL_SELECTION);
        processTable.setHeaderVisible(true);
        processTable.setLinesVisible(true);
        GridData tableGridData = new GridData(SWT.FILL, SWT.FILL, true, true);
        tableGridData.horizontalSpan = 2;
        tableGridData.heightHint = 200;
        processTable.setLayoutData(tableGridData);
        
        // Create columns for process table
        TableColumn tcProcess = new TableColumn(processTable, SWT.NONE);
        tcProcess.setText("Process");
        tcProcess.setWidth(100);
        
        TableColumn tcArrival = new TableColumn(processTable, SWT.NONE);
        tcArrival.setText("Arrival Time");
        tcArrival.setWidth(100);
        
        TableColumn tcBurst = new TableColumn(processTable, SWT.NONE);
        tcBurst.setText("Burst Time");
        tcBurst.setWidth(100);
        
        TableColumn tcPriority = new TableColumn(processTable, SWT.NONE);
        tcPriority.setText("Priority");
        tcPriority.setWidth(100);
        
        // Run simulation button
        Button btnRun = new Button(inputGroup, SWT.PUSH);
        btnRun.setText("Run Simulation");
        btnRun.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 2, 1));
        
        // Right side - Output area
        Group outputGroup = new Group(topSection, SWT.NONE);
        outputGroup.setText("Simulation Results");
        outputGroup.setLayout(new GridLayout(1, false));
        outputGroup.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
        
        // Results table
        resultsTable = new Table(outputGroup, SWT.BORDER | SWT.FULL_SELECTION);
        resultsTable.setHeaderVisible(true);
        resultsTable.setLinesVisible(true);
        GridData resultsTableGridData = new GridData(SWT.FILL, SWT.FILL, true, true);
        resultsTable.setLayoutData(resultsTableGridData);
        
        // Create columns for results table
        TableColumn tcResultProcess = new TableColumn(resultsTable, SWT.NONE);
        tcResultProcess.setText("Process");
        tcResultProcess.setWidth(80);
        
        TableColumn tcWaitingTime = new TableColumn(resultsTable, SWT.NONE);
        tcWaitingTime.setText("Waiting Time");
        tcWaitingTime.setWidth(100);
        
        TableColumn tcTurnaroundTime = new TableColumn(resultsTable, SWT.NONE);
        tcTurnaroundTime.setText("Turnaround Time");
        tcTurnaroundTime.setWidth(120);
        
        TableColumn tcResponseTime = new TableColumn(resultsTable, SWT.NONE);
        tcResponseTime.setText("Response Time");
        tcResponseTime.setWidth(120);
        
        TableColumn tcCompletionTime = new TableColumn(resultsTable, SWT.NONE);
        tcCompletionTime.setText("Completion Time");
        tcCompletionTime.setWidth(120);
        
        // Results text area for summary information
        resultsText = new Text(outputGroup, SWT.MULTI | SWT.BORDER | SWT.WRAP | SWT.V_SCROLL);
        GridData textGridData = new GridData(SWT.FILL, SWT.FILL, true, true);
        textGridData.heightHint = 100;
        resultsText.setLayoutData(textGridData);
        
        // Buttons to clear and exit
        Button btnClear = new Button(outputGroup, SWT.PUSH);
        btnClear.setText("Clear Results");
        btnClear.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
        
        Button btnExit = new Button(outputGroup, SWT.PUSH);
        btnExit.setText("Exit");
        btnExit.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
        
        // Bottom section - Gantt chart
        Group ganttGroup = new Group(shell, SWT.NONE);
        ganttGroup.setText("Gantt Chart");
        ganttGroup.setLayout(new GridLayout(1, false));
        GridData ganttGroupData = new GridData(SWT.FILL, SWT.FILL, true, true);
        ganttGroupData.heightHint = 150;
        ganttGroup.setLayoutData(ganttGroupData);
        
        // Gantt chart canvas
        ganttChart = new Canvas(ganttGroup, SWT.BORDER);
        ganttChart.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
        ganttChart.addPaintListener(e -> drawGanttChart(e.gc));
        
        // Event handlers
        btnGenerateTable.addSelectionListener(new SelectionAdapter() {
            @Override
            public void widgetSelected(SelectionEvent e) {
                generateProcessTable();
            }
        });
        
        btnRun.addSelectionListener(new SelectionAdapter() {
            @Override
            public void widgetSelected(SelectionEvent e) {
                runSimulation();
            }
        });
        
        btnClear.addSelectionListener(new SelectionAdapter() {
            @Override
            public void widgetSelected(SelectionEvent e) {
                clearResults();
            }
        });
        
        btnExit.addSelectionListener(new SelectionAdapter() {
            @Override
            public void widgetSelected(SelectionEvent e) {
                // Dispose of all colors used in Gantt chart
                for (GanttChartItem item : ganttItems) {
                    if (item.color != null && !item.color.isDisposed()) {
                        item.color.dispose();
                    }
                }
                shell.dispose();
            }
        });
        
        algorithmCombo.addSelectionListener(new SelectionAdapter() {
            @Override
            public void widgetSelected(SelectionEvent e) {
                // Enable/disable priority column based on algorithm selection
                boolean isPriority = algorithmCombo.getText().equals("Priority") || 
                                     algorithmCombo.getText().equals("Multilevel Queue");
                tcPriority.setWidth(isPriority ? 100 : 0);
                
                // Enable/disable quantum spinner based on algorithm selection
                boolean needsQuantum = algorithmCombo.getText().equals("Round Robin") || 
                                      algorithmCombo.getText().equals("Multilevel Queue");
                quantumSpinner.setEnabled(needsQuantum);
            }
        });
        
        // Initialize the UI
        generateProcessTable();
        quantumSpinner.setEnabled(false);
        tcPriority.setWidth(0); // Hide priority column initially
    }
    
    /**
     * Generate the process table based on the number of processes
     */
    private void generateProcessTable() {
        processTable.removeAll();
        processes.clear();
        
        int processCount = processCountSpinner.getSelection();
        
        for (int i = 0; i < processCount; i++) {
            TableItem item = new TableItem(processTable, SWT.NONE);
            item.setText(0, "P" + (i + 1));
            item.setText(1, "0"); // Default arrival time
            item.setText(2, "5"); // Default burst time
            item.setText(3, "0"); // Default priority
            
            // Create a process object with default values
            Process p = new Process(i + 1, 0, 5);
            processes.add(p);
        }
        
        // Make cells editable on double-click
        for (int i = 0; i < processTable.getItemCount(); i++) {
            makeCellsEditable(processTable, i);
        }
    }
    
    /**
     * Make table cells editable with safe modify listeners
     */
    private void makeCellsEditable(Table table, int row) {
        TableItem item = table.getItem(row);
        final int itemIndex = row;
        
        // Make arrival time editable
        TableEditor editorArrival = new TableEditor(table);
        Text textArrival = new Text(table, SWT.NONE);
        textArrival.setText(item.getText(1));
        textArrival.addModifyListener(e -> {
            // Check if the table, item, and text field are still valid
            if (!table.isDisposed() && itemIndex < table.getItemCount()) {
                TableItem currentItem = table.getItem(itemIndex);
                if (!currentItem.isDisposed() && !textArrival.isDisposed()) {
                    currentItem.setText(1, textArrival.getText());
                }
            }
        });
        editorArrival.grabHorizontal = true;
        editorArrival.setEditor(textArrival, item, 1);
        
        // Make burst time editable
        TableEditor editorBurst = new TableEditor(table);
        Text textBurst = new Text(table, SWT.NONE);
        textBurst.setText(item.getText(2));
        textBurst.addModifyListener(e -> {
            // Check if the table, item, and text field are still valid
            if (!table.isDisposed() && itemIndex < table.getItemCount()) {
                TableItem currentItem = table.getItem(itemIndex);
                if (!currentItem.isDisposed() && !textBurst.isDisposed()) {
                    currentItem.setText(2, textBurst.getText());
                }
            }
        });
        editorBurst.grabHorizontal = true;
        editorBurst.setEditor(textBurst, item, 2);
        
        // Make priority editable
        TableEditor editorPriority = new TableEditor(table);
        Text textPriority = new Text(table, SWT.NONE);
        textPriority.setText(item.getText(3));
        textPriority.addModifyListener(e -> {
            // Check if the table, item, and text field are still valid
            if (!table.isDisposed() && itemIndex < table.getItemCount()) {
                TableItem currentItem = table.getItem(itemIndex);
                if (!currentItem.isDisposed() && !textPriority.isDisposed()) {
                    currentItem.setText(3, textPriority.getText());
                }
            }
        });
        editorPriority.grabHorizontal = true;
        editorPriority.setEditor(textPriority, item, 3);
        
        textArrival.addDisposeListener(e -> {
            if (editorArrival != null) {
                editorArrival.dispose();
            }
        });

        textBurst.addDisposeListener(e -> {
            if (editorBurst != null) {
                editorBurst.dispose();
            }
        });

        textPriority.addDisposeListener(e -> {
            if (editorPriority != null) {
                editorPriority.dispose();
            }
        });
    }
    
    /**
     * Run the selected CPU scheduling algorithm
     */
    private void runSimulation() {
        // Update process objects from the table
        updateProcessesFromTable();
        
        // Clear previous results
        resultsTable.removeAll();
        resultsText.setText("");
        ganttItems.clear();
        
        // Convert list to array
        Process[] processArray = processes.toArray(new Process[0]);
        int processCount = processArray.length;
        
        // Run selected algorithm
        String algorithm = algorithmCombo.getText();
        String resultsSummary = "";
        
        try {
            switch (algorithm) {
                case "FCFS":
                    resultsSummary = cpu.fcfs(processArray, processCount);
                    collectGanttData(processArray);
                    break;
                case "SJF":
                    resultsSummary = cpu.sjf(processArray, processCount);
                    collectGanttData(processArray);
                    break;
                case "Round Robin":
                    int quantum = quantumSpinner.getSelection();
                    resultsSummary = cpu.roundRobin(processArray, processCount, quantum);
                    collectGanttDataRR(processArray, quantum);
                    break;
                case "Priority":
                    resultsSummary = cpu.priorityScheduling(processArray, processCount);
                    collectGanttData(processArray);
                    break;
                case "Multilevel Queue":
                    int mlqQuantum = quantumSpinner.getSelection();
                    resultsSummary = runMultilevelQueue(processArray, processCount, mlqQuantum);
                    break;
            }
            
            // Display results in the results table
            displayResults(processArray);
            
            // Display summary in the text area
            resultsText.setText(resultsSummary);
            
            // Redraw the Gantt chart
            ganttChart.redraw();
            
        } catch (Exception e) {
            resultsText.setText("Error during simulation: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Run multilevel queue scheduling algorithm
     */
    private String runMultilevelQueue(Process[] processArray, int n, int quantum) {
        // Create a copy of the process array to avoid modifying the original
        Process[] processCopy = new Process[n];
        for (int i = 0; i < n; i++) {
            processCopy[i] = new Process(processArray[i].ID, processArray[i].arrival_time, processArray[i].burst_time);
            processCopy[i].priority = processArray[i].priority;
        }
        
        // Run multilevel queue scheduling
        String result = cpu.multilevelQueueScheduling(processCopy, n, quantum);
        
        // Copy results back to original array for displaying in GUI
        for (int i = 0; i < n; i++) {
            for (Process p : processCopy) {
                if (p.ID == processArray[i].ID) {
                    processArray[i].waiting_time = p.waiting_time;
                    processArray[i].turnaround_time = p.turnaround_time;
                    processArray[i].response_time = p.response_time;
                    processArray[i].completion_time = p.completion_time;
                    break;
                }
            }
        }
        
        // For MLQ, we need to build a specialized Gantt chart data
        // This is a simplification - in a real implementation, 
        // you would track the actual execution sequence
        int currentTime = 0;
        
        // First, create data for Queue 1 (higher priority, Round Robin)
        List<Process> queue1 = new ArrayList<>();
        for (Process p : processCopy) {
            if (p.priority < 5) {
                queue1.add(p);
            }
        }
        
        if (!queue1.isEmpty()) {
            // Simulate Round Robin for Queue 1
            Process[] q1Array = queue1.toArray(new Process[0]);
            collectGanttDataRR(q1Array, quantum);
            
            // Get the max completion time from Queue 1
            for (Process p : q1Array) {
                if (p.completion_time > currentTime) {
                    currentTime = p.completion_time;
                }
            }
        }
        
        // Then, create data for Queue 2 (lower priority, FCFS)
        List<Process> queue2 = new ArrayList<>();
        for (Process p : processCopy) {
            if (p.priority >= 5) {
                // Adjust arrival time to start after Queue 1 completes
                p.arrival_time = Math.max(p.arrival_time, currentTime);
                queue2.add(p);
            }
        }
        
        if (!queue2.isEmpty()) {
            Process[] q2Array = queue2.toArray(new Process[0]);
            collectGanttData(q2Array);
        }
        
        return result;
    }
    
    /**
     * Collect data for Gantt chart (for non-RR algorithms)
     */
    private void collectGanttData(Process[] processArray) {
        // Sort processes by completion time
        Map<Integer, Process> processMap = new HashMap<>();
        for (Process p : processArray) {
            processMap.put(p.ID, p);
        }
        
        // For a basic implementation, we'll just use completion times to estimate the Gantt chart
        // In a real implementation, we'd need to track the exact execution sequence
        int currentTime = 0;
        for (Process p : processArray) {
            int startTime = Math.max(currentTime, p.arrival_time);
            int endTime = p.completion_time;
            
            if (startTime < endTime) {
                ganttItems.add(new GanttChartItem(p.ID, startTime, endTime));
                currentTime = endTime;
            }
        }
    }
    
    /**
     * Collect data for Gantt chart for Round Robin algorithm
     * This is a simplified version - in a real implementation, 
     * we would track the actual execution sequence
     */
    private void collectGanttDataRR(Process[] processArray, int quantum) {
        // This is a simplification - in a real implementation,
        // you would track the actual execution sequence
        // For this example, we'll simulate the RR algorithm to generate the chart
        
        // Create a copy of processes to simulate execution
        List<Process> readyQueue = new ArrayList<>();
        for (Process p : processArray) {
            Process copy = new Process(p.ID, p.arrival_time, p.burst_time);
            copy.remaining_time = p.burst_time;
            readyQueue.add(copy);
        }
        
        // Sort by arrival time
        readyQueue.sort((p1, p2) -> p1.arrival_time - p2.arrival_time);
        
        int currentTime = 0;
        List<Process> executionQueue = new ArrayList<>();
        
        // Initial queue population
        for (Process p : readyQueue) {
            if (p.arrival_time <= currentTime) {
                executionQueue.add(p);
            }
        }
        readyQueue.removeAll(executionQueue);
        
        while (!executionQueue.isEmpty() || !readyQueue.isEmpty()) {
            if (executionQueue.isEmpty()) {
                // Jump to next arrival
                currentTime = readyQueue.get(0).arrival_time;
                while (!readyQueue.isEmpty() && readyQueue.get(0).arrival_time <= currentTime) {
                    executionQueue.add(readyQueue.remove(0));
                }
                continue;
            }
            
            Process current = executionQueue.remove(0);
            int startTime = currentTime;
            int execTime = Math.min(quantum, current.remaining_time);
            
            currentTime += execTime;
            current.remaining_time -= execTime;
            
            // Add to Gantt chart
            ganttItems.add(new GanttChartItem(current.ID, startTime, currentTime));
            
            // Check for new arrivals
            List<Process> newArrivals = new ArrayList<>();
            for (Process p : readyQueue) {
                if (p.arrival_time <= currentTime) {
                    newArrivals.add(p);
                }
            }
            readyQueue.removeAll(newArrivals);
            executionQueue.addAll(newArrivals);
            
            // If current process still has remaining time, add it back to the queue
            if (current.remaining_time > 0) {
                executionQueue.add(current);
            }
        }
    }
    
    /**
     * Update process objects from the table data
     */
    private void updateProcessesFromTable() {
        processes.clear();
        
        for (int i = 0; i < processTable.getItemCount(); i++) {
            TableItem item = processTable.getItem(i);
            int id = i + 1;
            int arrivalTime = Integer.parseInt(item.getText(1));
            int burstTime = Integer.parseInt(item.getText(2));
            int priority = Integer.parseInt(item.getText(3));
            
            Process p = new Process(id, arrivalTime, burstTime);
            p.priority = priority;
            processes.add(p);
        }
    }
    
    /**
     * Display the simulation results in the results table
     */
    private void displayResults(Process[] processArray) {
        resultsTable.removeAll();
        
        for (Process p : processArray) {
            TableItem item = new TableItem(resultsTable, SWT.NONE);
            item.setText(0, "P" + p.ID);
            item.setText(1, String.valueOf(p.waiting_time));
            item.setText(2, String.valueOf(p.turnaround_time));
            item.setText(3, String.valueOf(p.response_time));
            item.setText(4, String.valueOf(p.completion_time));
        }
    }
    
    /**
     * Draw the Gantt chart
     */
    private void drawGanttChart(GC gc) {
        if (ganttItems.isEmpty()) return;
        
        Rectangle bounds = ganttChart.getBounds();
        int chartHeight = bounds.height - 50;  // Leave space for labels
        int chartY = 20;  // Top margin
        
        // Find the maximum end time to scale the chart
        int maxTime = 0;
        for (GanttChartItem item : ganttItems) {
            if (item.endTime > maxTime) maxTime = item.endTime;
        }
        
        // Scale factor
        double timeScale = (double)(bounds.width - 60) / maxTime;
        
        // Draw time axis
        gc.setForeground(Display.getCurrent().getSystemColor(SWT.COLOR_BLACK));
        gc.drawLine(30, chartY + chartHeight, 30 + (int)(maxTime * timeScale), chartY + chartHeight);
        
        // Draw time markers
        int timeStep = Math.max(1, maxTime / 20);  // Avoid too many markers
        for (int t = 0; t <= maxTime; t += timeStep) {
            int x = 30 + (int)(t * timeScale);
            gc.drawLine(x, chartY + chartHeight, x, chartY + chartHeight + 5);
            gc.drawText(String.valueOf(t), x - 5, chartY + chartHeight + 7);
        }
        
        // Draw process bars
        int barHeight = 30;
        Map<Integer, Integer> processYMap = new HashMap<>();
        int currentY = chartY;
        
        for (GanttChartItem item : ganttItems) {
            // Get or assign Y position for this process
            if (!processYMap.containsKey(item.processId)) {
                processYMap.put(item.processId, currentY);
                currentY += barHeight + 5;
            }
            
            int y = processYMap.get(item.processId);
            int x1 = 30 + (int)(item.startTime * timeScale);
            int x2 = 30 + (int)(item.endTime * timeScale);
            
            // Draw the bar
            gc.setBackground(item.color);
            gc.fillRectangle(x1, y, x2 - x1, barHeight);
            gc.setForeground(Display.getCurrent().getSystemColor(SWT.COLOR_BLACK));
            gc.drawRectangle(x1, y, x2 - x1, barHeight);
            
            // Draw the process ID in the middle of the bar
            String pid = "P" + item.processId;
            Point textSize = gc.textExtent(pid);
            int textX = x1 + (x2 - x1) / 2 - textSize.x / 2;
            int textY = y + barHeight / 2 - textSize.y / 2;
            gc.drawText(pid, textX, textY);
            
            // Draw start and end times
            gc.drawText(String.valueOf(item.startTime), x1 - 5, y + barHeight);
            gc.drawText(String.valueOf(item.endTime), x2 - 5, y + barHeight);
        }
        
        // Draw process labels on the left
        for (Map.Entry<Integer, Integer> entry : processYMap.entrySet()) {
            gc.drawText("P" + entry.getKey(), 5, entry.getValue() + barHeight/2 - 7);
        }
    }
    
    /**
     * Clear all results
     */
    private void clearResults() {
        resultsTable.removeAll();
        resultsText.setText("");
        
        // Dispose of all colors used in Gantt chart
        for (GanttChartItem item : ganttItems) {
            if (item.color != null) {
                try {
                    item.color.dispose();
                } catch (Exception e) {
                    // Ignore if already disposed
                }
            }
        }
        
        ganttItems.clear();
        ganttChart.redraw();
    }
}


package com.healthnet;

import com.healthnet.m1.*;
import com.healthnet.m2.*;
import com.healthnet.m3.*;
import com.healthnet.m4.*;
import com.healthnet.m5.*;
import com.healthnet.m6.*;
import com.healthnet.model.*;
import com.healthnet.db.DBConnection;
import com.healthnet.db.PatientDAO;
import com.healthnet.db.MedicalRecordDAO;

import java.util.*;

public class ConsoleApp {
    private static Scanner scanner = new Scanner(System.in);

    // M1
    private static BST bst = new BST();
    private static AVLTree avl = new AVLTree();

    // M2
    private static BTree bTree = new BTree();
    private static BPlusTree bPlusTree = new BPlusTree();
    private static SegmentTree segmentTree;
    private static FenwickTree fenwickTree;
    private static int[] vitalsData = {98, 99, 101, 102, 97, 100, 104, 99};

    // M3
    private static DepartmentGraph deptGraph = new DepartmentGraph();

    // M4
    private static RoutingGraph routingGraph = new RoutingGraph();
    private static List<TopologicalSort.Task> tasks = new ArrayList<>();

    // M5 & M6 Data
    private static int[] unsortedIds = {105, 101, 109, 103, 102, 107, 104, 108, 106};
    private static List<ResourceAllocator.Activity> activities = new ArrayList<>();
    private static List<ResourceAllocator.KnapsackItem> equipment = new ArrayList<>();

    public static void main(String[] args) {
        initData();
        boolean running = true;
        while (running) {
            System.out.println("\n\033[34m====================================================\033[0m");
            System.out.println("\033[36m      HealthNet - Terminal Management System\033[0m");
            System.out.println("\033[34m====================================================\033[0m");
            System.out.println("1. Module 1: Patient Records (BST & AVL)");
            System.out.println("2. Module 2: High-Volume Indexes & Vitals (B/B+, Range)");
            System.out.println("3. Module 3: Hospital Departments (Graph, BFS/DFS/MST)");
            System.out.println("4. Module 4: Ambulance Routing & Scheduling (Shortest Paths)");
            System.out.println("5. Module 5: Sort Patient Records (Merge, Quick, Heap)");
            System.out.println("6. Module 6: String Matching & DP (KMP, LCS, Allocation)");
            System.out.println("0. Exit");
            System.out.print("\033[33mSelect an option:\033[0m ");

            int choice = readInt();
            switch (choice) {
                case 1: module1Menu(); break;
                case 2: module2Menu(); break;
                case 3: module3Menu(); break;
                case 4: module4Menu(); break;
                case 5: module5Menu(); break;
                case 6: module6Menu(); break;
                case 0: running = false; System.out.println("Exiting HealthNet..."); DBConnection.close(); break;
                default: System.out.println("\033[31mInvalid choice.\033[0m");
            }
        }
    }

    private static void initData() {
        // M1 Data - now backed by PostgreSQL (ps_db)
        PatientDAO.createTableIfNotExists();
        MedicalRecordDAO.createTableIfNotExists();

        List<Patient> dbPatients = PatientDAO.findAll();
        if (dbPatients.isEmpty()) {
            // First run: seed the database, then it persists across runs
            PatientDAO.insert(new Patient(50, "John Doe", 30, "Emergency", "2023-10-01"));
            PatientDAO.insert(new Patient(30, "Alice Smith", 25, "Urgent", "2023-10-02"));
            PatientDAO.insert(new Patient(70, "Bob Johnson", 40, "Normal", "2023-10-03"));
            MedicalRecordDAO.insert(new MedicalRecord(1, 50, "DiagnosisA", "TreatmentA", 100.0, "2023-10-01"));
            MedicalRecordDAO.insert(new MedicalRecord(2, 30, "DiagnosisB", "TreatmentB", 150.0, "2023-10-02"));
            MedicalRecordDAO.insert(new MedicalRecord(3, 70, "DiagnosisC", "TreatmentC", 200.0, "2023-10-03"));
            dbPatients = PatientDAO.findAll();
        }
        for (Patient p : dbPatients) bst.insert(p);
        for (MedicalRecord r : MedicalRecordDAO.findAll()) avl.insert(r);

        // M2 Data
        bTree.insert(100, "Rec100"); bTree.insert(200, "Rec200"); bTree.insert(50, "Rec50");
        bPlusTree.insert(100, "RecordA"); bPlusTree.insert(200, "RecordB");
        segmentTree = new SegmentTree(vitalsData);
        fenwickTree = new FenwickTree(vitalsData);

        // M3 Data
        deptGraph.addNode(1, "Emergency");
        deptGraph.addNode(2, "ICU");
        deptGraph.addNode(3, "Radiology");
        deptGraph.addNode(4, "Surgery");
        deptGraph.addEdge(1, 2, 5.0, true);
        deptGraph.addEdge(1, 3, 2.0, true);
        deptGraph.addEdge(2, 4, 1.0, true);

        // M4 Data
        routingGraph.addNode(1, "Hospital A");
        routingGraph.addNode(2, "Clinic B");
        routingGraph.addNode(3, "Incident C");
        routingGraph.addEdge(1, 2, 10.0);
        routingGraph.addEdge(2, 3, 15.0);
        routingGraph.addEdge(1, 3, 30.0);

        tasks.add(new TopologicalSort.Task("Triage", new ArrayList<>()));
        tasks.add(new TopologicalSort.Task("X-Ray", Arrays.asList("Triage")));
        tasks.add(new TopologicalSort.Task("Surgery", Arrays.asList("X-Ray")));

        // M6 Data
        activities.add(new ResourceAllocator.Activity("DocA", 9, 11));
        activities.add(new ResourceAllocator.Activity("DocB", 10, 12));
        activities.add(new ResourceAllocator.Activity("DocC", 11, 13));

        equipment.add(new ResourceAllocator.KnapsackItem("Ventilator", 10, 100));
        equipment.add(new ResourceAllocator.KnapsackItem("Defibrillator", 5, 80));
        equipment.add(new ResourceAllocator.KnapsackItem("ECG", 7, 90));
    }

    private static void module1Menu() {
        System.out.println("\n--- Module 1: Trees ---");
        System.out.println("1. Print BST");
        System.out.println("2. Print AVL Tree");
        System.out.println("3. Insert Patient");
        int choice = readInt();
        if (choice == 1) {
            bst.printTree();
        } else if (choice == 2) {
            avl.printTree();
        } else if (choice == 3) {
            System.out.print("Enter ID: "); int id = readInt();
            System.out.print("Enter Name: "); String name = scanner.nextLine();
            System.out.print("Enter Dept (Condition): "); String dept = scanner.nextLine();
            bst.insert(new Patient(id, name, 30, dept, "2023-10-05"));
            avl.insert(new MedicalRecord(id + 100, id, "New Diagnosis", "New Treatment", 50.0, "2023-10-05"));
            PatientDAO.insert(new Patient(id, name, 30, dept, "2023-10-05"));
            MedicalRecordDAO.insert(new MedicalRecord(id + 100, id, "New Diagnosis", "New Treatment", 50.0, "2023-10-05"));
            System.out.println("\033[32mPatient inserted (and saved to ps_db).\033[0m");
        }
    }

    private static void module2Menu() {
        System.out.println("\n--- Module 2: High-Volume Indexes ---");
        System.out.println("1. Print B-Tree");
        System.out.println("2. Print B+ Tree");
        System.out.println("3. Print Segment Tree (Vitals)");
        System.out.println("4. Print Fenwick Tree (Vitals)");
        int choice = readInt();
        if (choice == 1) bTree.printTree();
        else if (choice == 2) bPlusTree.printTree();
        else if (choice == 3) segmentTree.printTree();
        else if (choice == 4) fenwickTree.printTree();
    }

    private static void module3Menu() {
        System.out.println("\n--- Module 3: Graphs ---");
        System.out.println("1. Print Department Graph");
        System.out.println("2. Run BFS");
        System.out.println("3. Run DFS");
        System.out.println("4. Run MST (Prim)");
        int choice = readInt();
        if (choice == 1) deptGraph.printGraph();
        else if (choice == 2) {
            System.out.print("Start Node ID (e.g. 1): ");
            int start = readInt();
            System.out.print("End Node ID (e.g. 4): ");
            int end = readInt();
            System.out.println(BFS.findShortestPath(deptGraph, start, end));
        }
        else if (choice == 3) {
            System.out.print("Start Node ID (e.g. 1): ");
            int start = readInt();
            System.out.println(DFS.getDfsTraversal(deptGraph, start));
        }
        else if (choice == 4) {
            List<DepartmentGraph.Edge> mst = MST.computeMST(deptGraph);
            System.out.println("\033[32mMST Edges:\033[0m");
            for (DepartmentGraph.Edge e : mst) {
                System.out.println(e.from + " --(" + e.weight + ")-- " + e.to);
            }
        }
    }

    private static void module4Menu() {
        System.out.println("\n--- Module 4: Routing & Scheduling ---");
        System.out.println("1. Print Routing Graph");
        System.out.println("2. Shortest Path (Dijkstra)");
        System.out.println("3. Shortest Path (Bellman-Ford)");
        System.out.println("4. All-Pairs (Floyd-Warshall)");
        System.out.println("5. Task Scheduling (Topological Sort)");
        int choice = readInt();
        if (choice == 1) routingGraph.printGraph();
        else if (choice == 2) {
            System.out.print("Start ID: "); int s = readInt();
            System.out.print("End ID: "); int e = readInt();
            Dijkstra.findShortestPath(routingGraph, s, e).printResult(routingGraph);
        }
        else if (choice == 3) {
            System.out.print("Start ID: "); int s = readInt();
            System.out.print("End ID: "); int e = readInt();
            BellmanFord.findShortestPath(routingGraph, s, e).printResult(routingGraph);
        }
        else if (choice == 4) {
            FloydWarshall.computeAllPairsShortestPath(routingGraph).printResult();
        }
        else if (choice == 5) {
            TopologicalSort.schedule(tasks).printResult();
        }
    }

    private static void module5Menu() {
        System.out.println("\n--- Module 5: Sorting Patient Records ---");
        System.out.println("1. Visual Merge Sort");
        System.out.println("2. Visual Quick Sort");
        System.out.println("3. Visual Heap Sort");
        int choice = readInt();
        List<int[]> steps = null;
        if (choice == 1) steps = SortingAlgorithms.getMergeSortSteps(unsortedIds);
        else if (choice == 2) steps = SortingAlgorithms.getQuickSortSteps(unsortedIds);
        else if (choice == 3) steps = SortingAlgorithms.getHeapSortSteps(unsortedIds);
        
        if (steps != null) {
            for (int i = 0; i < steps.size(); i++) {
                System.out.println("Step " + i + ": " + Arrays.toString(steps.get(i)));
            }
        }
    }

    private static void module6Menu() {
        System.out.println("\n--- Module 6: Advanced Resource Allocation ---");
        System.out.println("1. Activity Selection (Greedy Doctor Scheduling)");
        System.out.println("2. Fractional Knapsack (Medical Supplies)");
        System.out.println("3. 0/1 Knapsack (Budgeting)");
        System.out.println("4. Longest Common Subsequence (DNA/Symptoms)");
        int choice = readInt();
        if (choice == 1) {
            List<ResourceAllocator.Activity> selected = ResourceAllocator.activitySelection(activities);
            System.out.println("\033[32mSelected Activities:\033[0m");
            for (ResourceAllocator.Activity a : selected) {
                System.out.println("  " + a.name + " (" + a.start + " - " + a.end + ")");
            }
        } else if (choice == 2) {
            ResourceAllocator.FractionalResult res = ResourceAllocator.fractionalKnapsack(equipment, 15);
            System.out.println("\033[32mFractional Knapsack (Cap 15):\033[0m");
            System.out.println("Total Value: " + res.totalValue);
            for (ResourceAllocator.FractionalResult.AllocatedItem item : res.items) {
                System.out.println("  " + item.name + " - Fraction: " + item.fraction);
            }
        } else if (choice == 3) {
            ResourceAllocator.ZeroOneResult res = ResourceAllocator.zeroOneKnapsack(equipment, 15);
            System.out.println("\033[32m0/1 Knapsack (Cap 15):\033[0m");
            System.out.println("Total Value: " + res.totalValue);
            for (ResourceAllocator.KnapsackItem item : res.selectedItems) {
                System.out.println("  " + item.name);
            }
        } else if (choice == 4) {
            System.out.print("String 1: "); String s1 = scanner.nextLine();
            System.out.print("String 2: "); String s2 = scanner.nextLine();
            ResourceAllocator.LcsResult res = ResourceAllocator.longestCommonSubsequence(s1, s2);
            System.out.println("LCS: " + res.sequence + " (Length: " + res.length + ")");
        }
    }

    private static int readInt() {
        try {
            int val = scanner.nextInt();
            scanner.nextLine(); // consume newline
            return val;
        } catch (InputMismatchException e) {
            scanner.nextLine(); // clear invalid input
            return -1;
        }
    }
}

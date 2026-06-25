package com.healthnet.m5;

import com.healthnet.model.Patient;
import java.util.ArrayList;
import java.util.List;

public class SortingAlgorithms {

    // --- Object Sorting Implementations ---

    // 1. Merge Sort: Sort patient records by admission date (stable sort)
    public static void mergeSortPatients(List<Patient> patients) {
        if (patients.size() < 2) return;
        List<Patient> left = new ArrayList<>(patients.subList(0, patients.size() / 2));
        List<Patient> right = new ArrayList<>(patients.subList(patients.size() / 2, patients.size()));

        mergeSortPatients(left);
        mergeSortPatients(right);
        mergePatients(patients, left, right);
    }

    private static void mergePatients(List<Patient> list, List<Patient> left, List<Patient> right) {
        int i = 0, j = 0, k = 0;
        while (i < left.size() && j < right.size()) {
            // Compare admission dates (lexicographically, as they are yyyy-mm-dd format)
            if (left.get(i).getAdmissionDate().compareTo(right.get(j).getAdmissionDate()) <= 0) {
                list.set(k++, left.get(i++));
            } else {
                list.set(k++, right.get(j++));
            }
        }
        while (i < left.size()) list.set(k++, left.get(i++));
        while (j < right.size()) list.set(k++, right.get(j++));
    }

    // 2. Quick Sort: Rank patients by severity priority (1 = High, 10 = Low)
    // We will rank patients by severity descending (highest priority first).
    // Let's assume patients have a priority value derived from their condition:
    // "Emergency" = 1 (highest), "Urgent" = 2, "Normal" = 3. We sort normal numerical values.
    public static void quickSortPatients(List<Patient> patients, int low, int high) {
        if (low < high) {
            int pi = partitionPatients(patients, low, high);
            quickSortPatients(patients, low, pi - 1);
            quickSortPatients(patients, pi + 1, high);
        }
    }

    private static int partitionPatients(List<Patient> patients, int low, int high) {
        Patient pivot = patients.get(high);
        int pivotVal = getSeverityVal(pivot.getCondition());
        int i = (low - 1);
        for (int j = low; j < high; j++) {
            int currVal = getSeverityVal(patients.get(j).getCondition());
            // Sort in ascending order of severity value (which means Emergency(1) first, Urgent(2) second, Normal(3) third)
            if (currVal <= pivotVal) {
                i++;
                Patient temp = patients.get(i);
                patients.set(i, patients.get(j));
                patients.set(j, temp);
            }
        }
        Patient temp = patients.get(i + 1);
        patients.set(i + 1, patients.get(high));
        patients.set(high, temp);
        return i + 1;
    }

    private static int getSeverityVal(String condition) {
        if (condition == null) return 3;
        String c = condition.toLowerCase();
        if (c.contains("emergency") || c.contains("critical") || c.contains("icu")) return 1;
        if (c.contains("urgent") || c.contains("moderate") || c.contains("injury")) return 2;
        return 3; // normal
    }

    // 3. Heap Sort for Emergency Queue Management
    public static class EmergencyQueue {
        private List<Patient> heap = new ArrayList<>();

        public void insert(Patient patient) {
            heap.add(patient);
            heapifyUp(heap.size() - 1);
        }

        public Patient extractMin() {
            if (heap.isEmpty()) return null;
            Patient root = heap.get(0);
            Patient last = heap.remove(heap.size() - 1);
            if (!heap.isEmpty()) {
                heap.set(0, last);
                heapifyDown(0);
            }
            return root;
        }

        public boolean isEmpty() {
            return heap.isEmpty();
        }

        public List<Patient> getHeap() {
            return heap;
        }

        private void heapifyUp(int index) {
            while (index > 0) {
                int parent = (index - 1) / 2;
                if (getSeverityVal(heap.get(index).getCondition()) < getSeverityVal(heap.get(parent).getCondition())) {
                    swap(index, parent);
                    index = parent;
                } else {
                    break;
                }
            }
        }

        private void heapifyDown(int index) {
            int size = heap.size();
            while (index < size) {
                int left = 2 * index + 1;
                int right = 2 * index + 2;
                int smallest = index;

                if (left < size && getSeverityVal(heap.get(left).getCondition()) < getSeverityVal(heap.get(smallest).getCondition())) {
                    smallest = left;
                }
                if (right < size && getSeverityVal(heap.get(right).getCondition()) < getSeverityVal(heap.get(smallest).getCondition())) {
                    smallest = right;
                }

                if (smallest != index) {
                    swap(index, smallest);
                    index = smallest;
                } else {
                    break;
                }
            }
        }

        private void swap(int i, int j) {
            Patient temp = heap.get(i);
            heap.set(i, heap.get(j));
            heap.set(j, temp);
        }
    }

    // 4. Radix Sort for sorting 6-digit Medical Record Numbers
    public static void radixSort(int[] arr) {
        int max = getMaximum(arr);
        for (int exp = 1; max / exp > 0; exp *= 10) {
            countingSortByDigit(arr, exp);
        }
    }

    private static int getMaximum(int[] arr) {
        int max = arr[0];
        for (int i = 1; i < arr.length; i++) {
            if (arr[i] > max) max = arr[i];
        }
        return max;
    }

    private static void countingSortByDigit(int[] arr, int exp) {
        int n = arr.length;
        int[] output = new int[n];
        int[] count = new int[10];

        for (int i = 0; i < n; i++) {
            count[(arr[i] / exp) % 10]++;
        }

        for (int i = 1; i < 10; i++) {
            count[i] += count[i - 1];
        }

        for (int i = n - 1; i >= 0; i--) {
            output[count[(arr[i] / exp) % 10] - 1] = arr[i];
            count[(arr[i] / exp) % 10]--;
        }

        for (int i = 0; i < n; i++) {
            arr[i] = output[i];
        }
    }

    // --- State Logger Implementations for UI Visualizers ---
    // Returns steps containing snapshots of arrays as they are sorted.

    public static List<int[]> getMergeSortSteps(int[] array) {
        List<int[]> steps = new ArrayList<>();
        int[] arrCopy = array.clone();
        steps.add(arrCopy.clone());
        mergeSortAndLog(arrCopy, 0, arrCopy.length - 1, steps);
        return steps;
    }

    private static void mergeSortAndLog(int[] arr, int l, int r, List<int[]> steps) {
        if (l < r) {
            int m = l + (r - l) / 2;
            mergeSortAndLog(arr, l, m, steps);
            mergeSortAndLog(arr, m + 1, r, steps);
            mergeAndLog(arr, l, m, r);
            steps.add(arr.clone());
        }
    }

    private static void mergeAndLog(int[] arr, int l, int m, int r) {
        int n1 = m - l + 1;
        int n2 = r - m;
        int[] L = new int[n1];
        int[] R = new int[n2];
        System.arraycopy(arr, l, L, 0, n1);
        System.arraycopy(arr, m + 1, R, 0, n2);

        int i = 0, j = 0, k = l;
        while (i < n1 && j < n2) {
            if (L[i] <= R[j]) {
                arr[k++] = L[i++];
            } else {
                arr[k++] = R[j++];
            }
        }
        while (i < n1) arr[k++] = L[i++];
        while (j < n2) arr[k++] = R[j++];
    }

    public static List<int[]> getQuickSortSteps(int[] array) {
        List<int[]> steps = new ArrayList<>();
        int[] arrCopy = array.clone();
        steps.add(arrCopy.clone());
        quickSortAndLog(arrCopy, 0, arrCopy.length - 1, steps);
        return steps;
    }

    private static void quickSortAndLog(int[] arr, int low, int high, List<int[]> steps) {
        if (low < high) {
            int pi = partitionAndLog(arr, low, high, steps);
            quickSortAndLog(arr, low, pi - 1, steps);
            quickSortAndLog(arr, pi + 1, high, steps);
        }
    }

    private static int partitionAndLog(int[] arr, int low, int high, List<int[]> steps) {
        int pivot = arr[high];
        int i = (low - 1);
        for (int j = low; j < high; j++) {
            if (arr[j] < pivot) {
                i++;
                int temp = arr[i];
                arr[i] = arr[j];
                arr[j] = temp;
                steps.add(arr.clone());
            }
        }
        int temp = arr[i + 1];
        arr[i + 1] = arr[high];
        arr[high] = temp;
        steps.add(arr.clone());
        return i + 1;
    }

    public static List<int[]> getHeapSortSteps(int[] array) {
        List<int[]> steps = new ArrayList<>();
        int[] arr = array.clone();
        steps.add(arr.clone());
        int n = arr.length;

        for (int i = n / 2 - 1; i >= 0; i--) {
            heapifyAndLog(arr, n, i, steps);
        }

        for (int i = n - 1; i > 0; i--) {
            int temp = arr[0];
            arr[0] = arr[i];
            arr[i] = temp;
            steps.add(arr.clone());
            heapifyAndLog(arr, i, 0, steps);
        }
        return steps;
    }

    private static void heapifyAndLog(int[] arr, int n, int i, List<int[]> steps) {
        int largest = i;
        int l = 2 * i + 1;
        int r = 2 * i + 2;

        if (l < n && arr[l] > arr[largest]) largest = l;
        if (r < n && arr[r] > arr[largest]) largest = r;

        if (largest != i) {
            int swap = arr[i];
            arr[i] = arr[largest];
            arr[largest] = swap;
            steps.add(arr.clone());
            heapifyAndLog(arr, n, largest, steps);
        }
    }

    public static List<int[]> getRadixSortSteps(int[] array) {
        List<int[]> steps = new ArrayList<>();
        int[] arr = array.clone();
        steps.add(arr.clone());
        int max = getMaximum(arr);
        for (int exp = 1; max / exp > 0; exp *= 10) {
            countingSortByDigitAndLog(arr, exp, steps);
        }
        return steps;
    }

    private static void countingSortByDigitAndLog(int[] arr, int exp, List<int[]> steps) {
        int n = arr.length;
        int[] output = new int[n];
        int[] count = new int[10];

        for (int i = 0; i < n; i++) {
            count[(arr[i] / exp) % 10]++;
        }
        for (int i = 1; i < 10; i++) {
            count[i] += count[i - 1];
        }
        for (int i = n - 1; i >= 0; i--) {
            output[count[(arr[i] / exp) % 10] - 1] = arr[i];
            count[(arr[i] / exp) % 10]--;
        }
        for (int i = 0; i < n; i++) {
            arr[i] = output[i];
            steps.add(arr.clone());
        }
    }
}

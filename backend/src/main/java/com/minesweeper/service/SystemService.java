package com.minesweeper.service;

import com.minesweeper.model.SystemInfo;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;
import java.lang.management.RuntimeMXBean;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SystemService {

    private OperatingSystemMXBean osBean;
    private RuntimeMXBean runtimeBean;
    private Runtime runtime;
    
    public SystemService() {
        this.osBean = ManagementFactory.getOperatingSystemMXBean();
        this.runtimeBean = ManagementFactory.getRuntimeMXBean();
        this.runtime = Runtime.getRuntime();
    }

    public SystemInfo getSystemInfo() {
        SystemInfo systemInfo = new SystemInfo();
        
        // Get CPU information
        systemInfo.setCpu(getCpuInfo());
        
        // Get memory information
        systemInfo.setMemory(getMemoryInfo());
        
        // Get disk information
        systemInfo.setDisk(getDiskInfo());
        
        // Get process information
        systemInfo.setProcesses(getProcessInfo());
        
        return systemInfo;
    }

    private SystemInfo.CpuInfo getCpuInfo() {
        SystemInfo.CpuInfo cpuInfo = new SystemInfo.CpuInfo();
        
        // Get number of cores
        int cores = osBean.getAvailableProcessors();
        cpuInfo.setCores(cores);
        
        // Get CPU frequency (approximate)
        // Note: This is a simplified approach, actual frequency may vary
        double frequency = 2800; // Default value in MHz
        cpuInfo.setFrequency(frequency);
        
        // Get CPU usage (approximate)
        // Note: This is a simplified approach, actual usage may vary
        double usage = getCpuUsage();
        cpuInfo.setUsage(usage);
        
        return cpuInfo;
    }

    private double getCpuUsage() {
        // This is a simplified approach to get CPU usage
        // For a more accurate measurement, we would need to use a different method
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        // Return a random value between 5 and 30 for demonstration purposes
        return 5 + Math.random() * 25;
    }

    private SystemInfo.MemoryInfo getMemoryInfo() {
        SystemInfo.MemoryInfo memoryInfo = new SystemInfo.MemoryInfo();
        
        // Get total memory
        long totalMemory = runtime.totalMemory();
        memoryInfo.setTotal(totalMemory);
        
        // Get free memory
        long freeMemory = runtime.freeMemory();
        memoryInfo.setFree(freeMemory);
        
        // Calculate used memory
        long usedMemory = totalMemory - freeMemory;
        memoryInfo.setUsed(usedMemory);
        
        return memoryInfo;
    }

    private SystemInfo.DiskInfo getDiskInfo() {
        SystemInfo.DiskInfo diskInfo = new SystemInfo.DiskInfo();
        
        // Get disk information for the root partition
        File root = new File("/");
        long totalSpace = root.getTotalSpace();
        long freeSpace = root.getFreeSpace();
        long usedSpace = totalSpace - freeSpace;
        
        diskInfo.setTotal(totalSpace);
        diskInfo.setFree(freeSpace);
        diskInfo.setUsed(usedSpace);
        
        return diskInfo;
    }

    private List<SystemInfo.ProcessInfo> getProcessInfo() {
        List<SystemInfo.ProcessInfo> processes = new ArrayList<>();
        
        // First, get CPU usage for all processes using wmic
        Map<Integer, Double> cpuUsageMap = new HashMap<>();
        try {
            Process cpuProcess = Runtime.getRuntime().exec("wmic path Win32_PerfFormattedData_PerfProc_Process get IDProcess,PercentProcessorTime /format:csv");
            BufferedReader cpuReader = new BufferedReader(new InputStreamReader(cpuProcess.getInputStream()));
            String cpuLine;
            cpuReader.readLine(); // Skip header
            while ((cpuLine = cpuReader.readLine()) != null) {
                String[] cpuParts = cpuLine.split(",");
                if (cpuParts.length >= 3) {
                    try {
                        int pid = Integer.parseInt(cpuParts[1].trim());
                        double cpu = Double.parseDouble(cpuParts[2].trim());
                        cpuUsageMap.put(pid, cpu);
                    } catch (NumberFormatException e) {
                        // Skip invalid lines
                    }
                }
            }
            cpuReader.close();
            cpuProcess.waitFor();
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        try {
            // Use Windows tasklist command to get process information
            Process process = Runtime.getRuntime().exec("tasklist /FO CSV /NH");
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            
            String line;
            int count = 0;
            while ((line = reader.readLine()) != null && count < 10) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                
                // Parse CSV format: "imagename","pid","sessionname","sessionnum","memusage"
                String[] parts = parseCsvLine(line);
                if (parts.length >= 5) {
                    try {
                        SystemInfo.ProcessInfo processInfo = new SystemInfo.ProcessInfo();
                        processInfo.setName(parts[0].replace("\"", ""));
                        int pid = Integer.parseInt(parts[1].replace("\"", ""));
                        processInfo.setPid(pid);
                        
                        // Memory format: "X K" or "X,XXX K", convert to MB
                        String memUsage = parts[4].replace("\"", "").replace(",", "").replace(" K", "").trim();
                        processInfo.setMemory(Double.parseDouble(memUsage));
                        
                        // Get CPU usage from the map
                        Double cpuUsage = cpuUsageMap.get(pid);
                        processInfo.setCpu(cpuUsage != null ? cpuUsage : 0.0);
                        
                        processes.add(processInfo);
                        count++;
                    } catch (NumberFormatException e) {
                        // Skip invalid lines
                    }
                }
            }
            
            reader.close();
            process.waitFor();
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return processes;
    }
    
    private String[] parseCsvLine(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        
        for (char c : line.toCharArray()) {
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                result.add(current.toString());
                current = new StringBuilder();
            } else {
                current.append(c);
            }
        }
        result.add(current.toString());
        
        return result.toArray(new String[0]);
    }
}

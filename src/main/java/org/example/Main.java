package org.example;

import org.example.graph.io.GraphGenerator;

/**
 * Single entry point for the project. Usage:
 *  - no args: runs SchedulerApp on default data/tasks.json
 *  - "run <path>": runs SchedulerApp on the provided file
 *  - "batch": runs BatchRunner to process all files under data/
 *  - "generate": runs GraphGenerator to create example datasets under data/
 *  - "all": runs generate then batch
 *  - "help": prints this message
 */
public class Main {
    public static void main(String[] args) throws Exception {
        if (args == null || args.length == 0) {
            System.out.println("No args provided — running SchedulerApp on data/tasks.json");
            SchedulerApp.main(new String[]{"data/tasks.json"});
            return;
        }
        String cmd = args[0].toLowerCase();
        switch (cmd) {
            case "help":
            case "-h":
            case "--help":
                printUsage();
                break;
            case "batch":
                System.out.println("Running BatchRunner over data/ ...");
                BatchRunner.main(new String[]{});
                break;
            case "generate":
                System.out.println("Generating datasets under data/ ...");
                GraphGenerator.main(new String[]{});
                break;
            case "all":
                System.out.println("Generate datasets then run batch processing...");
                GraphGenerator.main(new String[]{});
                BatchRunner.main(new String[]{});
                break;
            case "run":
                if (args.length < 2) {
                    System.out.println("Usage: Main run <path-to-json>");
                } else {
                    String path = args[1];
                    System.out.println("Running SchedulerApp on: " + path);
                    SchedulerApp.main(new String[]{path});
                }
                break;
            default:
                // If first arg looks like a file path (ends with .json) treat as run <file>
                if (cmd.endsWith(".json") || args.length == 1) {
                    String path = args[0];
                    System.out.println("Assuming file path provided, running SchedulerApp on: " + path);
                    SchedulerApp.main(new String[]{path});
                } else {
                    System.out.println("Unknown command: " + args[0]);
                    printUsage();
                }
        }
    }

    private static void printUsage() {
        System.out.println("Usage:");
        System.out.println("  Main                 -> run default dataset data/tasks.json");
        System.out.println("  Main run <path>      -> run SchedulerApp on given JSON dataset");
        System.out.println("  Main batch           -> process all JSON files under data/ and write metrics_results.csv");
        System.out.println("  Main generate        -> generate example datasets under data/");
        System.out.println("  Main all             -> generate datasets, then run batch");
        System.out.println("  Main help            -> print this help");
    }
}
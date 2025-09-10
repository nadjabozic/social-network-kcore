import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Scanner;

import edu.uci.ics.jung.graph.Graph;
import edu.uci.ics.jung.graph.UndirectedSparseGraph;

import java.io.FileNotFoundException;

public class Main {
    public static void main(String[] args) {

        String graphsFolder = "graphs/";
        String metricsFolder = "metrike/";
        String tempFolder = "tempCentralities/";

        new File(metricsFolder).mkdirs();
        new File(tempFolder).mkdirs();

        List<Graph<String, Integer>> realGraphs = loadGraphsFromFolder(graphsFolder);

        Graph<String, Integer> smallGraph = createSmallTestGraph();

        Graph<String, String> erGraph = convertGraphToStringVertex(new ErdosRenyiGen(200, 0.02).getGraph());
        Graph<String, String> baGraph = convertGraphToStringVertex(new BarabasiAlbertModel(300, 10, 0.01, 5).getGraph());
        Graph<String, String> cpGraph = convertGraphToStringVertex(new CorePeripheryModel(200, 10, 0.05, 0.2).getGraph());

        System.out.println("Pokrećem analizu...");

        int idx = 1;
        for (Graph<String, Integer> g : realGraphs) {
            runAnalysisSafe(g, metricsFolder, tempFolder, "realGraph_" + idx);
            idx++;
        }

        runAnalysisSafe(smallGraph, metricsFolder, tempFolder, "smallGraph");

        runAnalysisSafe(erGraph, metricsFolder, tempFolder, "erdosRenyi");
        runAnalysisSafe(baGraph, metricsFolder, tempFolder, "barabasiAlbert");
        runAnalysisSafe(cpGraph, metricsFolder, tempFolder, "corePeriphery");

        cleanupTemp(tempFolder);

        System.out.println("Gotovo! Rezultati su u folderu " + metricsFolder);
    }

    private static <V, E> void runAnalysisSafe(Graph<V, E> g, String metricsFolder, String tempFolder, String name) {
        try {
        	long startTime = System.currentTimeMillis();
            runAnalysis(g, metricsFolder, tempFolder, name);
            long endTime = System.currentTimeMillis();
            System.out.println("Analiza " + name + " završena u " + (endTime - startTime) + " ms");
        } catch (Exception e) {
            System.out.println("Greška pri analizi grafa: " + name);
            e.printStackTrace();
        }
    }

    private static <V, E> void runAnalysis(Graph<V, E> g, String metricsFolder, String tempFolder, String name) {
        System.out.println("Analiziram: " + name);
        System.out.println("Broj čvorova: " + g.getVertexCount() + ", broj veza: " + g.getEdgeCount());

        Map<V, Integer> shellIndex = BatageljZaversnik.kCoreDecomp(g);

        Metrike.computeAndExportCentralities(g, shellIndex,
                metricsFolder + "centralities_" + name + ".csv");

        MacroscopicCharacteristics.computeKCoreCharacteristics(g,
                metricsFolder + "macros_" + name + ".csv");
    }

    private static Graph<String, Integer> createSmallTestGraph() {
        Graph<String, Integer> g = new UndirectedSparseGraph<>();
        g.addEdge(1, "1", "2");
        g.addEdge(2, "2", "3");
        g.addEdge(3, "3", "4");
        g.addEdge(4, "4", "5");
        g.addEdge(5, "2", "5");
        g.addEdge(6, "3", "6");
        g.addEdge(7, "6", "7");
        g.addEdge(8, "6", "8");
        g.addEdge(9, "7", "9");
        return g;
    }

    private static List<Graph<String, Integer>> loadGraphsFromFolder(String folderPath) {
        List<Graph<String, Integer>> graphs = new ArrayList<>();
        File folder = new File(folderPath);
        if (!folder.exists()) {
            System.out.println("Folder " + folderPath + " ne postoji.");
            return graphs;
        }

        for (File file : Objects.requireNonNull(folder.listFiles())) {
            if (file.getName().endsWith(".csv") || file.getName().endsWith(".txt")) {
                Graph<String, Integer> g = loadGraphFromFile(file);
                if (g != null) {
                    graphs.add(g);
                    System.out.println("Učitan graf: " + file.getName() + " | Čvorovi: " + g.getVertexCount() + ", Veze: " + g.getEdgeCount());
                }
            }
        }
        return graphs;
    }

    private static Graph<String, Integer> loadGraphFromFile(File file) {
        Graph<String, Integer> g = new UndirectedSparseGraph<>();
        try (Scanner scanner = new Scanner(file)) {
            int edgeId = 1;
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty() || line.startsWith("#")) continue;

                String[] parts = line.split("[,\\s]+");
                if (parts.length >= 2) {
                    g.addEdge(edgeId++, parts[0], parts[1]);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Fajl nije pronađen: " + file.getName());
            e.printStackTrace();
            return null;
        } catch (Exception e) {
            System.out.println("Greška pri čitanju fajla: " + file.getName());
            e.printStackTrace();
            return null;
        }
        return g;
    }

    private static void cleanupTemp(String tempFolder) {
        File folder = new File(tempFolder);
        if (folder.exists() && folder.isDirectory()) {
            for (File file : Objects.requireNonNull(folder.listFiles())) {
                file.delete();
            }
            folder.delete();
        }
        System.out.println("Obrisani privremeni fajlovi iz " + tempFolder);
    }

    private static <V, E> Graph<String, String> convertGraphToStringVertex(Graph<Integer, E> g) {
        Graph<String, String> newGraph = new UndirectedSparseGraph<>();
        for (Integer v : g.getVertices()) {
            newGraph.addVertex(String.valueOf(v));
        }
        for (E e : g.getEdges()) {
            Integer src = g.getEndpoints(e).getFirst();
            Integer tgt = g.getEndpoints(e).getSecond();
            newGraph.addEdge(e.toString(), String.valueOf(src), String.valueOf(tgt));
        }
        return newGraph;
    }
}
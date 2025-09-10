import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;

import edu.uci.ics.jung.algorithms.metrics.Metrics;
import edu.uci.ics.jung.algorithms.shortestpath.DistanceStatistics;
import edu.uci.ics.jung.algorithms.shortestpath.UnweightedShortestPath;
import edu.uci.ics.jung.graph.Graph;
import edu.uci.ics.jung.graph.UndirectedSparseGraph;

public class MacroscopicCharacteristics {
	
	public static class MacroscopicStats {
		private int k;
		private int numNodes;
		private int numEdges;
		private double density;
		private int numConnectedComponents;
		private double percentNodesInLargestCC;
		private double percentEdgesInLargestCC;
		private double smallWorldCoeff;
		private double diameter;
		private double averageClusteringCoeff;
		
		public MacroscopicStats(int k, int numNodes, int numEdges, double density, int numConnectedComponents,
				double percentNodesInLargestCC, double percentEdgesInLargestCC, double smallWorldCoeff,
				double diameter, double averageClusteringCoeff) {
			this.k = k;
			this.numNodes = numNodes;
			this.numEdges = numEdges;
			this.density = density;
			this.numConnectedComponents = numConnectedComponents;
			this.percentNodesInLargestCC = percentNodesInLargestCC;
			this.percentEdgesInLargestCC = percentEdgesInLargestCC;
			this.smallWorldCoeff = smallWorldCoeff;
			this.diameter = diameter;
			this.averageClusteringCoeff = averageClusteringCoeff;
		}
		
		public int getK() {
			return k;
		}
		
		public int getNumNodes() {
			return numNodes;
		}
		
		public int getNumEdges() {
			return numEdges;
		}
		
		public double getDensity() {
			return density;
		}
		
		public int getNumConnectedComponents() {
			return numConnectedComponents;
		}
		
		public double getPercentNodesInLargestCC() {
			return percentNodesInLargestCC;
		}
		
		public double getPercentEdgesInLargestCC() {
			return percentEdgesInLargestCC;
		}
		
		public double getSmallWorldCoeff() {
			return smallWorldCoeff;
		}
		
		public double getDiameter() {
			return diameter;
		}
		
		public double getAverageClusteringCoeff() {
			return averageClusteringCoeff;
		}
	}
	
	public static <V, E> void computeKCoreCharacteristics(Graph<V, E> graph, String outputFile) {
	    List<MacroscopicStats> characteristics = new ArrayList<>();
	    int batchSize = 1;
	    File tempDir = new File("temp_mc/");

	    for (int k = 1; k <= graph.getVertexCount(); k++) {
	        Graph<V, E> kCoreSubgraph = BatageljZaversnik.getCoreGraph(graph, k);
	        if (kCoreSubgraph.getVertexCount() == 0) {
	            break;
	        }

	        MacroscopicStats stats = computeCharacteristicsForCore(kCoreSubgraph, k);
	        characteristics.add(stats);

	        if (characteristics.size() >= batchSize) {
	            exportMacroscopicStatsToCSV(characteristics, "temp_mc/macroscopic_stats_batch_" + k + ".csv");
	            characteristics.clear();
	        }

	    }

	    if (!characteristics.isEmpty()) {
	        exportMacroscopicStatsToCSV(characteristics, "temp_mc/macroscopic_stats_batch_" + graph.getVertexCount() + ".csv");
	    }
	    
	    mergeCSVFiles("temp_mc", outputFile);
	    
	    for (File file : Objects.requireNonNull(tempDir.listFiles())) {
			file.delete();
		}
		tempDir.delete();

	}

	private static <V, E> MacroscopicStats computeCharacteristicsForCore(Graph<V, E> coreSubgraph, int k) {
	    int numNodes = coreSubgraph.getVertexCount();
	    int numEdges = coreSubgraph.getEdgeCount();
	    double density = (double) numEdges / (numNodes * (numNodes - 1) / 2);

	    int numConnectedComponents = calculateNumConnectedComponents(coreSubgraph);
	    Graph<V, E> largestConnectedComponent = calculateLargestConnectedComponent(coreSubgraph);
	    int largestCCNodes = largestConnectedComponent.getVertexCount();
	    int largestCCEdges = largestConnectedComponent.getEdgeCount();
	    double percentNodesInLargestCC = (double) largestCCNodes / numNodes;
	    double percentEdgesInLargestCC = (double) largestCCEdges / numEdges;
	    double smallWorldCoeff = calculateSmallWorldCoefficient(largestConnectedComponent);

	    double diameter;
	    if (largestCCNodes > 2000) { 
	        diameter = approximateDiameter(largestConnectedComponent);
	    } else {
	        diameter = DistanceStatistics.diameter(largestConnectedComponent);
	    }

	    double averageClusteringCoeff = calculateAverageClusteringCoefficient(largestConnectedComponent);

	    return new MacroscopicStats(k, numNodes, numEdges, density, numConnectedComponents,
	            percentNodesInLargestCC, percentEdgesInLargestCC, smallWorldCoeff, diameter, averageClusteringCoeff);
	}

	private static <V, E> double approximateDiameter(Graph<V, E> graph) {
		int numLandmarks = 500;
	    List<V> vertices = new ArrayList<>(graph.getVertices());
	    Random random = new Random();

	    double maxDistance = 0;

	    for (int i = 0; i < numLandmarks; i++) {
	        V landmark = vertices.get(random.nextInt(vertices.size()));
	        UnweightedShortestPath<V, E> shortestPath = new UnweightedShortestPath<>(graph);
	        Map<V, Number> distanceMap = shortestPath.getDistanceMap(landmark);

	        for (Number distance : distanceMap.values()) {
	            if (distance.doubleValue() > maxDistance) {
	                maxDistance = distance.doubleValue();
	            }
	        }
	    }

	    return maxDistance;
	}

	private static <V, E> int calculateNumConnectedComponents(Graph<V, E> graph) {
	    ComponentsClustererBFS<V, E> cc = new ComponentsClustererBFS<>((UndirectedSparseGraph<V, E>) graph);
	    return cc.getComponents().size();
	}

	private static <V, E> Graph<V, E> calculateLargestConnectedComponent(Graph<V, E> graph) {
	    ComponentsClustererBFS<V, E> cc = new ComponentsClustererBFS<>((UndirectedSparseGraph<V, E>) graph);
	    return cc.getGiantComponent();
	}

	private static <V, E> double calculateSmallWorldCoefficient(Graph<V, E> graph) {
	    double totalPathLength = 0;
	    int n = graph.getVertexCount();

	    for (V source : graph.getVertices()) {
	        UnweightedShortestPath<V, E> shortestPath = new UnweightedShortestPath<>(graph);
	        Map<V, Number> distanceMap = shortestPath.getDistanceMap(source);

	        for (V target : distanceMap.keySet()) {
	            if (!source.equals(target)) {
	                Number distance = distanceMap.get(target);
	                if (distance != null) {
	                    totalPathLength += distance.doubleValue();
	                }
	            }
	        }
	    }

	    return totalPathLength / (n * (n - 1));
	}

	private static <V, E> double calculateAverageClusteringCoefficient(Graph<V, E> graph) {
	    Map<V, Double> clusterCoeffMap = Metrics.clusteringCoefficients(graph);
	    double totalClusteringCoeff = 0;

	    for (Double coeff : clusterCoeffMap.values()) {
	        totalClusteringCoeff += coeff;
	    }

	    return totalClusteringCoeff / graph.getVertexCount();
	}

	private static <V> void exportMacroscopicStatsToCSV(List<MacroscopicStats> stats, String fileName) {
		File file = new File(fileName);
	    File parentDir = file.getParentFile();

	    if (parentDir != null && !parentDir.exists()) {
	        parentDir.mkdirs();
	    }
		
	    try (FileWriter writer = new FileWriter(file);
	         CSVPrinter csvPrinter = new CSVPrinter(writer, CSVFormat.Builder.create()
	                .setHeader("k", "Num Nodes", "Num Edges", "Density", "Num Connected Components",
	                        "Percent Nodes in Largest CC", "Percent Edges in Largest CC", "Small World Coefficient",
	                        "Diameter", "Clustering Coefficient")
	                .build())) {

	        for (MacroscopicStats stat : stats) {
	            csvPrinter.printRecord(
	                    stat.getK(),
	                    stat.getNumNodes(),
	                    stat.getNumEdges(),
	                    stat.getDensity(),
	                    stat.getNumConnectedComponents(),
	                    stat.getPercentNodesInLargestCC(),
	                    stat.getPercentEdgesInLargestCC(),
	                    stat.getSmallWorldCoeff(),
	                    stat.getDiameter(),
	                    stat.getAverageClusteringCoeff()
	            );
	        }

	        csvPrinter.flush();
	    } catch (IOException e) {
	        e.printStackTrace();
	    }
	}
	
	private static void mergeCSVFiles(String directoryPath, String outputFileName) {
        File dir = new File(directoryPath);
        if (!dir.exists() || !dir.isDirectory()) {
            throw new IllegalArgumentException("Invalid directory path");
        }

        File[] csvFiles = dir.listFiles((dir1, name) -> name.endsWith(".csv"));
        if (csvFiles == null || csvFiles.length == 0) {
            throw new IllegalArgumentException("No CSV files found in the directory");
        }
        
        System.out.println("Merging files...");

        try (FileWriter writer = new FileWriter(outputFileName);
        		CSVPrinter csvPrinter = new CSVPrinter(writer, CSVFormat.Builder.create()
    	                .setHeader("k", "Num Nodes", "Num Edges", "Density", "Num Connected Components",
    	                        "Percent Nodes in Largest CC", "Percent Edges in Largest CC", "Small World Coefficient",
    	                        "Diameter", "Clustering Coefficient")
    	                .build())) {

            boolean isFirstFile = true;
            for (File csvFile : csvFiles) {
                try (Reader in = new FileReader(csvFile);
                     CSVParser parser = new CSVParser(in, CSVFormat.Builder.create()
                             .setHeader()
                             .setSkipHeaderRecord(!isFirstFile)
                             .build())) {

                    if (!isFirstFile) {
                        parser.getHeaderMap();
                    }
                    for (CSVRecord record : parser) {
                        csvPrinter.printRecord(record);
                    }
                    isFirstFile = false;
                }
            }
            csvPrinter.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
}

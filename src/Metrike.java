import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.math3.stat.correlation.SpearmansCorrelation;

import edu.uci.ics.jung.algorithms.scoring.BetweennessCentrality;
import edu.uci.ics.jung.algorithms.scoring.ClosenessCentrality;
import edu.uci.ics.jung.algorithms.scoring.EigenvectorCentrality;
import edu.uci.ics.jung.graph.Graph;

public class Metrike {

	public static <V, E> void computeAndExportCentralities(Graph<V, E> g, Map<V, Integer> shellIndex, String fileName) {
		String tempDirPath = "tempCentralities/";
		File tempDir = new File(tempDirPath);
		if (!tempDir.exists()) {
			tempDir.mkdirs();
		}

		int batchSize = 900; 
		List<V> vertices = new ArrayList<>(g.getVertices());
		int numBatches = (int) Math.ceil((double) vertices.size() / batchSize);

		for (int batchNum = 0; batchNum < numBatches; batchNum++) {
			int start = batchNum * batchSize;
			int end = Math.min(start + batchSize, vertices.size());
			List<V> batchVertices = vertices.subList(start, end);

			processBatch(g, shellIndex, batchVertices, tempDirPath + "batch_" + batchNum + ".csv");
		}

		try {
			computeSpearmansCorrelationAndExport(tempDirPath, fileName);
		} catch (IOException e) {
			e.printStackTrace();
		}

		for (File file : Objects.requireNonNull(tempDir.listFiles())) {
			file.delete();
		}
		tempDir.delete();
	}

	private static <V, E> void processBatch(Graph<V, E> g, Map<V, Integer> shellIndex, List<V> batchVertices,
			String tempFilePath) {
		try (FileWriter writer = new FileWriter(tempFilePath);
				BufferedWriter bw = new BufferedWriter(writer);
				PrintWriter out = new PrintWriter(bw)) {

			out.println("ID,Betweenness,Closeness,Eigenvector,Degree,ShellIndex");

			BetweennessCentrality<V, E> bc = new BetweennessCentrality<>(g);
			ClosenessCentrality<V, E> cc = new ClosenessCentrality<>(g);
			EigenvectorCentrality<V, E> ec = new EigenvectorCentrality<>(g);
			ec.acceptDisconnectedGraph(true);
			ec.evaluate();

			for (V node : batchVertices) {
				double betweenness = bc.getVertexScore(node);
				double closeness = cc.getVertexScore(node);
				double eigenvector = ec.getVertexScore(node);
				int degree = g.degree(node);
				int shellIdx = shellIndex.get(node);

				out.printf("%s,%.6f,%.6f,%.6f,%d,%d%n", node, betweenness, closeness, eigenvector, degree, shellIdx);
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	private static void computeSpearmansCorrelationAndExport(String tempDirPath, String fileName) throws IOException {
		List<String[]> allValues = new ArrayList<>();

		for (File file : Objects.requireNonNull(new File(tempDirPath).listFiles())) {
			try (BufferedReader br = new BufferedReader(new FileReader(file))) {
				br.readLine();

				String line;
				while ((line = br.readLine()) != null) {
					String[] parts = line.split(",");
					String id = parts[0];
					double betweenness = parseOrDefault(parts[1]);
                    double closeness = parseOrDefault(parts[2]);
                    double eigenvector = parseOrDefault(parts[3]);
                    double degree = parseOrDefault(parts[4]);
                    double shellIndex = parseOrDefault(parts[5]);

					allValues.add(
							new String[] {id, String.valueOf(betweenness), String.valueOf(closeness),
									String.valueOf(eigenvector), String.valueOf(degree), String.valueOf(shellIndex) });
				}
			}
		}

		double[] bcs = allValues.stream().mapToDouble(arr -> Double.parseDouble(arr[1])).toArray();
		double[] ccs = allValues.stream().mapToDouble(arr -> Double.parseDouble(arr[2])).toArray();
		double[] ecs = allValues.stream().mapToDouble(arr -> Double.parseDouble(arr[3])).toArray();
		double[] degrees = allValues.stream().mapToDouble(arr -> Double.parseDouble(arr[4])).toArray();
		double[] shellIndices = allValues.stream().mapToDouble(arr -> Double.parseDouble(arr[5])).toArray();

		SpearmansCorrelation sc = new SpearmansCorrelation();
		double scStepen = sc.correlation(shellIndices, degrees);
		double scBetweenness = sc.correlation(shellIndices, bcs);
		double scCloseness = sc.correlation(shellIndices, ccs);
		double scEigen = sc.correlation(shellIndices, ecs);

		System.out.println("Spermanova korelacija šel indeksa i stepena: " + scStepen);
		System.out.println("Spermanova korelacija šel indeksa i betwenness centralnosti: " + scBetweenness);
		System.out.println("Spermanova korelacija šel indeksa i closeness centralnosti: " + scCloseness);
		System.out.println("Spermanova korelacija šel indeksa i eigenvektor centralnosti: " + scEigen);

		try (FileWriter writer = new FileWriter(fileName);
				CSVPrinter csvPrinter = new CSVPrinter(writer, CSVFormat.Builder.create()
						.setHeader("ID", "Betweenness", "Closeness", "Eigenvector", "Degree", "Shell Index",
								"Spearman Degree", "Spearman Betweenness", "Spearman Closeness", "Spearman Eigenvector")
						.build())) {

			for (String[] values : allValues) {
				csvPrinter.printRecord(values[0], 
						Double.parseDouble(values[1]),
						Double.parseDouble(values[2]),
						Double.parseDouble(values[3]),
						Double.parseDouble(values[4]),
						Double.parseDouble(values[5]),
						scStepen, scBetweenness, scCloseness, scEigen);
			}

			csvPrinter.flush();
		}
	}
	
	private static double parseOrDefault(String value) {
		return Double.isNaN(Double.valueOf(value)) ? 0.0 : Double.valueOf(value);
    }

}

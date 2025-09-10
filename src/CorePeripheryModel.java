import java.util.Random;

import edu.uci.ics.jung.graph.Graph;
import edu.uci.ics.jung.graph.UndirectedSparseGraph;

public class CorePeripheryModel {
	
	private UndirectedSparseGraph<Integer, String> graph;

	public CorePeripheryModel(int n, int coreSize, double coreProb, double peripheryProb) {
		this.graph = new UndirectedSparseGraph<>();
		Random rand = new Random();

		for (int i = 0; i < n; i++) {
			graph.addVertex(i);
		}

		for (int i = 0; i < coreSize; i++) {
            for (int j = i + 1; j < coreSize; j++) {
                if (rand.nextDouble() < coreProb) {
                    graph.addEdge("core-edge-" + i + "-" + j, i, j);
                }
            }
        }

		for (int i = coreSize; i < n; i++) {
            for (int j = 0; j < coreSize; j++) {
                if (rand.nextDouble() < peripheryProb) {
                    graph.addEdge("periphery-edge-" + i + "-" + j, i, j);
                }
            }
        }
	}

	public UndirectedSparseGraph<Integer, String> getGraph() {
		return graph;
	}

}

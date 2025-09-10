import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import edu.uci.ics.jung.graph.UndirectedSparseGraph;

public class BarabasiAlbertModel {
	
	private UndirectedSparseGraph<Integer, String> graph;
	
	/**
     * @param n  broj čvorova u konačnom grafu
     * @param m0 broj početnih čvorova (inicijalni ER graf)
     * @param p  verovatnoća veze u ER inicijalnom grafu
     * @param m  broj veza koje novi čvor dodaje pri pridruživanju
     */
	public BarabasiAlbertModel(int n, int m0, double p, int m) {
		
		graph = new ErdosRenyiGen(m0, p).getGraph();
		
		Random r = new Random();
        for (int i = 0; i < m0; i++) {
            if (graph.degree(i) == 0) {
                int j;
                do {
                    j = r.nextInt(m0);
                } while (i == j);
                graph.addEdge(i + "-" + j, i, j);
            }
        }
		
		List<Integer> degs = new ArrayList<>();
		for(int i = 0; i < m0; i++) {
			for(int j = 0; j < graph.degree(i); j++) {
				degs.add(i);
			}
		}
		
		for(int i = m0; i < n; i++) {
			
			graph.addVertex(i);
			
			for(int j = 0; j < m; j++) {
				int old = degs.get((int) (r.nextDouble() * degs.size()));
				graph.addEdge(i + " " + old, i, old);
				degs.add(old);
			}
			
			for(int j = 0; j < m; j++) {
				degs.add(i);
			}
		}
		
	}
	
	public UndirectedSparseGraph<Integer, String> getGraph() {
		return graph;
	}

}

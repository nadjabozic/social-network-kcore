import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import edu.uci.ics.jung.graph.Graph;
import edu.uci.ics.jung.graph.UndirectedSparseGraph;
import edu.uci.ics.jung.graph.util.Pair;

public class BatageljZaversnik {
	
	public static <V, E> Map<V, Integer> kCoreDecomp(Graph<V, E> graph) {
	    Map<V, Integer> degree = new HashMap<>();
	    Map<V, Integer> cores = new HashMap<>();

	    int maxDegree = 0;
	    for (V v : graph.getVertices()) {
	        int deg = graph.degree(v);
	        degree.put(v, deg);
	        maxDegree = Math.max(maxDegree, deg);
	        cores.put(v, 0);
	    }

	    List<List<V>> bins = new ArrayList<>();
	    for (int i = 0; i <= maxDegree; i++) {
	        bins.add(new ArrayList<>());
	    }
	    for (V v : graph.getVertices()) {
	        bins.get(degree.get(v)).add(v);
	    }

	    for (int k = 0; k <= maxDegree; k++) {
	        List<V> bin = bins.get(k);
	        List<V> binCopy = new ArrayList<>(bin);
	        for (V v : binCopy) {
	            cores.put(v, k);
	            for (V u : new ArrayList<>(graph.getNeighbors(v))) {
	                if (degree.get(u) > k) {
	                    int du = degree.get(u);
	                    bins.get(du).remove(u);
	                    degree.put(u, du - 1);
	                    bins.get(du - 1).add(u);
	                }
	            }
	            degree.put(v, 0);
	        }
	    }

	    return cores;
	}

	public static <V, E> Graph<V, E> getCoreGraph(Graph<V, E> graph, int k) {
		Map<V, Integer> cores = kCoreDecomp(graph);
		Graph <V, E> res = new UndirectedSparseGraph<>();
		
		for(V node: graph.getVertices()) {
			if(cores.get(node) >= k) {
				res.addVertex(node);
			}
		}
		
		for(E link: graph.getEdges()) {
			Pair<V> pair = graph.getEndpoints(link);
			if(res.containsVertex(pair.getFirst()) && res.containsVertex(pair.getSecond())) {
				res.addEdge(link, pair);
			}
		}
		
		return res;
	}
	
	public static <V, E> Map<V, Integer> straightforward(Graph<V, E> graph) {
        Map<V, Integer> shellIndex = new HashMap<>();
        Graph<V, E> gCopy = new UndirectedSparseGraph<>();
		
		for(V node: graph.getVertices()) {
			gCopy.addVertex(node);
		}
		
		for(E link: graph.getEdges()) {
			Pair<V> endpoints = graph.getEndpoints(link);
			if(!gCopy.containsEdge(link))
				gCopy.addEdge(link, endpoints.getFirst(), endpoints.getSecond());
		}

        int k = 0;
        boolean updated;

        do {
            updated = false;
            Set<V> toRemove = new HashSet<>();

            boolean localUpdated;
            do {
                localUpdated = false;
                toRemove.clear();
                for (V v : new HashSet<>(gCopy.getVertices())) {
                    if (gCopy.degree(v) <= k) {
                        toRemove.add(v);
                    }
                }

                for (V v : toRemove) {
                    shellIndex.put(v, k);
                    gCopy.removeVertex(v);
                    updated = true;
                    localUpdated = true;
                }
            } while (localUpdated);

            k++;
        } while (updated || gCopy.getVertexCount() > 0);

        return shellIndex;
    }

}

package kz.smartcity.data;

import com.fasterxml.jackson.databind.JsonNode;
import kz.smartcity.model.Graph;
import kz.smartcity.util.JsonUtils;

import java.io.File;
import java.io.IOException;

public class GraphLoader {

    public record LoadedGraph(Graph graph, int source) {}

    public static LoadedGraph loadFromFile(String path) {
        try {
            JsonNode root = JsonUtils.readTree(new File(path));
            boolean directed = root.path("directed").asBoolean(true);
            int n = root.path("n").asInt();
            String weightModel = root.path("weight_model").asText("edge");

            Graph g = new Graph(n, directed, weightModel);
            JsonNode edges = root.path("edges");
            if (edges.isArray()) {
                for (JsonNode e : edges) {
                    int u = e.path("u").asInt();
                    int v = e.path("v").asInt();
                    int w = e.path("w").asInt(1);
                    g.addEdge(u, v, w);
                }
            }

            int source = root.path("source").asInt(0);
            return new LoadedGraph(g, source);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load graph from " + path, e);
        }
    }
}

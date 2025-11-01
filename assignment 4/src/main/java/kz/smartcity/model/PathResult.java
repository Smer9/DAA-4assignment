package kz.smartcity.model;

import java.util.List;

public class PathResult {
    private final int source;
    private final int target;
    private final int distance;
    private final List<Integer> path;

    public PathResult(int source, int target, int distance, List<Integer> path) {
        this.source = source;
        this.target = target;
        this.distance = distance;
        this.path = path;
    }

    public int getSource() {
        return source;
    }

    public int getTarget() {
        return target;
    }

    public int getDistance() {
        return distance;
    }

    public List<Integer> getPath() {
        return path;
    }
}

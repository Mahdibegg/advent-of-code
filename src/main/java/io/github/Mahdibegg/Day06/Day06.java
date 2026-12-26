package io.github.Mahdibegg.Day06;

import java.io.*;
import java.util.*;

public class Day06 {
record Point(int x, int y) {}

static Map<Integer, Set<Integer>> getMap() throws IOException {
  Map<Integer, Set<Integer>> graph = new HashMap<>();
  try (BufferedReader br = new BufferedReader(new FileReader("input6.txt"))) {
    String line;
    while ((line = br.readLine()) != null) {
      if (line.isBlank()) continue;
      String[] nodes = line.split("[,-]+\\s*");
      int src = Integer.parseInt(nodes[0]);
      for (int i = 1; i < nodes.length; i++) {
        int edge = Integer.parseInt(nodes[i]);
        graph.computeIfAbsent(src, k -> new HashSet<>()).add(edge);
        graph.computeIfAbsent(edge, k -> new HashSet<>()).add(src);
      }
    }
  }
  return graph;
}

static Map<Integer, Integer> bfsAll(Map<Integer, Set<Integer>> graph, int start) {
  Map<Integer, Integer> dist = new HashMap<>();
  Queue<Integer> queue = new ArrayDeque<>();
  dist.put(start, 0);
  queue.offer(start);

  while (!queue.isEmpty()) {
    int node = queue.poll();
    int d = dist.get(node);
    for (int next : graph.get(node)) {
      if (dist.putIfAbsent(next, d + 1) == null) {
        queue.offer(next);
      }
    }
  }
  return dist;
}

public static void main(String[] args) throws IOException {
  Map<Integer, Set<Integer>> graph = getMap();
  int n = (int) Math.sqrt(graph.size());

  List<Integer> corners = graph.keySet().stream()
      .filter(k -> graph.get(k).size() == 2)
      .toList();

  List<Map<Integer, Integer>> cornerDists = corners.stream()
      .map(c -> bfsAll(graph, c))
      .toList();
  Map<Integer, Integer> d1 = bfsAll(graph, 1);
  Map<Integer, Integer> d2 = bfsAll(graph, 2);
  Map<Integer, Integer> d3 = bfsAll(graph, 3);

  int center = graph.keySet().stream()
      .filter(id -> cornerDists.stream().map(m -> m.get(id)).distinct().count() == 1)
      .findFirst()
      .orElseThrow();
  System.out.println("Part 1: " + center);

  int minX = 0, minY = 0, topLeftCorner = -1;
  for (int x = 47 - n; x <= 47; x++) {
    for (int y = 30 - n; y <= 30; y++) {
      Point[] box = {
          new Point(x, y),
          new Point(x + n - 1, y),
          new Point(x, y + n - 1),
          new Point(x + n - 1, y + n - 1)
      };

      Set<Point> matched = new HashSet<>();
      int tlCandidate = -1;
      for (int cId : corners) {
        for (Point p : box) {
          if (Math.abs(p.x() - 47) + Math.abs(p.y() - 30) == d1.get(cId)
              && Math.abs(p.x() - 29) + Math.abs(p.y() - 59) == d2.get(cId)
              && Math.abs(p.x() - 56) + Math.abs(p.y() - 35) == d3.get(cId)) {
            matched.add(p);
            if (p.x() == x && p.y() == y) tlCandidate = cId;
            break;
          }
        }
      }
      if (matched.size() == 4 && tlCandidate != -1) {
        minX = x;
        minY = y;
        topLeftCorner = tlCandidate;
      }
    }
  }

  Map<Integer, Integer> dTopLeft = bfsAll(graph, topLeftCorner);
  for (int x = minX; x <= minX + n - 1; x++) {
    for (int y = minY; y <= minY + n - 1; y++) {
      if (Math.abs(x - 47) + Math.abs(y - 30) == d1.get(2026)
          && Math.abs(x - 29) + Math.abs(y - 59) == d2.get(2026)
          && Math.abs(x - 56) + Math.abs(y - 35) == d3.get(2026)
          && Math.abs(x - minX) + Math.abs(y - minY) == dTopLeft.get(2026)) {
        System.out.println("Part 2: " + x + "," + y);
      }
    }
  }
}
}

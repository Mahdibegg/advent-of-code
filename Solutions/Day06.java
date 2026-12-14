import java.sql.Array;

HashMap<Integer, Set<Integer>> getMap() throws IOException {
  HashMap<Integer, Set<Integer>> graph = new HashMap<>();
  BufferedReader br = new BufferedReader(new FileReader("input6.txt"));
  String line;
  while ((line = br.readLine()) != null) {
    if (line.isBlank()) continue;

    String[] nodes = line.split("[,-]+\\s*");
    assert (nodes[0] != null);
    int src = Integer.parseInt(nodes[0]);
    for (int i = 1; i < nodes.length; i++) {
      int edge = Integer.parseInt(nodes[i]);
      graph.computeIfAbsent(src, k -> new HashSet<>()).add(edge);
      graph.computeIfAbsent(edge, k -> new HashSet<>()).add(src);
    }
  }
  return graph;
}

int bfs(HashMap<Integer, Set<Integer>> graph, int start, int target) {
  if (start == target) return 0;

  Map<Integer, Integer> dist = new HashMap<>();
  Queue<Integer> queue = new ArrayDeque<>();

  dist.put(start, 0);
  queue.offer(start);

  while (!queue.isEmpty()) {
    int node = queue.poll();
    int currentDist = dist.get(node);

    for (int edge : graph.get(node)) {
      if (!dist.containsKey(edge)) {
        if (edge == target) {
          return currentDist + 1;
        }
        dist.put(edge, currentDist + 1);
        queue.offer(edge);
      }
    }
  }

  return -1;
}

boolean bfsAllFourCornersHasEqualDist(
    HashMap<Integer, Set<Integer>> graph,
    ArrayList<Integer> corners,
    int target
) {
  int[] results = new int[4];
  for (int i = 0; i < 4; i++) {
    results[i] = bfs(graph, corners.get(i), target);
  }
  return Arrays.stream(results).distinct().count() == 1;
}

void main() throws IOException {
  HashMap<Integer, Set<Integer>> graph = getMap();

  ArrayList<Integer> corners = graph
      .keySet()
      .stream()
      .filter(key -> graph.get(key).size() == 2)
      .collect(Collectors.toCollection(ArrayList::new));

  assert (corners.size() == 4);

  for (Integer key : graph.keySet()) {
    if (bfsAllFourCornersHasEqualDist(
        graph,
        corners,
        key
    )) {
      System.out.println("ID at center of grid: " + key);
      return;
    }
  }
}
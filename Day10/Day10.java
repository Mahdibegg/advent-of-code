import java.io.*;
import java.util.*;

public class Main {
  static final int INF = 1_000_000_000;

  static long solveRegion(String[] g) {
    int h = g.length;
    List<int[]> robots = new ArrayList<>();
    List<int[]> shelters = new ArrayList<>();
    for (int r = 0; r < h; r++) {
      for (int c = 0; c < g[r].length(); c++) {
        char ch = g[r].charAt(c);
        if (ch == '@') robots.add(new int[]{r, c});
        else if (ch == 'S') shelters.add(new int[]{r, c});
      }
    }
    int n = robots.size(), m = shelters.size();
    if (n > m) throw new IllegalStateException("More robots than shelters");

    int[][] cost = new int[n][m];
    for (int i = 0; i < n; i++) {
      int[][] dist = bfs(g, robots.get(i));
      for (int j = 0; j < m; j++) {
        int[] s = shelters.get(j);
        int d = dist[s[0]][s[1]];
        cost[i][j] = d < 0 ? INF : d;
      }
    }
    long result = hungarian(cost, n, m);
    if (result >= INF) throw new IllegalStateException("Region has no valid assignment");
    return result;
  }

  static int[][] bfs(String[] g, int[] start) {
    int h = g.length;
    int[][] dist = new int[h][];
    for (int r = 0; r < h; r++) {
      dist[r] = new int[g[r].length()];
      Arrays.fill(dist[r], -1);
    }
    ArrayDeque<int[]> q = new ArrayDeque<>();
    dist[start[0]][start[1]] = 0;
    q.add(start);
    int[] dr = {-1, 1, 0, 0}, dc = {0, 0, -1, 1};
    while (!q.isEmpty()) {
      int[] cur = q.poll();
      for (int k = 0; k < 4; k++) {
        int nr = cur[0] + dr[k], nc = cur[1] + dc[k];
        if (nr < 0 || nr >= h || nc < 0 || nc >= g[nr].length()) continue;
        if (g[nr].charAt(nc) == '#' || dist[nr][nc] != -1) continue;
        dist[nr][nc] = dist[cur[0]][cur[1]] + 1;
        q.add(new int[]{nr, nc});
      }
    }
    return dist;
  }

  static long hungarian(int[][] a, int n, int m) {
    long[] u = new long[n + 1], v = new long[m + 1];
    int[] p = new int[m + 1], way = new int[m + 1];
    for (int i = 1; i <= n; i++) {
      p[0] = i;
      int j0 = 0;
      long[] minv = new long[m + 1];
      boolean[] used = new boolean[m + 1];
      Arrays.fill(minv, Long.MAX_VALUE);
      do {
        used[j0] = true;
        int i0 = p[j0], j1 = 0;
        long delta = Long.MAX_VALUE;
        for (int j = 1; j <= m; j++) {
          if (used[j]) continue;
          long cur = a[i0 - 1][j - 1] - u[i0] - v[j];
          if (cur < minv[j]) { minv[j] = cur; way[j] = j0; }
          if (minv[j] < delta) { delta = minv[j]; j1 = j; }
        }
        for (int j = 0; j <= m; j++) {
          if (used[j]) { u[p[j]] += delta; v[j] -= delta; }
          else minv[j] -= delta;
        }
        j0 = j1;
      } while (p[j0] != 0);
      do {
        int j1 = way[j0];
        p[j0] = p[j1];
        j0 = j1;
      } while (j0 != 0);
    }
    long total = 0;
    for (int j = 1; j <= m; j++) if (p[j] != 0) total += a[p[j] - 1][j - 1];
    return total;
  }

  public static void main(String[] args) throws IOException {
    String file = args.length > 0 ? args[0] : "input10.txt";

    List<List<String>> regions = new ArrayList<>();
    List<String> cur = new ArrayList<>();
    try (BufferedReader br = new BufferedReader(new FileReader(file))) {
      String line;
      while ((line = br.readLine()) != null) {
        if (line.isBlank()) {
          if (!cur.isEmpty()) {
            regions.add(cur);
            cur = new ArrayList<>();
          }
        } else {
          cur.add(line);
        }
      }
      if (!cur.isEmpty()) regions.add(cur);
    }

    long product = 1;
    for (List<String> region : regions) {
      long cost = solveRegion(region.toArray(new String[0]));
      System.out.println("Region cost: " + cost);
      product *= cost;
    }
    System.out.println("Part 1: " + product);
  }
}
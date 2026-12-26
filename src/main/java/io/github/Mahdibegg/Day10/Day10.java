package io.github.Mahdibegg.Day10;

import java.io.*;
import java.util.*;

public class Day10 {
  static final int INF = 1_000_000_000;

  public static void main(String[] args) throws IOException {
    String file = "src/main/resources/input10.txt";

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
    long product2 = 1;
    for (List<String> region : regions) {
      String[] grid = region.toArray(new String[0]);
      long cost = solveRegion(grid);
      long cost2 = solveBroadcast(grid);
      System.out.println("Region cost: " + cost + ", broadcast: " + cost2);
      product *= cost;
      product2 *= cost2;
    }
    System.out.println("Part 1: " + product);
    System.out.println("Part 2: " + product2);
  }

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

  static boolean CHAIN = true;

  static long solveBroadcast(String[] g) {
    int h = g.length, w = 0;
    for (String row : g) w = Math.max(w, row.length());

    int[] idOf = new int[h * w];
    Arrays.fill(idOf, -1);
    int m = 0;
    for (int r = 0; r < h; r++)
      for (int c = 0; c < g[r].length(); c++)
        if (g[r].charAt(c) != '#') idOf[r * w + c] = m++;

    boolean[] shelter = new boolean[m];
    List<Integer> start = new ArrayList<>();
    int[][] nxt = new int[4][m];
    int[] dr = {-1, 1, 0, 0}, dc = {0, 0, -1, 1};
    for (int r = 0; r < h; r++) {
      for (int c = 0; c < g[r].length(); c++) {
        int id = idOf[r * w + c];
        if (id < 0) continue;
        char ch = g[r].charAt(c);
        if (ch == 'S') shelter[id] = true;
        if (ch == '@') start.add(id);
        for (int k = 0; k < 4; k++) {
          int nr = r + dr[k], nc = c + dc[k];
          boolean ok = nr >= 0 && nr < h && nc >= 0 && nc < g[nr].length();
          nxt[k][id] = ok ? idOf[nr * w + nc] : -1;
        }
      }
    }

    int n = start.size();
    int bits = 1;
    while ((1 << bits) < m) bits++;
    int per = 63 / bits;
    int W = (n + per - 1) / per;
    int stride = W + 1;
    long mask = (1L << bits) - 1;

    int[] init = new int[n];
    for (int i = 0; i < n; i++) init[i] = start.get(i);
    Arrays.sort(init);

    final int UNREACH = 1 << 20;
    int[] hd = new int[m];
    Arrays.fill(hd, UNREACH);
    ArrayDeque<Integer> bq = new ArrayDeque<>();
    for (int c = 0; c < m; c++) if (shelter[c]) { hd[c] = 0; bq.add(c); }
    while (!bq.isEmpty()) {
      int c = bq.poll();
      for (int k = 0; k < 4; k++) {
        int t = nxt[k][c];
        if (t >= 0 && hd[t] == UNREACH) { hd[t] = hd[c] + 1; bq.add(t); }
      }
    }

    StateSet closed = new StateSet(W);
    int[] cur = new int[n], pos = new int[n], next = new int[n];
    long[] st = new long[W], key = new long[W];

    int h0 = 0;
    for (int i = 0; i < n; i++) h0 = Math.max(h0, hd[init[i]]);
    if (h0 >= UNREACH) throw new IllegalStateException("Broadcast: no solution");
    long[][] bk = new long[h0 + 1][];
    int[] bs = new int[h0 + 1];
    bk[h0] = new long[stride * 1024];
    pack(init, bits, per, key);
    System.arraycopy(key, 0, bk[h0], 0, W);
    bk[h0][W] = 0;
    bs[h0] = stride;

    for (int f = h0; f < bk.length; f++) {
      if (bk[f] == null) continue;
      for (int idx = 0; idx < bs[f]; idx += stride) {
        System.arraycopy(bk[f], idx, st, 0, W);
        int g0 = (int) bk[f][idx + W];
        if (!closed.add(st)) continue;

        int hh = 0;
        for (int i = 0; i < n; i++) {
          cur[i] = (int) ((st[i / per] >>> ((i % per) * bits)) & mask);
          hh = Math.max(hh, hd[cur[i]]);
        }
        if (hh == 0) return g0;

        for (int k = 0; k < 4; k++) {
          int[] tgt = nxt[k];
          System.arraycopy(cur, 0, pos, 0, n);
          boolean desc = (k == 1 || k == 3);
          for (int j = 0; j < n; j++) {
            int i = desc ? n - 1 - j : j;
            int t = tgt[cur[i]];
            if (t < 0) continue;
            int[] occ = CHAIN ? pos : cur;
            boolean blocked = false;
            for (int q = 0; q < n; q++) if (occ[q] == t) { blocked = true; break; }
            if (!blocked) pos[i] = t;
          }
          System.arraycopy(pos, 0, next, 0, n);
          int nh = 0;
          for (int x = 0; x < n; x++) nh = Math.max(nh, hd[next[x]]);
          if (nh >= UNREACH) continue;
          for (int x = 1; x < n; x++) {
            int v = next[x], y = x - 1;
            while (y >= 0 && next[y] > v) { next[y + 1] = next[y]; y--; }
            next[y + 1] = v;
          }
          pack(next, bits, per, key);
          int nf = g0 + 1 + nh;
          if (nf >= bk.length) {
            bk = Arrays.copyOf(bk, nf + 1);
            bs = Arrays.copyOf(bs, nf + 1);
          }
          if (bk[nf] == null) bk[nf] = new long[stride * 1024];
          if (bs[nf] + stride > bk[nf].length) bk[nf] = Arrays.copyOf(bk[nf], bk[nf].length * 2);
          System.arraycopy(key, 0, bk[nf], bs[nf], W);
          bk[nf][bs[nf] + W] = g0 + 1;
          bs[nf] += stride;
        }
      }
      bk[f] = null;
    }
    throw new IllegalStateException("Broadcast: no solution");
  }

  static void pack(int[] a, int bits, int per, long[] out) {
    Arrays.fill(out, 0L);
    for (int i = 0; i < a.length; i++) out[i / per] |= ((long) a[i]) << ((i % per) * bits);
  }

  static class StateSet {
    int w, cap = 1 << 16, size = 0;
    long[] t;
    boolean[] used;

    StateSet(int w) {
      this.w = w;
      t = new long[cap * w];
      used = new boolean[cap];
    }

    int hash(long[] a, int off) {
      long h = 0;
      for (int i = 0; i < w; i++) {
        h = (h ^ a[off + i]) * 0x9E3779B97F4A7C15L;
        h ^= h >>> 29;
      }
      return (int) (h >>> 32);
    }

    boolean add(long[] k) {
      if (size * 2 >= cap) grow();
      return insert(k, 0);
    }

    boolean insert(long[] k, int off) {
      int i = hash(k, off) & (cap - 1);
      while (used[i]) {
        boolean eq = true;
        for (int j = 0; j < w; j++) if (t[i * w + j] != k[off + j]) { eq = false; break; }
        if (eq) return false;
        i = (i + 1) & (cap - 1);
      }
      used[i] = true;
      System.arraycopy(k, off, t, i * w, w);
      size++;
      return true;
    }

    void grow() {
      long[] oldT = t;
      boolean[] oldU = used;
      int oldCap = cap;
      cap *= 2;
      t = new long[cap * w];
      used = new boolean[cap];
      size = 0;
      for (int i = 0; i < oldCap; i++) if (oldU[i]) insert(oldT, i * w);
    }
  }
}

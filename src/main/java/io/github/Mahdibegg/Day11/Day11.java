package io.github.Mahdibegg.Day11;

import java.nio.file.*;
import java.io.IOException;
import java.util.*;

public class Day11 {
  public static void main(String[] args) throws IOException {
    long acc = 2026;
    var lines = Files.readAllLines(Path.of("src/main/resources/input11.txt"));

    for (String line : lines) {
      if (line.isBlank()) continue;

      String[] p = line.trim().split(" ");

      if (!runs(p, acc)) continue;

      if (p[3].equals("+")) {
        acc = acc + Long.parseLong(p[4]);
      } else {
        acc = Long.parseLong(p[2]) - acc;
      }
    }

    System.out.println(acc);

    List<long[]> ranges = List.of(new long[] {2026, 2026});
    Collections.reverse(lines);

    for (String line : lines) {
      if (line.isBlank()) continue;
      String[] p = line.trim().split(" ");
      List<long[]> previous = new ArrayList<>();

      long min = Long.MIN_VALUE, max = Long.MAX_VALUE;
      long y = p.length > 5 ? Long.parseLong(p[8]) : 0;
      boolean less = p.length > 5 && p[7].equals("<");
      boolean more = p.length > 5 && p[7].equals(">");

      for (long[] r : ranges) {
        boolean add = p[3].equals("+");
        long x = Long.parseLong(add ? p[4] : p[2]);
        long lo = add ? r[0] - x : x - r[1];
        long hi = add ? r[1] - x : x - r[0];

        clip(previous, lo, hi, more ? y + 1 : min, less ? y - 1 : max);
        if (less) clip(previous, r[0], r[1], y, max);
        if (more) clip(previous, r[0], r[1], min, y);
      }
      ranges = merge(previous);
    }

    System.out.println(ranges.stream().mapToLong(r -> r[1] - r[0] + 1).sum());
  }

  static boolean runs(String[] p, long acc) {
    if (p.length <= 5) return true;
    long y = Long.parseLong(p[8]);
    return p[7].equals("<") ? acc < y : acc > y;
  }

  static void clip(List<long[]> out, long lo, long hi, long min, long max) {
    lo = Math.max(lo, min);
    hi = Math.min(hi, max);
    if (lo <= hi) out.add(new long[] {lo, hi});
  }

  static List<long[]> merge(List<long[]> ranges) {
    ranges.sort(Comparator.comparingLong(r -> r[0]));
    List<long[]> merged = new ArrayList<>();
    for (long[] r : ranges) {
      long[] last = merged.isEmpty() ? null : merged.get(merged.size() - 1);
      if (last != null && r[0] <= last[1] + 1) last[1] = Math.max(last[1], r[1]);
      else merged.add(r);
    }
    return merged;
  }
}
package io.github.Mahdibegg.Day11;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

import java.nio.file.*;
import java.io.IOException;

public class Day11 {
  public static void main(String[] args) throws IOException {
    long acc = 2026;

    for (String line : Files.readAllLines(Path.of("src/main/resources/input11.txt"))) {
      if (line.isBlank()) continue;

      String[] p = line.trim().split(" ");

      if (p.length > 5) {
        long y = Long.parseLong(p[8]);
        if (p[7].equals("<") && acc >= y) continue;
        if (p[7].equals(">") && acc <= y) continue;
      }

      if (p[3].equals("+")) {
        acc = acc + Long.parseLong(p[4]);
      } else {
        acc = Long.parseLong(p[2]) - acc;
      }
    }

    System.out.println(acc);
  }
}
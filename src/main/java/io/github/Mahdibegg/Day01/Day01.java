package io.github.Mahdibegg.Day01;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.HashMap;
import java.util.ArrayList;
import java.lang.Math;
import java.util.Collections;
import java.util.Comparator;

public class Day01 {
static HashMap<Integer, Integer> hashMap = new HashMap<>();
static int firstOccurence = 1;
static int modePointsSize = 3;

record ModePoints(ArrayList<Integer> points) {

  public ModePoints insert(int newPoint) {
    if (points.stream().anyMatch(existingKey -> newPoint == existingKey)) {
      return this;
    }

    if (points.size() < modePointsSize) {
      points.add(newPoint);
    } else if (!points.isEmpty()) {
      var maxPoint = Collections.max(points, Comparator.comparing(hashMap::get));

      if (hashMap.get(newPoint) < hashMap.get(maxPoint)) {
        points.remove(maxPoint);
        points.add(newPoint);
      }
    }

    return this;
  }
};

public static void main(String[] args) throws Exception {

  try (BufferedReader br = new BufferedReader(new FileReader("input1.txt"))) {
    String line;
    while ((line = br.readLine()) != null) {
      int key = Integer.parseInt(line.strip());
      hashMap.merge(key, 1, Integer::sum);
    }
  }

  ModePoints mp = new ModePoints(new ArrayList<>());
  for (int key : hashMap.keySet()) {
    mp.insert(key);
  }

  int product = mp.points.stream().reduce(1, Math::multiplyExact);
  System.out.println("Points: " + mp.points + "\nFinal product of IDs: " + product);
}
}

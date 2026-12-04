import org.jetbrains.annotations.Nullable;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.HashMap;
import java.lang.Math;
import java.util.Collections;
import java.util.Comparator;

static HashMap<Integer, Integer> hashMap = new HashMap<>();
static int firstOccurence = 1;
static int modePointsSize = 3;

record ModePoints(ArrayList<Integer> points) {

  public ModePoints insert(int newPoint) {
    /* Do not update the list if the new point exists in the mode points list. */
    if (points.stream().anyMatch(existingKey -> newPoint == existingKey)) {
      return this;
    }

    /* Ensure points are ordered in ascending order of their occurrences before comparison. */
//    points.sort((p1, p2) -> hashMap.get(p1) - hashMap.get(p2));

    /* If we found a minimum point index then update points.
       This is because you have found the position to evict the least occurring element. */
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

void main(String[] args) throws Exception {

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
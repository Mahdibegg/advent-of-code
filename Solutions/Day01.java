import org.jetbrains.annotations.Nullable;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.HashMap;
import java.lang.Math;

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
    points.sort((p1, p2) -> hashMap.get(p1) - hashMap.get(p2));

    /* If we found a minimum point index then update points.
       This is because you have found the position to evict the least occurring element. */
    if (points.size() < modePointsSize) {
      points.add(newPoint);
    } else if (hashMap.get(newPoint) > hashMap.get(points.getFirst()) &&
               points.size() == modePointsSize) {
      /* Remove 0th indexed elem and add new point anywhere since list will again sort on a new call. */
      points.removeFirst();
      points.add(newPoint);
    }

    return this;
  }
};

void main(String[] args) throws Exception {
  /* Map the ID to the occurrence. */

  ModePoints mp = new ModePoints(new ArrayList<>());

  try(BufferedReader br = new BufferedReader(new FileReader("input1.txt"))) {
    while(true) {
      String line = br.readLine();
      if (line == null) break;

      int key = Integer.parseInt(line.strip());
      if (hashMap.containsKey(key)) {
        hashMap.compute(key, (_, value) -> value + 1);

        /* Update most occurring points in ModePoints record.
           Also update the value for technically what is max occurrences. */
        mp.insert(key);
      } else {
        hashMap.put(key, firstOccurence);
      }
    }
  }

  int product = mp.points.stream().reduce(1, Math::multiplyExact);
  System.out.println("Points: " + mp.points + "\nFinal product of IDs: " + product);
}
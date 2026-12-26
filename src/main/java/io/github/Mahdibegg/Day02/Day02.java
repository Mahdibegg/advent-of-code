package io.github.Mahdibegg.Day02;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class Day02 {

/* SOLUTION 2 */

/* 1-index pattern so that r is 6 away from initial.
   For simulationSolution. */
static String simulationPattern = "oygbvr";

static long simulationSolution(String input) throws IOException {
  long totalDist = 0;
  char[] maxPath = simulationPattern.repeat(input.length()).toCharArray();

  int inputIndex = 0;
  char[] chars = input.toCharArray();

  for (int i = 0; i < maxPath.length; i++) {
    if (inputIndex == input.length()) {
      break;
    }
    char currChar = chars[inputIndex];
    if (maxPath[i] == currChar) {
      totalDist = i + 1;
      inputIndex++;
    }
  }
  return totalDist;
}

/* SOLUTION 2 */

static String tablePattern = "roygbv";
static String longestPattern = "rvbgyo";

/* Construct table mapping of distances from each waypoint to other. */
static int[][] initTable(String pattern) {
  int length = pattern.length();
  char[] chars = pattern.toCharArray();
  int[][] transitionTable = new int[length][length];
  for (int i = 0; i < length; i++) {
    for (int j = 0; j < length; j++) {
      if (i == j) transitionTable[i][j] = length;
      else if (j < i) transitionTable[i][j] = length - Math.abs(j - i);
      else transitionTable[i][j] = j - i;
    }
  }
  return transitionTable;
}

static int tableIndex(char[] chars, int index) {
  return tablePattern.indexOf(chars[index]);
}

static long transitionTableSolution(String input) throws IOException {
  int[][] table = initTable(tablePattern);
  char[] chars = input.toCharArray();

  /* Starting from red to the initial character. */
  long totalDist = table[0][tablePattern.indexOf(chars[0])];
  for (int i = 0; i < input.length()-1; i++) {
    /* Add the weight of transition from current character to next in stream. */
    totalDist += table[tableIndex(chars, i)][tableIndex(chars, i+1)];
  }
  return totalDist;
}

static long transitionTableSolutionPartTwo(String input) throws IOException {
  long totalDist = 0;
  Map<Character, Integer> occurrences = new HashMap<>();
  for (char c: input.toCharArray()) {
    if (!occurrences.containsKey(c)) {
      occurrences.put(c, 1);
      continue;
    }
    occurrences.compute(c, (key, value) -> value + 1);
  }
  StringBuilder newPath = new StringBuilder();
  for (char c: longestPattern.toCharArray()) {
    if (occurrences.containsKey(c))
      newPath.repeat(c, occurrences.get(c));
  }
  return simulationSolution(newPath.toString());
}

public static void main(String args[]) throws IOException {
  BufferedReader br = new BufferedReader(new FileReader("input2.txt"));

  /* Solution 1 - Simulation: walk across until next waypoint. */
  String input;
  while ((input = br.readLine()) != null) {
    // System.out.println("\nTotal distance walked (simulationSolution): " + simulationSolution(input));
    // System.out.println("Total distance walked (transitionTableSolution): " + transitionTableSolution(input));
    System.out.println("Total distance walked (modded tTs): " + transitionTableSolutionPartTwo(input));
  }
}
}

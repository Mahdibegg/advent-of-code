package io.github.Mahdibegg.Day03;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Day03 {

static char treeIdentifier = '#';
/* Consider all squares except from the very last row and very last column. */
static int noTreesOffset = 1;

record Point(int x, int y) {
  Point rotate90() { return new Point(-y, x); }
  Point add(Point vector) { return new Point (x + vector.x, y + vector.y); }
};
record Grid(char[][] grid, Point size) {
  boolean isTree(int x, int y) { return grid[y][x] == treeIdentifier; }
  boolean isTree(Point p) { return isTree(p.x, p.y); }
  boolean isSquareGrid() {
    return size.x == size.y;
  }
};

static char[][] renderMap() throws IOException {
  List<String> lines = Files.readAllLines(Path.of("input3.txt"));

  return lines.stream().map(String::toCharArray).toArray(char[][]::new);
}

static boolean isSquare(Point currPoint, Point vector, Grid grid) {
  return (grid.isTree(currPoint.add(vector)) &&
          grid.isTree(currPoint.add(vector.rotate90())) &&
          grid.isTree(currPoint.add(vector.rotate90()).add(vector)));
}

static int hasSquares(Point currPoint, Grid grid) {
  int perPointSquares = 0;
  assert grid.isTree(currPoint.x, currPoint.y);

  int x = currPoint.x, y = currPoint.y;
  int W = grid.size.x, H = grid.size.y;

  for (int a = 1; a < W - x && a < H - y; a++) {
    for (int b = 0; b <= x && a + b < H - y; b++) {
      if (isSquare(currPoint, new Point(a, b), grid)) {
        perPointSquares++;
      }
    }
  }

  return perPointSquares;
}

static int findSquares(Grid grid) {
  int totalSquares = 0;
  for (int y = 0; y < grid.size.y - noTreesOffset; y++) {
    for (int x = 0; x < grid.size.x - noTreesOffset; x++) {
      if (grid.isTree(x, y)) {
        totalSquares += hasSquares(new Point(x, y), grid);
      }
    }
  }
  return totalSquares;
}

public static void main(String[] args) throws IOException {
  char[][] map = renderMap();
  if (map.length == 0) {
    System.out.println("Input size 0");
    return;
  }

  Grid grid = new Grid(map, new Point(map[0].length, map.length));
  if (!grid.isSquareGrid()) {
    System.out.println("Not a square grid");
    return;
  }

  System.out.println("Total squares: " + findSquares(grid));
}
}

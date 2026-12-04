import java.util.List;

static char treeIdentifier = '#';
/* Consider all squares except from the very last row and very last column. */
static int noTreesOffset = 1;

record Point(int x, int y) {};
record Grid(char[][] grid, Point size) {
  boolean isTree(int x, int y) {
    return grid[x][y] == treeIdentifier;
  }
  boolean isSquareGrid() {
    return size.x == size.y;
  }
};

char[][] renderMap() throws IOException {
  BufferedReader br = new BufferedReader(new FileReader("input3.txt"));
  List<String> lines = br.readAllLines();
  br.close();

  return lines.stream().map(String::toCharArray).toArray(char[][]::new);
}

boolean isNormalSquare(Point currPoint, Point offsetPoint, Grid grid) {
  return (grid.isTree(offsetPoint.x, currPoint.y) &&
          grid.isTree(currPoint.x, offsetPoint.y) &&
          grid.isTree(offsetPoint.x, offsetPoint.y));
}

int hasSquares(Point currPoint, Grid grid) {
  int perPointSquares = 0;
  assert grid.isTree(currPoint.x, currPoint.y);

  for (int dist = 1; dist < grid.size.x - currPoint.x; dist++) {
    Point offsetPoint = new Point(currPoint.x + dist, currPoint.y + dist);
    if (offsetPoint.y >= grid.size.y)
      break;
    if (isNormalSquare(currPoint, offsetPoint, grid)) {
      perPointSquares++;
    }
  }
  return perPointSquares;
}

int findSquares(Grid grid) {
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

void main(String[] args) throws IOException {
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
interface Operation {
  int calculate(int num);
}

/* Layers of operations applied. */
static int MIN_LAYER = 1;
static int MAX_LAYER = 3;

static int charAsInt(char n) { return Integer.parseInt(String.valueOf(n)); }

static String[] getCmds() throws IOException {
  BufferedReader br = new BufferedReader(new FileReader("input5.txt"));
  String[] cmds = br.readLine().split(" ");
  br.close();
  return cmds;
}

static class Operations {
  static boolean mapsOnZero(String cmd) {
    char[] chars = cmd.toCharArray();
    return (chars[1] == '0' && chars.length == 6) || (chars.length == 3);
  }

  static HashMap<String, Operation> initOpMap(String[] cmds) {
    HashMap<String, Operation> OpMap = new HashMap<>();
    for (String cmd : cmds) { OpMap.put(cmd, Operations.parseOperation(cmd)); }
    return OpMap;
  }

  /* Indexed fixed assuming we are only working with digits 0-9. */
  static Operation parseOperation(String cmd) {
    char[] code = cmd.substring(1, cmd.length() - 1).toCharArray();
    switch (code[0]) {
      case '*':
        return new Operations.Multiply(charAsInt(code[1]));
      case '/':
        return new Operations.Div(charAsInt(code[1]));
      case 'o':
        return new Operations.Oct();
      case 'b':
        return new Operations.BKSP();
      default:
        int digitOne = charAsInt(code[0]);
        if (code.length == 1)
          return new Operations.Swap(digitOne);
        else if (code.length == 4)
          return new Operations.Replace(digitOne, charAsInt(code[3]));
        else {
          throw new UnknownFormatConversionException("");
        }
    }
  }

  record Swap(int digit) implements Operation {
    public int calculate(int num) {
        return num * 10 + digit;
      }
    }

  record Multiply(int digit) implements Operation {
    public int calculate (int num) { return num * digit; }
  }

  record Div(int digit) implements Operation {
    public int calculate(int num) { return num / digit; }
  }

  record Replace(int first, int digit) implements Operation {
    public int calculate(int num) {
      char charFirst = String.valueOf(first).toCharArray()[0];
      char charDigit = String.valueOf(digit).toCharArray()[0];
      char[] numAsChars = String.valueOf(num).toCharArray();
      for (int i = 0; i < numAsChars.length; i++) {
        if (numAsChars[i] == charFirst) {
          numAsChars[i] = charDigit;
        }
      }
      return Integer.parseInt(new String(numAsChars));
    }
  }

  record BKSP() implements Operation {
    public int calculate(int num) { return num / 10; }
  }

  record Oct() implements Operation {
    public int calculate(int num) { return Integer.parseInt(Integer.toOctalString(num)); }
  }
}

void main() throws IOException {
  String[] cmds = getCmds();
  HashMap<String, Operation> OpMap = Operations.initOpMap(cmds);
  Set<Integer> history = new HashSet<>();

  /* On zero mappings create an initial history. */
  OpMap
      .keySet()
      .stream()
      .filter(Operations::mapsOnZero)
      .forEach(key -> history.add(OpMap.get(key).calculate(0)));

  /* Layer on operations. */
  for (int layer = MIN_LAYER; layer < MAX_LAYER; layer++) {
    Set<Integer> workingSet = new HashSet<>();
    for (int num : history) {
      OpMap
          .keySet()
          .forEach(key -> workingSet.add(OpMap.get(key).calculate(num)));
    }
    history.addAll(workingSet);
  }
  System.out.println(history.stream().mapToInt(Integer::intValue).sum());
}
package io.github.Mahdibegg.Day05;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class Day05 {
static int MIN_NUM = 0;
static int MAX_NUM = 10000;

sealed interface Operation { long calculate(long num); }

static long charAsLong(char n) { return Long.parseLong(String.valueOf(n)); }

static String[] getCmds() throws IOException {
  BufferedReader br = new BufferedReader(new FileReader("input5.txt"));
  String[] cmds = br.readLine().split(" ");
  br.close();
  return cmds;
}

static class Operations {
  private List<Operation> initOpMap(String[] cmds) {
    List<Operation> OpMap = new ArrayList<>();
    for (String cmd : cmds) { OpMap.add(parseOperation(cmd)); }
    return OpMap;
  }

  /* Indexed fixed assuming we are only working with digits 0-9. */
  private Operation parseOperation(String cmd) {
    char[] code = cmd.substring(1, cmd.length() - 1).toCharArray();
    switch (code[0]) {
      case '*':
        return new Operations.Multiply(charAsLong(code[1]));
      case '/':
        return new Operations.Div(charAsLong(code[1]));
      case 'o':
        return new Operations.Oct();
      case 'b':
        return new Operations.BKSP();
      default:
        long digitOne = charAsLong(code[0]);
        if (code.length == 1)
          return new Operations.Swap(digitOne);
        else if (code.length == 4)
          return new Operations.Replace(digitOne, charAsLong(code[3]));
        else {
          throw new UnknownFormatConversionException("");
        }
    }
  }

  record Swap(long digit) implements Operation {
    public long calculate(long num) { return num * 10 + digit; }
  }

  record Multiply(long digit) implements Operation {
    public long calculate (long num) { return num * digit; }
  }

  record Div(long digit) implements Operation {
    public long calculate(long num) { return num / digit; }
  }

  record Replace(long first, long digit) implements Operation {
    public long calculate(long num) {
      char charFirst = String.valueOf(first).toCharArray()[0];
      char charDigit = String.valueOf(digit).toCharArray()[0];
      char[] numAsChars = String.valueOf(num).toCharArray();
      for (int i = 0; i < numAsChars.length; i++) {
        if (numAsChars[i] == charFirst)
          numAsChars[i] = charDigit;
      }
      return Long.parseLong(new String(numAsChars));
    }
  }

  record BKSP() implements Operation {
    public long calculate(long num) { return num / 10; }
  }

  record Oct() implements Operation {
    public long calculate(long num) { return Long.parseLong(Long.toOctalString(num)); }
  }
}

public static void main(String[] args) throws IOException {
  String[] cmds = getCmds();
  List<Operation> opList = new Operations().initOpMap(cmds);
  Queue<Long> queue = new ArrayDeque<>();
  Set<Long> visited = new HashSet<>();
  visited.add(0L);
  queue.add(0L);

  while (!queue.isEmpty()) {
    long current = queue.poll();
    for (Operation op : opList) {
      long next = op.calculate(current);
      if (next >= MIN_NUM && next < MAX_NUM && visited.add(next)) {
        queue.add(next);
      }
    }
  }

  System.out.println(visited.stream().mapToLong(Long::longValue).sum());
}
}

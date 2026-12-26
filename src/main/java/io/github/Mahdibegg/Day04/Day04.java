package io.github.Mahdibegg.Day04;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Day04 {
static char UNKNOWN = '?';

static class Decoder {
  public int minKey(String barcode) {
    int barcodeLength = barcode.length();

    for (int keyLen = 1; keyLen <= barcodeLength; keyLen++) {
      if (isValidKeyLength(barcode, barcodeLength, keyLen)) {
        return keyLen;
      }
    }
    return barcodeLength;
  }

  private boolean isValidKeyLength(String barcode, int barcodeLength, int keyLen) {
    for (int index = 0; index < keyLen; index++) {
      char expected = UNKNOWN;
      for (int i = index; i < barcodeLength; i += keyLen) {
        char currChar = barcode.charAt(i);
        if (currChar == UNKNOWN)
          continue;
        if (expected == UNKNOWN)
          expected = currChar;
        else if (currChar != expected)
          return false;
      }
    }
    return true;
  }
}

public static void main(String[] args) throws IOException {
  List<String> lines = Files.readAllLines(Path.of("input4.txt"));

  Decoder decoder = new Decoder();

  long sumOfMinKeys = lines.stream().mapToLong(decoder::minKey).sum();
  long singularMinKey = decoder.minKey(String.join("", lines));

  System.out.println("Total minimum length keys: " + sumOfMinKeys);
  System.out.println("Singular minimum key: " + singularMinKey);
}
}

package main

import (
	"bufio"
	"fmt"
	"log"
	"math"
	"os"
	"strconv"
	"strings"
)

const (
	path   = "input8.txt"
	offset = 100_000_000_000_000
)

type Input struct {
	Seed   string
	Start  int
	Length int
}

func parseLine(line string) (key, value string, ok bool) {
	name, value, found := strings.Cut(line, ":")
	words := strings.Fields(name)
	if !found || len(words) == 0 {
		return "", "", false
	}
	return strings.ToLower(words[len(words)-1]), strings.TrimSpace(value), true
}

func readInput(path string) (Input, error) {
	file, err := os.Open(path)
	if err != nil {
		return Input{}, err
	}
	defer file.Close()

	var in Input
	scanner := bufio.NewScanner(file)
	for scanner.Scan() {
		key, value, ok := parseLine(scanner.Text())
		if !ok {
			continue
		}

		switch key {
		case "seed":
			in.Seed = value
		case "start":
			in.Start, err = strconv.Atoi(value)
		case "length":
			in.Length, err = strconv.Atoi(value)
		}
		if err != nil {
			return Input{}, fmt.Errorf("parsing %s: %w", key, err)
		}
	}
	return in, scanner.Err()
}

func extendSeed(seed string, minLen int) string {
	buf := []byte(seed)
	for i := 0; len(buf) < minLen; i++ {
		for j := 2 * i; j >= i; j-- {
			buf = append(buf, buf[j])
		}
	}
	return string(buf)
}

func (in Input) keyBruteForce() string {
	extended := extendSeed(in.Seed, in.Start+in.Length)
	return extended[in.Start-1 : in.Start+in.Length-1]
}

func triangle(n int) int { return n * (n + 1) / 2 }

func (in Input) charAt(p int) byte {
	l0 := len(in.Seed)
	for p >= l0 {
		q := p - l0

		m := int((math.Sqrt(float64(8*q+1)) - 1) / 2)
		for triangle(m) > q {
			m--
		}
		for triangle(m+1) <= q {
			m++
		}

		n := m + 1
		k := q - triangle(m)
		p = 2*n - 2 - k
	}
	return in.Seed[p]
}

func (in Input) Key(extra int) string {
	buf := make([]byte, in.Length)
	for i := range buf {
		buf[i] = in.charAt(in.Start + extra - 1 + i)
	}
	return string(buf)
}

func main() {
	input, err := readInput(path)
	if err != nil {
		log.Fatalf("reading %s: %v", path, err)
	}

	fmt.Printf("Part 1: %q\n", input.Key(0))
	fmt.Printf("Part 2: %q\n", input.Key(offset))
}

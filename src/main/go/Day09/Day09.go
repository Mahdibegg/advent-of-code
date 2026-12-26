package main

import (
	"bufio"
	"errors"
	"fmt"
	"log"
	"math/bits"
	"os"
	"slices"
	"strings"
)

const path = "input9.txt"

const (
	up uint8 = 1 << iota
	down
	left
	right
	all = up | down | left | right
)

type dir struct {
	dx, dy   int
	bit, opp uint8
}

var (
	dirs     = []dir{{0, -1, up, down}, {0, 1, down, up}, {-1, 0, left, right}, {1, 0, right, left}}
	tileMask = map[byte]uint8{'|': up | down, '-': left | right, 'F': down | right, '7': down | left, 'L': up | right, 'J': up | left}
	tileCost = map[uint8]int{up | down: 2, left | right: 3, down | right: 5, down | left: 7, up | right: 11, up | left: 13}

	errInvalid    = errors.New("invalid input")
	errNoSolution = errors.New("no solution found")
)

// Input is a flat grid surrounded by a '#' border, so neighbours are always in range.
type Input struct {
	Cells []byte
	W     int
}

func readInput(path string) (Input, error) {
	file, err := os.Open(path)
	if err != nil {
		return Input{}, err
	}
	defer file.Close()

	var rows []string
	w := 0
	scanner := bufio.NewScanner(file)
	for scanner.Scan() {
		if line := scanner.Text(); line != "" {
			rows = append(rows, line)
			w = max(w, len(line))
		}
	}

	w += 2
	for i, r := range rows {
		rows[i] = "#" + r + strings.Repeat("#", w-1-len(r))
	}
	border := strings.Repeat("#", w)
	rows = append(append([]string{border}, rows...), border)
	return Input{[]byte(strings.Join(rows, "")), w}, scanner.Err()
}

type state struct {
	w, total, edges int
	must, cant      []uint8
	end             []int
}

func (s state) clone() state {
	s.must, s.cant, s.end = slices.Clone(s.must), slices.Clone(s.cant), slices.Clone(s.end)
	return s
}

func (s *state) nb(u int, d dir) int { return u + d.dy*s.w + d.dx }

func (s *state) free(u int) uint8 { return all &^ (s.must[u] | s.cant[u]) }

func (s *state) set(u int, d dir, on, loop bool) bool {
	v := s.nb(u, d)
	if !on {
		if s.must[u]&d.bit != 0 {
			return false
		}
		s.cant[u] |= d.bit
		s.cant[v] |= d.opp
		return true
	}
	if s.must[u]&d.bit != 0 {
		return true
	}
	if s.cant[u]&d.bit != 0 || bits.OnesCount8(s.must[u]) == 2 || bits.OnesCount8(s.must[v]) == 2 {
		return false
	}
	if loop && s.end[u] == v && s.edges+1 != s.total {
		return false
	}
	s.must[u] |= d.bit
	s.must[v] |= d.opp
	s.edges++
	if a, b := s.end[u], s.end[v]; a != v {
		s.end[a], s.end[b] = b, a
	}
	return true
}

func (s *state) propagate(loop bool) bool {
	for changed := true; changed; {
		changed = false
		for u := range s.must {
			if s.cant[u] == all {
				continue
			}
			m, c := bits.OnesCount8(s.must[u]), bits.OnesCount8(s.cant[u])
			if m > 2 || c > 2 {
				return false
			}
			for _, d := range dirs {
				if s.free(u)&d.bit == 0 {
					continue
				}
				closes := loop && s.end[u] == s.nb(u, d) && s.edges+1 < s.total
				off := m == 2 || closes
				if !off && c != 2 {
					continue
				}
				if !s.set(u, d, !off, loop) {
					return false
				}
				changed = true
			}
		}
	}
	return true
}

func (s *state) connected() bool {
	start := slices.IndexFunc(s.cant, func(c uint8) bool { return c != all })
	seen := make([]bool, len(s.must))
	seen[start] = true
	q := []int{start}
	for i := 0; i < len(q); i++ {
		for _, d := range dirs {
			if v := s.nb(q[i], d); s.cant[q[i]]&d.bit == 0 && !seen[v] {
				seen[v] = true
				q = append(q, v)
			}
		}
	}
	return len(q) == s.total
}

// branch picks the cell with the fewest undecided directions and its first one.
func (s *state) branch() (int, dir, bool) {
	u, best := -1, 5
	for v := range s.must {
		if s.cant[v] == all {
			continue
		}
		if rem := bits.OnesCount8(s.free(v)); rem > 0 && rem < best {
			u, best = v, rem
			if rem <= 2 {
				break
			}
		}
	}
	if u < 0 {
		return 0, dir{}, false
	}
	for _, d := range dirs {
		if s.free(u)&d.bit != 0 {
			return u, d, true
		}
	}
	return 0, dir{}, false
}

func (s state) solve() (state, bool) {
	if !s.propagate(true) || !s.connected() {
		return s, false
	}
	if s.edges == s.total {
		return s, true
	}
	u, d, ok := s.branch()
	if !ok {
		return s, false
	}
	for _, on := range []bool{true, false} {
		next := s.clone()
		if next.set(u, d, on, true) {
			if res, ok := next.solve(); ok {
				return res, true
			}
		}
	}
	return s, false
}

// score sums tileCost * (1 + y + x*1000) with 0-based coordinates;
// the border shifts the indices by one, which the formula accounts for.
func (s state) score() (total int) {
	for u, m := range s.must {
		if bits.OnesCount8(m) == 2 {
			total += tileCost[m] * (u/s.w + (u%s.w-1)*1000)
		}
	}
	return total
}

func (in Input) newState() (state, error) {
	n := len(in.Cells)
	s := state{w: in.W, must: make([]uint8, n), cant: make([]uint8, n), end: make([]int, n)}
	for u, c := range in.Cells {
		s.end[u] = u
		if c == '#' {
			s.cant[u] = all
		} else {
			s.total++
		}
	}
	for u, c := range in.Cells {
		if s.cant[u] == all {
			continue
		}
		mask, fixed := tileMask[c]
		for _, d := range dirs {
			switch v := s.nb(u, d); {
			case s.cant[v] == all:
				if fixed && mask&d.bit != 0 {
					return s, errInvalid
				}
				s.cant[u] |= d.bit
			case fixed && !s.set(u, d, mask&d.bit != 0, false):
				return s, errInvalid
			}
		}
	}
	return s, nil
}

func (in Input) Part1() (int, error) {
	s, err := in.newState()
	if err != nil {
		return 0, err
	}
	if !s.propagate(false) {
		return 0, errNoSolution
	}
	return s.score(), nil
}

func (in Input) Part2() (int, error) {
	s, err := in.newState()
	if err != nil {
		return 0, err
	}
	res, ok := s.solve()
	if !ok {
		return 0, errNoSolution
	}
	return res.score(), nil
}

func main() {
	input, err := readInput(path)
	if err != nil {
		log.Fatalf("reading %s: %v", path, err)
	}
	part1, err := input.Part1()
	if err != nil {
		log.Fatalf("part 1: %v", err)
	}
	part2, err := input.Part2()
	if err != nil {
		log.Fatalf("part 2: %v", err)
	}

	fmt.Printf("Part 1: %d\n", part1)
	fmt.Printf("Part 2: %d\n", part2)
}

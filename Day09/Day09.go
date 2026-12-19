package main

import (
	"bufio"
	"fmt"
	"log"
	"math/bits"
	"os"
)

const (
	path = "input9.txt"
)

const (
	dirUp uint = 1 << iota
	dirDown
	dirLeft
	dirRight
	allDirs = dirUp | dirDown | dirLeft | dirRight
)

var tileMask = map[rune]uint{
	'|': dirUp | dirDown,
	'-': dirLeft | dirRight,
	'F': dirDown | dirRight,
	'7': dirDown | dirLeft,
	'L': dirUp | dirRight,
	'J': dirUp | dirLeft,
}

var maskTile = map[uint]rune{
	dirUp | dirDown:    '|',
	dirLeft | dirRight: '-',
	dirDown | dirRight: 'F',
	dirDown | dirLeft:  '7',
	dirUp | dirRight:   'L',
	dirUp | dirLeft:    'J',
}

var tileCost = map[rune]int{
	'|': 2,
	'-': 3,
	'F': 5,
	'7': 7,
	'L': 11,
	'J': 13,
}

var dirs = []struct {
	dx, dy   int
	dir, opp uint
}{
	{0, -1, dirUp, dirDown},
	{0, 1, dirDown, dirUp},
	{-1, 0, dirLeft, dirRight},
	{1, 0, dirRight, dirLeft},
}

func initArr() ([][]rune, error) {
	file, err := os.Open(path)
	if err != nil {
		return nil, err
	}
	defer file.Close()

	var grid [][]rune
	scanner := bufio.NewScanner(file)
	for scanner.Scan() {
		line := scanner.Text()
		if len(line) == 0 {
			continue
		}
		grid = append(grid, []rune(line))
	}
	if err := scanner.Err(); err != nil {
		return nil, err
	}
	return grid, nil
}

func consider(grid *[][]rune, x int, y int) bool {
	var must, cant uint

	for _, d := range dirs {
		nx, ny := x+d.dx, y+d.dy

		if ny < 0 || ny >= len(*grid) || nx < 0 || nx >= len((*grid)[ny]) {
			cant |= d.dir
			continue
		}

		neighbor := (*grid)[ny][nx]
		if neighbor == '#' {
			cant |= d.dir
		} else if neighbor != '.' {
			if tileMask[neighbor]&d.opp != 0 {
				must |= d.dir
			} else {
				cant |= d.dir
			}
		}
	}

	if bits.OnesCount(must) == 2 {
		if ch, ok := maskTile[must]; ok {
			(*grid)[y][x] = ch
			return true
		}
	} else if bits.OnesCount(cant) == 2 {
		if ch, ok := maskTile[allDirs^cant]; ok {
			(*grid)[y][x] = ch
			return true
		}
	}

	return false
}

func iterate(grid *[][]rune) int {
	for {
		changed := false
		for y := 0; y < len(*grid); y++ {
			for x := 0; x < len((*grid)[y]); x++ {
				if (*grid)[y][x] == '.' {
					if consider(grid, x, y) {
						changed = true
					}
				}
			}
		}
		if !changed {
			break
		}
	}

	total := 0
	for y := 0; y < len(*grid); y++ {
		for x := 0; x < len((*grid)[y]); x++ {
			if cost, ok := tileCost[(*grid)[y][x]]; ok {
				factor := 1 + y + x*1000
				total += cost * factor
			}
		}
	}
	return total
}

func main() {
	grid, err := initArr()
	if err != nil {
		log.Fatal(err)
	}
	total := iterate(&grid)
	fmt.Println(total)
}

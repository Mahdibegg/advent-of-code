import Data.Map as M
import Text.XHtml (table)

path :: String
path = "input7.txt"

data Location = Between String String | From String Int Int | At Int Int

parseLine :: String -> (String, Location)
parseLine l = case words l of
  [k, "is", "at", c]                -> (k, uncurry At (pair c))
  [k, "is", "between", a, "and", b] -> (k, Between a b)
  [k, "is", o, "from", b]           -> (k, uncurry (From b) (pair o))
  _                                 -> error ("bad line: " ++ l)

pair :: String -> (Int, Int)
pair s = (num x, num (Prelude.drop 1 y))
  where
    (x, y) = break (== ',') s
    num    = read . dropWhile (== '+')

resolve :: M.Map String Location -> M.Map String (Int, Int)
resolve locations = table
  where
    table = M.map go locations
    go :: Location -> (Int, Int)
    go (At x y) = (x, y)
    go (From k dx dy) = 
      let (x, y) = table M.! k in 
        (x + dx, y + dy)
    go (Between a b) =
      let (x1, y1) = table M.! a
          (x2, y2) = table M.! b in
            ((x1 + x2) `div` 2, (y1 + y2) `div` 2)

main :: IO ()
main = do
  file <- readFile path
  let locations = M.fromList (Prelude.map parseLine (lines file))
      table = resolve locations
  print (table M.! "SHOVEL")
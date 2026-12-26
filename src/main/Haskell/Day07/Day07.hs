import qualified Data.Map as M
import Data.List (foldl')
import Data.Ratio (numerator, denominator)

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
pair s = (num x, num (drop 1 y))
  where
    (x, y) = break (== ',') s
    num    = read . dropWhile (== '+')

data Expr = Expr (M.Map String Rational) (Rational, Rational)

var :: String -> Expr
var v = Expr (M.singleton v 1) (0, 0)

constant :: (Rational, Rational) -> Expr
constant = Expr M.empty

scale :: Rational -> Expr -> Expr
scale s (Expr m (a, b)) = Expr (M.map (s *) m) (s * a, s * b)

add :: Expr -> Expr -> Expr
add (Expr m (a, b)) (Expr n (c, d)) =
  Expr (M.filter (/= 0) (M.unionWith (+) m n)) (a + c, b + d)

sub :: Expr -> Expr -> Expr
sub e f = add e (scale (-1) f)

equation :: (String, Location) -> Expr
equation (k, At x y)       = var k `sub` constant (fromIntegral x, fromIntegral y)
equation (k, From b dx dy) = (var k `sub` var b) `sub` constant (fromIntegral dx, fromIntegral dy)
equation (k, Between a b)  = (scale 2 (var k) `sub` var a) `sub` var b

reduce :: M.Map String Expr -> Expr -> Expr
reduce solved eq@(Expr m k) =
  case [ (v, c, e) | (v, c) <- M.toList m, Just e <- [M.lookup v solved] ] of
    []            -> eq
    ((v, c, e):_) -> reduce solved (add (Expr (M.delete v m) k) (scale c e))

insert :: M.Map String Expr -> Expr -> M.Map String Expr
insert solved eq =
  case reduce solved eq of
    Expr m c
      | M.null m  -> solved
      | otherwise ->
          let (v, a) = M.findMin m
              rest   = Expr (M.delete v m) c
          in M.insert v (scale (-1 / a) rest) solved

resolveAll :: [Expr] -> M.Map String Expr
resolveAll eqs = table
  where
    solved = foldl' insert M.empty eqs
    table  = M.map expand solved
    expand (Expr m c) =
      foldr (\(v, k) acc -> add acc (scale k (M.findWithDefault (var v) v table)))
            (constant c) (M.toList m)

position :: M.Map String Expr -> String -> Maybe (Integer, Integer)
position table k = case M.lookup k table of
  Just (Expr m (a, b))
    | M.null m && denominator a == 1 && denominator b == 1
      -> Just (numerator a, numerator b)
  _ -> Nothing

main :: IO ()
main = do
  file <- readFile path
  let entries = map parseLine (filter (not . null) (lines file))
      table   = resolveAll (map equation entries)
  putStrLn ("SHOVEL: " ++ show (position table "SHOVEL"))
  putStrLn ("X:      " ++ show (position table "X"))
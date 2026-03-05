# LLM Proof Process

## Iteration 1
- Date/Time: 2026-03-05 18:34:20 CST
- Actions:
  - Added arithmetic helper theorems for bit extraction/full-adder arithmetic (`natBit_toNat`, `fullAdd1_weighted`, etc.).
  - Proved a main recursive invariant theorem over `rcaNat.go` (`rcaNat_go_correct`) by induction on `width - i`.
  - Derived `rcaNat_correct` from that invariant.
  - Replaced `rcaTrans_correct` `sorry` with an initial proof attempt.
- Result:
  - `lean rca.lean` failed in the final theorem due mismatch between `BitVec` cast/modulo form and the natural-number equality from `rcaNat_correct`.

## Iteration 2
- Date/Time: 2026-03-05 18:34:21 CST
- Actions:
  - Refactored `rcaTrans_correct` to use `BitVec.eq_of_toNat_eq`.
  - Added `bv1IsTrue_toNat` and rewrote the RHS to bridge bool/nat conversion for `cin`.
- Result:
  - Still failed: LHS included `cast` and `%` structure that did not directly align with `hNat`.

## Iteration 3
- Date/Time: 2026-03-05 18:34:22 CST
- Actions:
  - Added bound proofs for the ripple-carry sum path (`rcaNat_go_fst_lt`, `rcaNat_fst_lt`) so `% 2^width` could be eliminated where needed.
  - Used modulo congruence (`congrArg (fun n => n % 2^(width+1))`) on `hNat`.
- Result:
  - Progressed significantly, but cast handling around `rcaResultBV` still blocked final alignment.

## Iteration 4
- Date/Time: 2026-03-05 18:34:23 CST
- Actions:
  - Added `boolToBv1_toNat`.
  - Iteratively repaired the `rcaNat_go_fst_lt` true-branch arithmetic proof.
  - Introduced cast-proof-irrelevance helper for `BitVec` casts (`castBitVecToNatProofIrrel`) and used `eqMp_congrArg_toNat` to normalize casted `toNat` terms.
- Result:
  - Eliminated most cast mismatches; remaining issue was proving `rcaResultBV` `toNat` cleanly.

## Iteration 5
- Date/Time: 2026-03-05 18:34:24 CST
- Actions:
  - Added dedicated theorem `rcaResultBV_toNat`.
  - Proved it by unfolding `rcaResultBV`/`bvCat`, resolving cast equality via proof irrelevance + `eqMp_congrArg_toNat`, then simplifying to `BitVec.toNat_ofNat`.
- Result:
  - This removed the final cast obstacle in `rcaTrans_correct`.

## Iteration 6
- Date/Time: 2026-03-05 18:34:25 CST
- Actions:
  - Final cleanup of commutativity/associativity normalizations in the closing `simpa` steps.
  - Re-ran `lean rca.lean`.
- Result:
  - Success: `rca.lean` checks with no errors and no remaining `sorry`.
  - Remaining output is only warnings (unused `regs` and two `simpa`-style lints).

## Iteration 7
- Date/Time: 2026-03-05 18:35:45 CST
- Actions:
  - Added additional normalization lemmas for final integration (`rcaNat_go_fst_lt`, `rcaNat_fst_lt`) and rewired `rcaTrans_correct` to compare `toNat` forms modulo `2^(width+1)`.
  - Fixed branch-specific arithmetic in `rcaNat_go_fst_lt` after Lean exposed constructor-order simplification issues.
- Result:
  - Core arithmetic proof remained valid, but cast normalization in `rcaResultBV` still blocked final theorem closure.

## Iteration 8
- Date/Time: 2026-03-05 18:35:46 CST
- Actions:
  - Introduced/iterated on a dedicated `rcaResultBV_toNat` theorem to isolate the cast-heavy part.
  - Added proof-irrelevance support for casts over `BitVec` type equalities (`castBitVecToNatProofIrrel`) and used it to bridge unknown cast proofs.
- Result:
  - Reduced `rcaTrans_correct` to pure nat modulo equalities; cast mismatch narrowed to one remaining normalization step.

## Iteration 9
- Date/Time: 2026-03-05 18:35:47 CST
- Actions:
  - Finalized `rcaResultBV_toNat` with explicit cast-proof normalization and `toNat` simplification.
  - Reapplied modulo-rewrite (`rw [← hsum_mod] at hNatMod`) so the final equality matched exactly.
- Result:
  - `rcaTrans_correct` proof completed without `sorry`.

## Iteration 10
- Date/Time: 2026-03-05 18:35:48 CST
- Actions:
  - Re-ran full check: `lean rca.lean`.
- Result:
  - Success with no proof errors.
  - Remaining output is warnings only (unused `regs`, and two `simpa` style-lint suggestions).

## High-Level Proof Idea
1. Model the bit-level adder as arithmetic over naturals:
   - Convert each extracted bit to a `Nat` (`natBit_toNat`).
   - Express one full-adder step as an arithmetic identity (`fullAdd1_weighted`).

2. Prove a loop invariant for `rcaNat.go` by induction on the remaining bit positions:
   - At index `i`, relate current `acc`/`carry` to the full mathematical sum of the suffixes of `aNat` and `bNat`.
   - In the step case (`i < width`), update the invariant using:
     - the full-adder arithmetic identity,
     - the accumulator update identity (`acc_update_eq`), and
     - decomposition of quotient/remainder at base 2 (`split_mul_pow`, `div_pow_succ`).
   - In the base case (`i = width`), the invariant closes directly.

3. Instantiate the invariant at the initial state (`i=0`, `acc=0`) to obtain `rcaNat_correct`:
   - `sumNat + 2^width * cout = aNat + bNat + cin`.

4. Lift from natural arithmetic to bitvectors for `rcaTrans_correct`:
   - Show the concatenated output bitvector `rcaResultBV` has the expected `toNat` (`rcaResultBV_toNat`).
   - Bridge boolean carry representations (`bv1IsTrue_toNat`, `boolToBv1_toNat`).
   - Rewrite both sides to modulo `2^(width+1)` form and conclude via `BitVec.eq_of_toNat_eq`.

Overall, the proof structure is: bit-level local correctness -> inductive global arithmetic invariant -> final bitvector-level equivalence with the spec.


Status
------
Proved by codex-5.3-xhigh
Token usage: total=581,767 input=472,471 (+ 16,992,256 cached) output=109,296 (reasoning 66,393)


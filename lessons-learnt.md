# Lessons Learnt (Lean4, from RCA proof work)

## 1) Command/tactic availability in `Std`-only environment
- Prefer `theorem` over `lemma` in this setup. `theorem` is robust; `lemma` parsing was not reliable here.
- `ring` and `nth_rw` were not available in this environment.
- `omega` helps for linear arithmetic, but do not expect it to close nonlinear semiring normalization goals.

## 2) Recursive function proof pattern
- For `let rec` definitions, Lean exposes an internal equation theorem (e.g. `rcaNat.go.eq_1`).
- Use `rw [rcaNat.go.eq_1]` for one-step unfolding.
- Avoid `simp [rcaNat.go]` / `simp [rcaNat.go.eq_1]` blindly: it can loop and hit max recursion depth.

## 3) Algebra normalization strategy without `ring`
- Use `ac_rfl` + explicit lemmas (`Nat.add_mul`, `Nat.mul_add`, `Nat.pow_succ`, `Nat.div_div_eq_div_mul`) to normalize arithmetic.
- For targeted rewriting, use occurrence control:
  - `rw (occs := .pos [1]) [h]`
- Keep “small helper lemmas” for recurring arithmetic transforms (`mod/div` split, shift/pow identities).

## 4) BitVec cast/toNat handling
- `BitVec.cast`/`Eq.mp` terms are often proof-term-sensitive and may not be definitionally equal to the expression you expect.
- `change` may fail if the target is represented with a different cast proof term.
- Reliable approach:
  - prove dedicated helper lemmas in the exact shape needed (e.g. `...toNat` lemmas),
  - use proof-irrelevance for cast proofs when necessary,
  - then simplify to `BitVec.toNat_ofNat`/modulo arithmetic.

## 5) Practical workflow for similar tasks
1. First identify exposed equation lemmas for recursive defs (`#check foo.go.eq_1`).
2. Set up a clean induction invariant on the loop state (`i`, carry, accumulator).
3. Add helper arithmetic lemmas early; prove them independently.
4. Keep BitVec/nat bridge lemmas separate and small (`Bool` <-> `BitVec 1`, concat-toNat).
5. Only integrate into the final theorem after nat-level correctness compiles.

## 6) RCA-specific reusable proof architecture
- Local bit-step correctness (`fullAdd1` in nat form)
- Inductive loop invariant over `go`
- Instantiate at `i=0` for nat-level global correctness
- Bridge to BitVec result/spec via `toNat` and modulo equality
- Close with `BitVec.eq_of_toNat_eq`

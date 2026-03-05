rca.lean contains a model of a ripple carry adder and its specification.
It tries to prove the model complies with its specification. 
This is stated in the theorem rcaTrans_correct. Now please write a proof to replace the `sorry` there and check your proof with `lean rca.lean`. If there is any error, please refine your proof accordingly until you get a correct proof. Record that in each iteration, what you have done in a separate file `llm_proof_process.md`

[Rule 1]: you can add lemmas (theorems) as needed. But you are **NOT** allowed to modify the existing definitions.
[Rule 2]: you are not allowed to add axioms. You can only add theorems. Eventually, all theorems must be proved.
[Rule 3]: when you add a new iteration in `llm_proof_process.md`, also record the date and time (you can access the date and time using `date`)

[Suggestion 1]: Read rca.lean, and try to first structure a path to prove it before you really get started.
[Suggestion 2]: If you conjecture some theorems that you try to prove do not hold, you may check with some concrete numbers.

[Hint 1]: You will need to make an inductive proof.
[Hint 2]: You can first insert the intermediate theorems with sorry and then try to prove them one by one.



import chisel3._
import chisel3.util._

// 1-bit Full Adder
class FullAdder extends Module {
  val io = IO(new Bundle {
    val a   = Input(Bool())
    val b   = Input(Bool())
    val cin = Input(Bool())
    val sum = Output(Bool())
    val cout = Output(Bool())
  })

  // sum = a ^ b ^ cin
  io.sum := io.a ^ io.b ^ io.cin

  // cout = majority(a, b, cin)
  io.cout := (io.a & io.b) | (io.a & io.cin) | (io.b & io.cin)
}

// N-bit Ripple-Carry Adder (parameterized width)
class RippleCarryAdder(val width: Int) extends Module {
  require(width > 0, "width must be > 0")

  val io = IO(new Bundle {
    val a    = Input(UInt(width.W))
    val b    = Input(UInt(width.W))
    val cin  = Input(Bool())        // set to false.B if you don't need carry-in
    val sum  = Output(UInt(width.W))
    val cout = Output(Bool())
  })

  // Carry chain: c(0)=cin, c(i+1)=carry out of bit i
  val c = Wire(Vec(width + 1, Bool()))
  c(0) := io.cin

  val s = Wire(Vec(width, Bool()))

  for (i <- 0 until width) {
    val fa = Module(new FullAdder)
    fa.io.a   := io.a(i)
    fa.io.b   := io.b(i)
    fa.io.cin := c(i)

    s(i)  := fa.io.sum
    c(i + 1) := fa.io.cout
  }

  io.sum  := s.asUInt
  io.cout := c(width)
}


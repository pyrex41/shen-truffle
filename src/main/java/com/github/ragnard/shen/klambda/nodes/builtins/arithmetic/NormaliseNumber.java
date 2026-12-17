package com.github.ragnard.shen.klambda.nodes.builtins.arithmetic;

import com.github.ragnard.shen.klambda.nodes.builtins.BuiltinNode;
import com.github.ragnard.shen.klambda.runtime.Cons;
import com.oracle.truffle.api.CompilerDirectives.TruffleBoundary;
import com.oracle.truffle.api.dsl.Fallback;
import java.util.ArrayList;
import com.oracle.truffle.api.dsl.Specialization;
import com.oracle.truffle.api.nodes.NodeInfo;

/**
 * Maps integral floats, including list elements, to equal integers, leaving other values
 * unchanged. The port's {@code hash} override uses it so that values which
 * are {@code =} (for example {@code 1} and {@code 1.0}) hash alike; the
 * kernel's {@code hash} works on {@code (str X)}, where they differ.
 */
@NodeInfo(shortName = "shen.truffle.normalise-number")
public abstract class NormaliseNumber extends BuiltinNode {
    @Specialization
    public long normalise(long x) {
        return x;
    }

    @Specialization
    public Object normalise(double x) {
        if (x == Math.rint(x) && x >= -0x1p63 && x < 0x1p63) return (long) x;
        return x;
    }

    // hashkey explodes the entire value. Normalise list elements as well as
    // scalar keys, keeping the original list intact and walking long tails iteratively.
    @Specialization
    @TruffleBoundary
    public Object normalise(Cons list) {
        var cells = new ArrayList<Cons>();
        Object tail = list;
        while (tail instanceof Cons cell && cell != Cons.EMPTY) {
            cells.add(cell);
            tail = cell.tl;
        }
        if (tail instanceof Double number) tail = normalise(number.doubleValue());
        for (int i = cells.size() - 1; i >= 0; --i) {
            Cons cell = cells.get(i);
            Object head = cell.hd;
            if (head instanceof Double number) head = normalise(number.doubleValue());
            else if (head instanceof Cons nested) head = normalise(nested);
            tail = head == cell.hd && tail == cell.tl ? cell : new Cons(head, tail);
        }
        return tail;
    }

    @Fallback
    public Object other(Object x) {
        return x;
    }
}

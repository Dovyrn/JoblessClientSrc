package dev.dov.jobless.client.util.impl.useful;

public class KeyPair<F,S> extends Pair<F,S>{
    public KeyPair(F first, S second) {
        super(first, second);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Pair<?,?>)) return false;
        return first.equals(obj);
    }

    @Override
    public int hashCode() {
        return first.hashCode();
    }
}

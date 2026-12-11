package org.gawainli.demo.sample1;

class Molecule {
    String name;
    int count;

    Molecule(String name, int count) {
        this.name = name;
        this.count = count;
    }

    @Override
    public String toString() {
        return name + "^" + count;
    }
}
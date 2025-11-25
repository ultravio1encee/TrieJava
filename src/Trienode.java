class Trienode {
    Trienode[] children;
    boolean word_end;

    public Trienode() {
        children=new Trienode[32];
        word_end=false;
    }
}
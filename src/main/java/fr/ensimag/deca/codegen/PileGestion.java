package fr.ensimag.deca.codegen;

public final class PileGestion{
    private int cur = 0;
    private int max = 0;

    public void pushpile(){
        cur++;
        if(cur >max){
            max = cur;
        }
    }

    public void poppile(){
        cur--;
    }

    public int getMax(){
        return max;
    }

    public void init(){
        max =0;
        cur =0;
    }
}
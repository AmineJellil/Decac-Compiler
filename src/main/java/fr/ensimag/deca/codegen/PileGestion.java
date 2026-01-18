package fr.ensimag.deca.codegen;

/**
 * Class pour la gestion de la pile lors de la generation de code.
 *
 * @author gl55
 * @date 01/01/2026
 */
public final class PileGestion{
    private int cur = 0;
    private int max = 0;
    private int gbOffset = 1;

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

    public int getGb(){
        return gbOffset;
    }

    public void incrementGb(int n){
        gbOffset += n;
    }

    public void add(int n) {
        cur += n;
        if (cur > max) max = cur;
    }
    public void sub(int n) {
        cur -= n;
    }

}
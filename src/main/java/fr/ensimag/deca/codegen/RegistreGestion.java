package fr.ensimag.deca.codegen;

import java.util.ArrayList;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.instructions.POP;
import fr.ensimag.ima.pseudocode.instructions.PUSH;

public final class RegistreGestion{
    private int limit;
    PileGestion Pg;
    DecacCompiler compiler;

    private ArrayList<GPRegister> vide;
    private ArrayList<GPRegister> pile;
    public RegistreGestion(int limit,PileGestion Pg,DecacCompiler compiler) {
        this.limit = limit;
        this.Pg = Pg;
        this.compiler = compiler;

        vide = new ArrayList<>();
        pile = new ArrayList<>();
        for(int i = 2; i<limit;i++){
            
            vide.add(Register.getR(i));
        }
    }

    public GPRegister getRegistre(){
        if(!vide.isEmpty()){
            return vide.remove(vide.size()-1);
        }

        GPRegister tmp = Register.getR(2);
        compiler.addInstruction(new PUSH(tmp));
        Pg.pushpile();
        pile.add(tmp);
        return tmp;
    }

    public void freeRegistre(GPRegister r){
        if(!pile.isEmpty() && r.equals(pile.get(pile.size()-1))){
            pile.remove(pile.size()-1);
            compiler.addInstruction(new POP(r));
            Pg.poppile();
            vide.add(r);
        }else{
            int num = r.getNumber();
            if (num >= 2 && num < limit) {
                vide.add(r);
            }
        }
    }

    public int getLimit() { return limit; }
}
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

    private int courant;
    public RegistreGestion(int limit,PileGestion Pg,DecacCompiler compiler) {
        this.limit = limit;
        this.Pg = Pg;
        this.compiler = compiler;

        this.courant = 2;
    }

    public GPRegister getRegistre(){
        if (courant < limit) {
            GPRegister r = Register.getR(courant);
            courant++;
            return r;
        }
        GPRegister r = Register.getR(limit - 1);
        compiler.addInstruction(new PUSH(r));
        Pg.pushpile();                        
        courant++;
        return r;
    }

    public void freeRegistre(GPRegister r){
        courant--;
        if (courant >= limit) {
            compiler.addInstruction(new POP(Register.getR(limit - 1)));
            Pg.poppile();
        }
    }

    public int getLimit() { return limit; }
}
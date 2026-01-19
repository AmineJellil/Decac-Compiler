package fr.ensimag.deca.codegen;

import java.util.ArrayList;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.instructions.POP;
import fr.ensimag.ima.pseudocode.instructions.PUSH;

/**
 * Class pour l'allocation et la liberation des registres.
 *
 * @author gl55
 * @date 01/01/2026
 */
public final class RegistreGestion{
    private int limit;
    PileGestion Pg;
    DecacCompiler compiler;
    private int maxUsed = 1;

    private int courant;
    public RegistreGestion(int limit,PileGestion Pg,DecacCompiler compiler) {
        this.limit = limit;
        this.Pg = Pg;
        this.compiler = compiler;

        resetForMethod();
    }

    public void resetForMethod() {
        this.courant = 2;
        this.maxUsed = 1;
    }

    public int getNbSavedUsed() {
        return Math.max(0, maxUsed - 1);
    }

    public int getMaxUsedIndex() {
        return maxUsed;
    }

    public GPRegister getRegistre(){
        if (courant < limit) {
            GPRegister r = Register.getR(courant);
            maxUsed = Math.max(maxUsed, courant);
            courant++;
            return r;
        }
        GPRegister r = Register.getR(limit - 1);
        maxUsed = Math.max(maxUsed, courant);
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
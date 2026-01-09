package fr.ensimag.deca.codegen;

import java.util.ArrayList;

import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Register;

public final class RegistreGestion{
    private int limit;
    PileGestion Pg;

    private ArrayList<GPRegister> vide;
    private ArrayList<GPRegister> pleine;
    public RegistreGestion(int limit,PileGestion Pg) {
        this.limit = limit;
        this.Pg = Pg;

        vide = new ArrayList<>();
        pleine = new ArrayList<>();
        for(int i = 2; i<limit;i++){
            vide.add(Register.getR(i));
        }
    }

     
}
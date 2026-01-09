package fr.ensimag.deca.codegen;

import fr.ensimag.ima.pseudocode.Label;

public final class LabelGestion{
    private int n = 0;

    public Label create(String nom){
        n++;
        return new Label("lable"+n+"_"+nom);
    }
}
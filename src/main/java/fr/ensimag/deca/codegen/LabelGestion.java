package fr.ensimag.deca.codegen;

import fr.ensimag.ima.pseudocode.Label;

/**
 * Class pour generation des Labels.
 *
 * @author gl55
 * @date 01/01/2026
 */
public final class LabelGestion{
    private int n = 0;

    public Label create(String nom){
        n++;
        return new Label("lable"+n+"_"+nom);
    }
}
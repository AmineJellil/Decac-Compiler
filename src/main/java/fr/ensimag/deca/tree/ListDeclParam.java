package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.deca.context.Signature;
import java.util.Iterator;
import fr.ensimag.deca.context.Type;

/**
 * List of class method parameters declarations.
 *
 * @author gl55
 * @date 13/01/2026
 */
public class ListDeclParam extends TreeList<AbstractDeclParam> {

    @Override
    public void decompile(IndentPrintStream s) {
        //throw new UnsupportedOperationException("Not yet implemented");
        Iterator<AbstractDeclParam> it = this.iterator();
        while (it.hasNext()) {
            it.next().decompile(s);
            if (it.hasNext()) {
                s.print(", ");
            }
        }
    }

    /**
     * Commentaire a refaire
     * Implements non-terminal "list_decl_param" of [SyntaxeContextuelle] in pass
     * 2
     *
     * @param compiler contains the "env_types" attribute
     */
    Signature verifyListDeclParam(DecacCompiler compiler) throws ContextualError {
        //throw new UnsupportedOperationException("not yet implemented");
        Signature sig = new Signature();
        for (AbstractDeclParam p : getList()){
            Type paramType = p.verifyDeclParam(compiler);
            sig.add(paramType);
        }
        return sig;

    }

    void verifyListDeclParamBody(DecacCompiler compiler,EnvironmentExp localEnv) throws ContextualError {
        //throw new UnsupportedOperationException("not yet implemented");
        for (AbstractDeclParam p : getList()) {
            p.verifyDeclParamBody(compiler, localEnv);
        }

    }

    void codeGenListDeclParam(DecacCompiler compiler) {
        //throw new UnsupportedOperationException("not yet implemented");
        int index = 1;
        for (AbstractDeclParam p : getList()) {
            p.codeGenDeclParam(compiler, index);
            index++;
        }
    }

}

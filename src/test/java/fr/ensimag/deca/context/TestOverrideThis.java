
package fr.ensimag.deca.context;

import fr.ensimag.deca.CompilerOptions;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.syntax.DecaLexer;
import fr.ensimag.deca.syntax.DecaParser;
import fr.ensimag.deca.tree.AbstractProgram;

import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TestOverrideThis {

    @Test
    public void testSimpleClass() throws Exception {
        String source =
        "class A {\n" +
        "  protected int z;\n" +
        "  int get(){return z;}\n" +
        "}\n" +
        "class B extends A {\n" +
        "  int get() { return this.z + 5; }\n" +
        "}\n";

        DecacCompiler compiler = new DecacCompiler(new CompilerOptions(), null);

        DecaLexer lexer = new DecaLexer(CharStreams.fromString(source));
        lexer.setDecacCompiler(compiler);

        CommonTokenStream tokens = new CommonTokenStream(lexer);
        DecaParser parser = new DecaParser(tokens);
        parser.setDecacCompiler(compiler);

        AbstractProgram program = parser.parseProgramAndManageErrors(System.err);

        program.verifyProgram(compiler);

        assertNotNull(program);
    }
}

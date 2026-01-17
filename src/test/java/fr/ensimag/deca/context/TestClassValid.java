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

public class TestClassValid {

    @Test
    public void testSimpleClass() throws Exception {
        String source =
            "class A {\n" +
            "   int x;\n" +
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

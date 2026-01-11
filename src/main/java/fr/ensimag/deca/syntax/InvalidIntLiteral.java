package fr.ensimag.deca.syntax;

import org.antlr.v4.runtime.ParserRuleContext;

/**
 * Syntax error for a literal (INT or FLOAT) that are rounded up
 * to infinity or down to zero.
 * ref : page 54 du poly
 *
 * @author gl55
 * @date 01/01/2026
 */
public class InvalidIntLiteral extends AbstractInvalidLiteral {

    public InvalidIntLiteral(DecaParser recognizer, ParserRuleContext ctx) {
        super(recognizer, ctx);
    }

    @Override
    public String getMessage() {
            return "Integer literal cannot be represented as a positive signed 32-bit integer.";
    }
}

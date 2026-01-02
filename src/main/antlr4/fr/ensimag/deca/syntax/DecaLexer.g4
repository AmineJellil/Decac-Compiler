lexer grammar DecaLexer;

options {
   language=Java;
   // Tell ANTLR to make the generated lexer class extend the
   // the named class, which is where any supporting code and
   // variables will be placed.
   superClass = AbstractDecaLexer;
}

@members {
}

// Deca lexer rules.
//DUMMY_TOKEN: .; // A FAIRE : Règle bidon qui reconnait tous les caractères.
                // A FAIRE : Il faut la supprimer et la remplacer par les vraies règles.
COMMENT : ('/*' .*? '*/' | '//' ~[\r\n]*){ skip(); } ;
PRINTLN : 'println' ;
PRINTLNX : 'printlnx' ;
PRINT : 'print' ;
PRINTX : 'printx' ;
OPARENT : '(' ;
CPARENT : ')' ;
OBRACE : '{' ;
CBRACE : '}' ;
SEMI : ';' ;
EOL : '\n' { skip(); } ;
COMMA : ',' ;
EQUALS : '=' ;
WHILE : 'while';
RETURN : 'return';
IF : 'if';
ELSE : 'else';
OR : '||';
AND : '&&';
EQEQ : '==';
NEQ : '!=';
LEQ : '<=';
GEQ : '>=';
GT : '>';
LT : '<';
INSTANCEOF : 'instanceof';
PLUS : '+';
MINUS : '-';
TIMES : '*';
SLASH : '/';
PERCENT : '%';
EXCLAM : '!';
DOT : '.';
READINT : 'readInt';
READFLOAT : 'readFloat';
NEW : 'new';
TRUE : 'true';
FALSE : 'false';
THIS : 'this';
NULL : 'null';
CLASS : 'class';
EXTENDS : 'extends';
PROTECTED : 'protected';
ASM : 'asm';
fragment LETTER : ('a' .. 'z') | ('A' .. 'Z') ;
fragment DIGIT : '0' .. '9';
IDENT : (LETTER | '$' | '_')(LETTER | DIGIT | '$' | '_')* ;
fragment STRING_CAR : ~["\\\r\n] ;
STRING : '"' ( STRING_CAR | '\\"' | '\\\\' )* '"' { setText(getText().substring(1, getText().length()-1)); };
MULTI_LINE_STRING : '"' (STRING_CAR + EOL + '\\"' + '\\\\')*'"' ;
fragment POSITIVE_DIGIT : '1' ..  '9';
INT :'0' | POSITIVE_DIGIT DIGIT*;
fragment NUM : DIGIT+;
fragment SIGN : '+' | '-' | '_';
fragment EXP : ('E' + 'e') SIGN NUM ;
fragment DEC : NUM '.' NUM ;
fragment FLOATDEC : (DEC | DEC EXP) ('F' | 'f' | '_') ;
fragment DIGITHEX : ('0' .. '9') | ('A' .. 'F') | ('a' .. 'f') ;
fragment NUMHEX: DIGITHEX+ ;
fragment FLOATHEX : ('0x' | '0X') NUMHEX '.' NUMHEX ('P' | 'p') SIGN NUM ('F' | 'f' | '_');
FLOAT : FLOATDEC | FLOATHEX;

ESPACE : ' ' { skip(); } ;

fragment FILENAME : (LETTER | DIGIT | '.' | '-' | '_')+ ;
INCLUDE : '#include' (' ')*'"' FILENAME '"' { String t = getText();
      int a = t.indexOf('"') + 1;
      int b = t.lastIndexOf('"');
      doInclude(t.substring(a, b));};

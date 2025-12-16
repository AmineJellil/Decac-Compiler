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
PRINT : 'println' ;
OPARENT : '(' ;
CPARENT : ')' ;
OBRACE : '{' ;
CBRACE : '}' ;
SEMI : ';' ;
EOL : '\n' ;
fragment LETTER : ('a' .. 'z') | ('A' .. 'Z') ; 
fragment DIGIT : '0' .. '9';
IDENT : (LETTER | '$' | '_')(LETTER | DIGIT | '$' | '_')* ;
fragment STRING_CAR : ~["\\\r\n] ;
STRING : '"' ( STRING_CAR | '\\"' | '\\\\' )* '"' ;
MULTI_LINE_STRING : '"' (STRING_CAR + EOL + '\\"' + '\\\\')*'"' ;

fragment NUM : DIGIT+;
fragment SIGN : '+' | '-' | '_';
fragment EXP : ('E' + 'e') SIGN NUM ;
fragment DEC : NUM '.' NUM ;
fragment FLOATDEC : (DEC | DEC EXP) ('F' | 'f' | '_') ;
fragment DIGITHEX : ('0' .. '9') | ('A' .. 'F') | ('a' .. 'f') ;
fragment NUMHEX: DIGITHEX+ ;
fragment FLOATHEX : ('0x' | '0X') NUMHEX '.' NUMHEX ('P' | 'p') SIGN NUM ('F' | 'f' | '_');
fragment FLOAT : FLOATDEC | FLOATHEX;

ESPACE : ' ';

fragment FILENAME : (LETTER | DIGIT | '.' | '-' | '_')+ ;
INCLUDE : '#include' (' ')*'"' FILENAME '"' { String t = getText();
      int a = t.indexOf('"') + 1;
      int b = t.lastIndexOf('"');
      doInclude(t.substring(a, b));};

grammar IfStatement;

// Grammar for the if / if-else compiler project.
// Handles simple if, if-else, and nested if-else statements, with
// assignment and arithmetic statements inside the blocks.

// ==== PARSER RULES ====

// starting point - one statement then end of input
program
    : statement EOF
    ;

// a statement is either a simple if or an if with else
statement
    : IF LPAREN condition RPAREN LBRACE block RBRACE                          # simpleIf
    | IF LPAREN condition RPAREN LBRACE block RBRACE ELSE LBRACE block RBRACE # ifElse
    ;

// what goes inside the braces
// can be one stmt, multiple stmts, or even another if (nesting)
block
    : stmt SEMI block   // more than one statement
    | stmt SEMI         // just one statement
    | statement         // nested if or if-else inside
    ;

// a single statement - assignment or arithmetic
stmt
    : ID ASSIGN NUM        // like: y = 1
    | ID ASSIGN ID OP ID   // like: z = x + y
    ;

// the condition part inside the if(...)
condition
    : ID RELOP ID    // comparing two variables like x > y
    | ID RELOP NUM   // comparing variable to number like x > 5
    ;


// ==== LEXER RULES (tokens) ====

// keywords
IF   : 'if' ;
ELSE : 'else' ;

// brackets and punctuation
LPAREN : '(' ;
RPAREN : ')' ;
LBRACE : '{' ;
RBRACE : '}' ;
SEMI   : ';' ;
ASSIGN : '=' ;

// NOTE: multi-char operators have to come before single-char ones
// otherwise == would be matched as two separate = signs
RELOP : '==' | '!=' | '<=' | '>=' | '<' | '>' ;
OP    : '+' | '-' | '*' | '/' ;

// only x y z are valid variable names (per project spec)
ID  : [xyz] ;

// single digit numbers only
NUM : [0-9] ;

// skip spaces, tabs, newlines
WS : [ \t\r\n]+ -> skip ;

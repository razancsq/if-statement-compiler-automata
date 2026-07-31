# If Statement Compiler Using Finite Automata and Formal Grammar

A compiler component for if statements in a C-like language. The project applies
formal language theory and automata theory to recognize simple if, if-else, and
nested if-else statements, including assignment and arithmetic statements inside
the blocks.

The language is defined formally with a deterministic finite automaton (DFA) for
the simple if and if-else forms, and with a context-free grammar for the full
language, including nested if-else statements. A lexical analyzer and a syntax
analyzer are implemented with ANTLR 4, based on the grammar in `IfStatement.g4`.

Full technical documentation, including the automaton definition, the grammar
production rules, and derivation examples, is available in `docs/report.pdf`.

## Overview

| Item | Description |
|---|---|
| Language | If statements in a C-like language: simple if, if-else, nested if-else |
| Statements inside blocks | Assignment (`y = 1;`), arithmetic assignment (`z = x + y;`), nested if / if-else |
| Conditions | Variable compared to a variable or to a number, using a relational operator |
| Variable names | `x`, `y`, `z` only |
| Numeric constants | Single digits, `0` to `9` |
| Formal models | Deterministic finite automaton (simple if / if-else) and a context-free grammar (full language, including nesting) |
| Implementation | ANTLR 4 grammar, generated lexer and parser, Java command line driver |
| Build tool | Maven |

## Language constructs

| Form | Example |
|---|---|
| Simple if | `if (x > 5) { y = 1; }` |
| If-else | `if (x > 5) { y = 1; } else { z = x + y; }` |
| Nested if-else | `if (x > 5) { if (y < 9) { z = 1; } else { z = 2; } } else { z = 0; }` |
| Multiple statements in a block | `if (x > 5) { y = 1; z = x + y; }` |

Relational operators accepted in a condition: `<`, `>`, `==`, `!=`, `<=`, `>=`.
Arithmetic operators accepted in a statement: `+`, `-`, `*`, `/`.

## Project layout

| Path | Contents |
|---|---|
| `pom.xml` | Maven build definition |
| `src/main/antlr4/ifstatement/` | ANTLR grammar (`IfStatement.g4`) |
| `src/main/java/ifstatement/` | Command line driver (`Main.java`) |
| `samples/` | Example input files, valid and invalid |
| `docs/report.pdf` | Technical report: DFA, grammar, and analysis |

## Building

The project is built with Maven. The ANTLR grammar is compiled into a lexer
and a parser automatically during the build; no manual code generation step
or IDE-specific library setup is required.

```
mvn package
```

This produces `target/if-statement-compiler-automata-1.0.0-jar-with-dependencies.jar`,
a runnable jar with the ANTLR runtime bundled in.

## Running

```
java -jar target/if-statement-compiler-automata-1.0.0-jar-with-dependencies.jar samples/valid-if-else.txt
```

The program prints the token stream produced by the lexical analyzer, the
parse tree produced by the syntax analyzer when the input is valid, and a
final result of either `ACCEPTED` or `REJECTED`. On a syntax error it reports
the line, column, and a description of the problem.

## Sample inputs

| File | Expected result |
|---|---|
| `samples/valid-simple-if.txt` | ACCEPTED, simple if |
| `samples/valid-if-else.txt` | ACCEPTED, if-else |
| `samples/valid-nested-if-else.txt` | ACCEPTED, nested if-else |
| `samples/valid-multi-statement.txt` | ACCEPTED, multiple statements in a block |
| `samples/invalid-missing-parens.txt` | REJECTED, condition not enclosed in parentheses |
| `samples/invalid-missing-semicolon.txt` | REJECTED, missing statement terminator |
| `samples/invalid-else-without-if.txt` | REJECTED, `else` with no preceding `if` |

## Building without Maven

`mvn package` downloads the ANTLR plugin and runtime from Maven Central on
first use. On a network that blocks access to `repo.maven.apache.org` (a
restrictive campus or corporate proxy, for example), that download fails and
the build cannot proceed, regardless of whether the project itself is
correct. In that case, generate and compile the sources directly with a
standalone ANTLR jar instead:

```
# 1. Download the ANTLR complete jar (tool + runtime in one file)
#    from https://www.antlr.org/download/antlr-4.13.1-complete.jar

# 2. Generate the lexer and parser from the grammar
cd src/main/antlr4/ifstatement
java -jar antlr-4.13.1-complete.jar -visitor -package ifstatement -o ../../../../antlr-out/ifstatement IfStatement.g4
cd ../../../..

# 3. Compile the generated sources together with Main.java
javac -cp antlr-4.13.1-complete.jar -d antlr-out/classes antlr-out/ifstatement/*.java src/main/java/ifstatement/Main.java

# 4. Run it
java -cp antlr-out/classes:antlr-4.13.1-complete.jar ifstatement.Main samples/valid-if-else.txt
```

This produces the same lexer, parser, and program behavior as `mvn package`;
only the way the ANTLR jar is obtained differs. `antlr-out/` is a scratch
directory for this manual build and is excluded from the repository.

## Requirements

| Tool | Minimum version |
|---|---|
| Java | 17 |
| Maven | 3.6 (not needed for the manual build above) |

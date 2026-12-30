A tree-walking interpreter for **Lox**, a small dynamically-typed scripting
language. Source code is scanned into tokens, parsed into an abstract syntax
tree, and then executed by walking that tree directly

```
source ──▶ Scanner ──▶ tokens ──▶ Parser ──▶ AST ──▶ Interpreter ──▶ output
```

## Requirements

- A JDK (`javac` / `java` on your `PATH`)
- `make`

## Building & running

The `Makefile` wraps the common commands:

```sh
make            # compile src/*.java into build/
make run        # start the interactive REPL
make run FILE=test.lox   # run a Lox script
make clean      # remove the build/ directory
```

In the REPL, type one line at a time:

```
> var greeting = "hello";
> print greeting + " world";
hello world
```

Or run a file (see `test.lox` for a working example):

```sh
make run FILE=test.lox
```

## Language features implemented so far

- **Expressions**: arithmetic (`+ - * /`), comparison (`< <= > >=`),
  equality (`== !=`), unary (`-`, `!`), grouping with parentheses, and
  string concatenation.
- **Ternary operator**: `condition ? thenValue : elseValue` (an extension
  beyond the base language).
- **Literals**: numbers, strings, `true`, `false`, `nil`.
- **Statements**: expression statements and `print`.
- **Variables**: declaration with `var`, lookup, and assignment, backed by an
  `Environment` that stores bindings.

```lox
var a = 1;
var b = 2;
b = a = 5;        // assignment is an expression and chains right-to-left
print a + b;      // 10

var greeting = "hello";
greeting = greeting + " world";
print greeting;   // hello world
```

Keywords such as `if`, `while`, `for`, `fun`, and `class` are recognized by the
scanner but control flow, functions, and classes are **not yet implemented** in
the parser and interpreter.

## Project layout

| Path | Purpose |
|------|---------|
| `src/Lox.java` | Entry point: REPL, file runner, and error reporting |
| `src/Scanner.java` | Turns source text into a list of `Token`s |
| `src/Token.java`, `src/TokenType.java` | Token representation and the token enum |
| `src/Parser.java` | Recursive-descent parser producing `Stmt`/`Expr` trees |
| `src/Expr.java`, `src/Stmt.java` | AST node classes (generated — see below) |
| `src/Interpreter.java` | Walks the AST and evaluates it |
| `src/Environment.java` | Variable storage and lookup |
| `tool/GenerateAst.java` | Code generator for the AST classes |

### Regenerating the AST

`Expr.java` and `Stmt.java` are **generated**, not hand-written. Each AST node
follows the Visitor pattern, and the node definitions live in
`tool/GenerateAst.java`. To change the set of nodes, edit that file and run:

```sh
make ast        # regenerates src/Expr.java and src/Stmt.java
```

This project follows Robert Nystrom's book
[*Crafting Interpreters*](https://craftinginterpreters.com/), which builds the
`jlox` tree-walking interpreter chapter by chapter. 

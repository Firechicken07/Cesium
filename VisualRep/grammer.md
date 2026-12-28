# Language Grammar

`[X]` is a nonterminal  
`*` means zero or more  
`ε` means empty  
`|` separates alternatives  
`?` means if nonterminal is empty, the type will be implied by the expression  
Other symbols are literal.

## Program and statements

```text
[Program] → [Stmt]*

[Stmt] → leave([Expr]);
       | let [Ident] :[Type]?= [Expr];
       | let [Ident][] :[Type]?= [integer >= 0]
       | let [Type]* [Ident] :[Type]?= [Expr]
       | let [Type] [Ident] := [Ident]([Param])*
       | [Ident] :[Type]?= [Expr]
       | [Ident]([Param]*) -> [ReturnType] [Scope]
       | [Type] [Ident] = [Ident]([Param])*;
       | if([Expr]) [Scope] [IfPred]
       | While [ConditExpr] [Scope]
       | for([Stmt]; [Expr]; [Stmt];) [Scope]
       | break;
       | print("Formmated String", [Expr]*)
       | return [Type];

[Param] → [Type] [Ident]
        | [Term]
        | ε

[ReturnType] → [Type]
             | ε

[Scope] → [Stmt]*

[IfPred] → elif([Expr]) [Scope] [IfPred]
         | else [Scope]
         | ε
```

## Expressions

```text
[Expr] → [Term]
       | [BinaryExpr]
       | [ConditExpr]
       | [Ident]([Param])*;

[BinaryExpr] → [Expr] + [Expr]                  (precedence 1)
             | [Expr] - [Expr]                  (precedence 1)
             | [Expr] * [Expr]                  (precedence 2)
             | [Expr] / [Expr]                  (precedence 2)

[ConditExpr] → [Expr] > [Expr]                  (precedence 0)
             | [Expr] >= [Expr]                 (precedence 0)
             | [Expr] < [Expr]                  (precedence 0)
             | [Expr] <= [Expr]                 (precedence 0)
             | [Expr] == [Expr]                 (precedence 0)
             | [Expr] != [Expr]                 (precedence 0)
             | [ConditExpr] && [ConditExpr]     (precedence 1)
             | [ConditExpr] || [ConditExpr]     (precedence 2)

[Term] → [Ident]
       | [integer]
       | [Expr]

[Type] → void
       | integer
```

## Notes

- Identifiers are any strings that start with a letter.
- All integers are 64 bits.

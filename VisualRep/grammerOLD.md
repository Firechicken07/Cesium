$$
\begin{align}
    [\text{program}] &\to [\text{Stmt}]^*
    \\
    [\text{Stmt}] &\to 
    \begin{cases}
        \text{leave}(\text{Expr});
        \\
        \text{let Ident } :\text{[Type]}?= [\text{Expr}];
        \\
        \text{let Ident[] :\text{[Type]}?= [integer >= 0]}
        \\
        \text{let [type]* Ident :\text{[Type]}?= [\text{expr}]}
        \\
        \text{let [Type] Ident := Ident([Param])}^*
        \\
        \text{Ident} \ :\text{[Type]}?= [\text{Expr}]
        \\
        \text{Ident([Param]*)} \to \text{Return[Type]}[\text{Scope}]
        \\
        \text{[Type] Ident = Ident([Param])}^*;
        \\
        \text{if(Expr)}[\text{Scope}][\text{IfPred}]
        \\
        \text{While[ConditExpr][Scope]}
        \\
        \text{for([Stmt]; [Expr]; [Stmt];) [Scope]}
        \\
        \text{break};
        \\
        \text{print("FString",[expr]*)}
        \\
        \text{return [Type]};
    \end{cases}
    \\
    [\text{Param}] &\to 
    \begin{cases}
        \text{[Type] ident}
        \\
        \text{[Term]}
        \\
        \epsilon
    \end{cases}
    \\
    [\text{ReturnType}] &\to
    \begin{cases}
    \text{[type]}
    \\
    \epsilon
    \\
    \end{cases}
    \\

    \text{[Scope]} &\to 
     \begin{cases}
        \text{[Stmt]}^*
     \end{cases}
    \\
    [\text{IfPred}] &\to 
    \begin{cases}
        \text{elif(Expr)}[\text{Scope}][\text{IfPred}]
        \\
        \text{else[Scope]}
        \\
        \epsilon
    \end{cases}
    \\
    [\text{Expr}] &\to 
    \begin{cases}
        \text{[Term]}
        \\
        \text{[BinaryExpr]}
        \\
        \text{[ConditExpr]}
        \\
        \text{Ident([Param])}^*;
    \end{cases}
    \\
    
    [\text{BinaryExpr}] 
    &\to \begin{cases}
        \text{[Expr] + [Expr]} & \text{precedence 1}
        \\
        \text{[Expr] - [Expr]} & \text{precedence 1}
        \\
        \text{[Expr] * [Expr]} & \text{precedence 2}
        \\
        \text{[Expr] / [Expr]} & \text{precedence 2}
        
        
    \end{cases}
    \\
    [\text{ConditEpxr}] 
     &\to \begin{cases}
        \text{[Expr] > [Expr]} & \text{precedence 0}
        \\
        \text{[Expr] >= [Expr]} & \text{precedence 0}
        \\
        \text{[Expr] < [Expr]} & \text{precedence 0}
        \\
        \text{[Expr] <= [Expr]} & \text{precedence 0}
        \\
        \text{[Expr] == [Expr]} & \text{precedence 0}
        \\
        \text{[Expr] != [Expr]} & \text{precedence 0}
        \\
        \text{[ConditEpxr] \&\& [ConditEpxr]} & \text{precedence 1}
        \\
        \text{[ConditEpxr] || [ConditEpxr]} & \text{precedence 2}
      \end{cases}
    \\
    [\text{Term}]
     &\to \begin{cases}
        \text{ident}
        \\
        \text{integer}
        \\
        \text{[Expr]}
        \\
     \end{cases}
     \\
     [\text{Type}] &\to
     \begin{cases}
        \text{void}
        \\
        \text{integer}
     \end{cases}
     \\

    \text{Idents are any Strings that start with letter}
    \\
    \text{All integers are 64 bits}

\end{align}
$$
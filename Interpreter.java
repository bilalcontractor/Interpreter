public class Interpreter implements Expr.Visitor<Object> {
    @Override
    public Object visitLiteralExpr(Expr.Literal expr) {
        return expr.value;
    }

    @Override 
    public Object visitGroupingExpr(Expr.Grouping expr) {
        return evaluate(expr.expression);
    }

    @Override 
    public Object visitUnaryExpr(Expr.Unary expr) {
        Object right = evaluate(expr.right);

        if (expr.operator.type == TokenType.MINUS) {
            return -(double) right;
        } else if (expr.operator.type == TokenType.BANG) {
            return !isTruthy(right);
        }

        return null;
    }

    @Override 
    public Object visitBinaryExpr(Expr.Binary expr) {
        Object left = evaluate(expr.left);
        Object right = evaluate(expr.right);

        switch (expr.operator.type) {
            case MINUS: 
                return (double)left - (double)right;
            case PLUS: 
                if (left instanceof Double && right instanceof Double) {
                    return (double)left + (double)right;
                } else if (left instanceof String && right instanceof String) {
                    return String.valueOf(left) + String.valueOf(right);
                }
                break; // no reason to continue, plus cannot be acted upon
            case SLASH: 
                return (double)left / (double)right;
            case STAR: 
                return (double)left * (double)right;
            case BANG_EQUAL:
                return !left.equals(right);
            case EQUAL_EQUAL:
                return left.equals(right);
            case LESS: 
                return (double) left < (double)right;
            case LESS_EQUAL:
                return (double)left <=(double)right;
            case GREATER:
                return (double)left > (double)right;
            case GREATER_EQUAL:
                return (double)left >= (double)right;
            case COMMA:
                return right;
        }
        return null;
    }

    @Override 
    public Object visitTernaryExpr(Expr.Ternary expr) {
        Object condition = evaluate(expr.condition);

        // Only evaluate the branch that is selected
        if (isTruthy(condition)) {
            return evaluate(expr.thenBranch);
        }
        return evaluate(expr.elseBranch);
    }


    private Object evaluate(Expr expr) {
        return expr.accept(this);
    }

    private boolean isTruthy(Object object) {
        if (object == null) return false;
        if (object instanceof Boolean) return (boolean) object;
        return true;
    }

    private boolean isEqual(Object a, Object b) {
        if (a == null && b == null) return true;
        if (a == null) return false;

        return a.equals(b);
    } 
}

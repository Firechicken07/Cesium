#include "value.h"

int matches(Value a, Value b, ValueType v);

Value value_integer(long long n){
    return (Value) { 
        .type = TYPE_INT,
        .data.integer = n
    };
}
Value value_double(double n){
    return (Value) { 
        .type = TYPE_DOUBLE,
        .data.decimal = n
    };
}
Value value_add(Value a, Value b){
    if(matches(a,b, TYPE_INT)){
        return value_integer(a.data.integer + b.data.integer);
    }

    return (Value){
        .type = TYPE_NIL,
        .data.integer = -1
    };
}
Value value_sub(Value a, Value b){
    if(matches(a,b, TYPE_INT)){
        return value_integer(a.data.integer - b.data.integer);
    }

    return (Value){
        .type = TYPE_NIL,
        .data.integer = -1
    };
}
Value value_div(Value a, Value b){
    if(matches(a,b, TYPE_INT)){
        return value_integer(a.data.integer / b.data.integer);
    }

    return (Value){
        .type = TYPE_NIL,
        .data.integer = -1
    };
}
Value value_mult(Value a, Value b){
    if(matches(a,b, TYPE_INT)){
        return value_integer(a.data.integer * b.data.integer);
    }

    return (Value){
        .type = TYPE_NIL,
        .data.integer = -1
    };
}
int value_as_integer(Value v){
    if(v.type != TYPE_INT){
        return -1;
    }
    else{
        return v.data.integer;
    }
}
int value_gt(Value a, Value b){
    if(matches(a,b, TYPE_INT)){
        return a.data.integer > b.data.integer;
    }    
}
int value_gte(Value a, Value b){
    if(matches(a,b, TYPE_INT)){
        return a.data.integer >= b.data.integer;
    }    
}
int value_lt(Value a, Value b){
    if(matches(a,b, TYPE_INT)){
        return a.data.integer < b.data.integer;
    }    
}
int value_lte(Value a, Value b){
    if(matches(a,b, TYPE_INT)){
        return a.data.integer <= b.data.integer;
    }    
}
int value_eq(Value a, Value b){
    if(matches(a,b, TYPE_INT)){
        return a.data.integer == b.data.integer;
    }    
}
int value_neq(Value a, Value b){
    if(matches(a,b, TYPE_INT)){
        return a.data.integer != b.data.integer;
    }    
}


int matches(Value a, Value b, ValueType v){
    return (a.type == b.type) && (a.type == v);
}
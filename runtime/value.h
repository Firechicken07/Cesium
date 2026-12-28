#pragma once
typedef enum {
    TYPE_NIL,
    TYPE_BOOL,
    TYPE_INT,
    TYPE_FLOAT,
    TYPE_DOUBLE,
    TYPE_STRING,
    TYPE_POINTER
} ValueType;
typedef struct{
    ValueType type;

    union{
        int boolean;
        long long integer;
        double decimal;
        char* string;
        void* object;
    }data;
      /* data */
}Value;


int value_as_integer(Value v);
Value value_integer(long long n);
Value value_double(double n);
Value value_add(Value a, Value b);
Value value_sub(Value a, Value b);
Value value_div(Value a, Value b);
Value value_mult(Value a, Value b);
int value_gt(Value a, Value b);
int value_gte(Value a, Value b);
int value_lt(Value a, Value b);
int value_lte(Value a, Value b);
int value_neq(Value a, Value b);
int value_eq(Value a, Value b);


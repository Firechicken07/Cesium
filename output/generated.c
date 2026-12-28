#include <stdlib.h>
#include <stdio.h>
#include "../runtime/value.h"
int main(){
Value x = value_integer(1);
printf("Hello World %d, %d\n",value_as_integer(x),5);
printf("Hello World");
exit(1);
}

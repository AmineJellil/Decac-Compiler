#!/bin/sh
for i in ./src/test/deca/context/valid/sans_objet/*.deca
do
echo "$i"
./src/main/bin/decac "$i" -p
done
for i in ./src/test/deca/context/invalid/*.deca
do
echo "$i"
./src/main/bin/decac -p "$i"
done
for i in ./src/test/deca/codegen/invalid/*.deca
do
echo "$i"
./src/main/bin/decac -p "$i"
done
for i in ./src/test/deca/syntax/invalid/*.deca
do
echo "$i"
./src/main/bin/decac -p "$i"
done
for i in ./src/test/deca/context/valid/*.deca
do
echo "$i"
./src/main/bin/decac -p "$i"
done
for i in ./src/test/deca/codegen/valid/*.deca
do
echo "$i"
./src/main/bin/decac -p "$i"
done
#for i in ./src/test/deca/syntax/valid/*.deca
#do
#echo "$i"
#test_synt "$i"
#done
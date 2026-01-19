#!/bin/bash

CMD="./src/main/bin/decac"

cat > test.deca <<EOF
// Description:
//    Programme calculant factorielle
//    d'un entier en entree entre 1
//    et 100.
//
// Resultats:
//
//
// Historique:
//    cree le 09/01/2026
class Prog {
    int x;

    void entree(){
        int i;
        print("Bienvenue, entrer un nombre entre 1 et 100 : ");
        i = readInt();
        x = i;
    }

    void setX(float v){
        x = (int) (v);
    }
}

class Fact extends Prog{

    void calcul(int val){
        int j, res;
        if (!(val > 0 && val<= 100)) {
            println("Votre entier '", val, "' n'est pas accepte. Au revoir!");
        } else {
            res = 1;
            j = 0;
            while (j < val) {
                res = res * (j+1);
                j = j + 1;
            }
            println(val, "! = ", res);

        }
    }

}

{
    Fact f = new Fact();
    float x;

    f.setX(7.4);
    f.calcul(f.x);

    println( 2 * 5.7);

}

EOF
cp test.deca test2.deca

run_and_check() {
    local test_name="$1"
    
    RESULT=$(ima test.ass 2>&1)
    
    if echo "$RESULT" | grep -q "7! = 5040"; then
        echo -e "   -> [EXECUTION OK] Entier (Fact): 5040 trouvé."
    else
        echo -e "   -> [EXECUTION FAIL] Entier (Fact): 5040 attendu."
        echo "      Sortie IMA: $RESULT"
        return 1
    fi

    if echo "$RESULT" | grep -q "1.14000e+01"; then
        echo -e "   -> [EXECUTION OK] Float: 1.14000e+01 trouvé."
    else
        echo -e "   -> [EXECUTION FAIL] Float: 1.14000e+01 attendu."
    fi
}


echo "========================================"
echo "Debut"
echo "========================================"


echo ""
echo "[1] Banner (-b):"
$CMD -b

echo ""
echo "[2] Parse (-p):"
$CMD -p test.deca

echo ""
echo "[3] Verification (-v):"
$CMD -v test.deca
if [ $? -eq 0 ]; then echo "   -> [OK]"; else echo "   -> [FAIL]"; fi

echo ""
echo "[4] No Check (-n):"
$CMD -n test.deca
if [ -f "test.ass" ]; then
    echo "   -> [COMPILATION OK]"
    run_and_check "No Check"
else
    echo "   -> [COMPILATION FAIL]"
fi

echo ""
echo "[5] Registers (-r 4):"
$CMD -r 4 test.deca
if [ -f "test.ass" ]; then
    echo "   -> [COMPILATION OK]"
    run_and_check "registr 4"
else
    echo "   -> [COMPILATION FAIL]"
fi

echo ""
echo "sans options:"
$CMD test.deca
if [ -f "test.ass" ]; then
    echo "   -> [COMPILATION OK]"
    run_and_check "Normal"
else
    echo "   -> [COMPILATION FAIL]"
fi

echo ""
echo "[7.1] Debug (-d):"
$CMD -d test.deca
if [ -f "test.ass" ]; then echo "   -> [OK]"; fi

echo ""
echo "[7.2] Debug (-d -d):"
$CMD -d -d test.deca
if [ -f "test.ass" ]; then echo "   -> [OK]"; fi

echo ""
echo "[7.3] Debug (-d -d -d):"
$CMD -d -d -d test.deca
if [ -f "test.ass" ]; then echo "   -> [OK]"; fi

echo ""
echo "[7.4] Debug (-d -d -d -d):"
$CMD -d -d -d -d test.deca
if [ -f "test.ass" ]; then echo "   -> [OK]"; fi

echo ""
echo "[8] Parallel (-P):"
$CMD -P test.deca test2.deca
if [ -f "test2.ass" ]; then
     echo "   -> [OK]"
fi

echo ""
echo "[9] sans arguamnt:"
$CMD

rm -f test.deca test2.deca test.ass test2.ass

echo ""
echo "========================================"
echo "ERREURS"
echo "========================================"

cp test.deca tmp.txt
echo ""
echo "[10] sans .deca:"
$CMD tmp.txt

echo ""
echo "[11] Registers (-r 20):"
$CMD -r 20 test.deca

echo ""
echo "[12] Registers (-r X):"
$CMD -r X test.deca

echo ""
echo "[13] Registers (-r):"
$CMD test.deca -r

echo ""
echo "[14] inconnu:"
$CMD test.deca -L

echo ""
echo "[15] -b n'est pas seul:"
$CMD test.deca -b -w

echo ""
echo "[16] -p -v:"
$CMD test.deca -p -v


rm -f test.deca test2.deca test.ass test2.ass  tmp.txt
echo ""
echo "========================================"
echo "FIN"
echo "========================================"
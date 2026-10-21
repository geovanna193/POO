Scanner sc = new Scanner(System.in);

void main() {
    Calculadora calculadora = new Calculadora();
    IO.println("Valor:  " + calculadora.getValor());
    IO.println("Qual a operação: 1 - Somar; 2 - Subtrair; 3 - Multiplicar; 4  - Dividir; 0 - Sair");
    int operacao = sc.nextInt();
    while (operacao != 0) {
        IO.print("Digite o número: ");
        double numero = sc.nextDouble();
        switch(operacao) {
            case 1 -> calculadora.somar(numero);
            case 2 -> calculadora.subtrair(numero);
            case 3 -> calculadora.multiplicar(numero);
            case 4 -> calculadora.dividir(numero);
        }
        IO.println("Valor:  " + calculadora.getValor());
        IO.println("Qual a operação: 1 - Somar; 2 - Subtrair; 3 - Multiplicar; 4  - Dividir; 0 - Sair");
        operacao = sc.nextInt();
    }
};


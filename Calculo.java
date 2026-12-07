import java.util.*;

public class Calculo {
    final static Scanner scanner = new Scanner(System.in);

    // método principal que chama os outros métodos e faz a requisição dos dados ao usuário e exibe os resultados no terminal
    public static void main(String[] args) {
        String ip; // armazena o ip original que o usuário digitou
        int mascara; // armazena a quantidade de bits 1 da mascara (o prefixo), indicando a quantidade de endereços de rede
        String[] ipBinario; // armazena o endereço ib convertido em binário
        String[] mascaraIP;// armazena o endereço de máscara em decimal
        String[] mascaraIPBin; // armazena o endereço de máscara convertido em binário
        String[] enderecoRede; // armazena os quatro octetos do endereço de rede
        String[] enderecoBroadcast; // armazena os quatro octetos do endereço de broadcast

        // loop para permitir que o usuário faça várias consultas sem ter que reiniciar o programa
        entradaDados: while (true) {
            // solicita ao usuário que ele informe o endereço IP
            System.out.println("Digite o IP:");
            // se o usuário não informar nada, sai do loop
            if (!scanner.hasNextLine()) {
                break;
            }
            // lê o endereço IP e remove espaços em branco que podem dificultar a validação dele
            ip = scanner.nextLine().trim();
            // verifica se o endereço IP é valido, por meio da função validarIp, se não for o usuário deve digitar o IP e máscara de novo, se for válido, o programa continua para a solicitação da máscara de sub-rede
            if (!validarIp(ip)) {
                System.out.println("Endereço IP inválido! Digite novamente o IP e a máscara.");
                continue entradaDados;
            }

            // solicita que o usuário informe a máscara de sub-rede (de forma decimal ou com o prefixo CIDR)
            System.out.println("Digite a máscara de sub-rede (ex.: /24 ou 255.255.255.0):");
            // se o usuário não informar nada, sai do loop
            if (!scanner.hasNextLine()) {
                break;
            }
            // lê a máscara de sub-rede, retirando espaços indevidos e chama o método que interpreta ela e transforma-a em um formato único só com o número correspondente ao prefixo
            mascara = interpretarMascara(scanner.nextLine().trim());

            // verifica se a máscara tem um valor válido (entre 0 a 32), por meio do método validarMascara, se não for o programa redireciona o usuário a digitar o IP e a máscara novamente, senão ele apenas continua 
            if (!validarMascara(mascara)) {
                System.out.println("Máscara inválida, digite novamente o IP e a máscara.");
                continue entradaDados;
            }

            // transforma o IP decimal informado em binário, chamando o método que faz o cálculo necessário para isso, porém, como ele devolve um vetor de strings que separa cada octeto, é necessário unir os elementos e colocar um ponto separando-os, como é feito no último trecho com o join e dai, ele mostra no terminal
            ipBinario = calcularEnderecoIpEmBin(ip);
            System.out.println("Endereço IP (binário):");
            System.out.println(String.join(".", ipBinario));

            // mostra a máscara de sub-rede em prefixo da requisição, concantenando-a com um a string "/", pois ela é formatada apenas com o número correspondente do prefixo, anteriormente.
            System.out.println("Máscara (prefixo):");
            System.out.println("/" + mascara);

            // retorna da máscara de sub-rede em binário, chamando o método que faz o cálculo e depois formata o resultado para que ele seja mostrado com a separação com os pontos finais
            System.out.println("Máscara (binário):");
            mascaraIPBin = calcularMascaraIp(mascara);
            System.out.println(String.join(".", mascaraIPBin));
            
            // faz a conversão da máscara que estava em binário para decimal, chamando o método responsáel, enviando a variável que armazena a mascara binária
            mascaraIP = binarioParaDecimal(mascaraIPBin);
            System.out.println("Máscara (decimal):");
            System.out.println(String.join(".", mascaraIP));

            // chama os métodos que calculam o endereço de rede e o endereço de broadcast, enviando o IP em binário e a máscara também em binário
            enderecoRede = calcularEnderecoRede(ipBinario, mascaraIPBin);
            enderecoBroadcast = calcularEnderecoBroadcast(mascaraIPBin, ipBinario);

            // se o prefixo da máscara de rede for 31 ou 32 não há endereços de rede e boadcast, o método usado embaixo faz essa verificação e retorna nessa condição que não há esses dois campos
            if (mascaraSemRedeOuBroadcast(mascara)) {
                System.out.println("Endereço de rede:");
                System.out.println("Não há");

                System.out.println("Endereço de broadcast:");
                System.out.println("Não há");

                // em todos os outros casos que a máscara de rede não for o prefixo 31 ou 32, o programa exibe o endereço de rede e o endereço de broadcast calculados
            } else {
                System.out.println("Endereço de rede:");
                System.out.println(String.join(".", enderecoRede));

                System.out.println("Endereço de broadcast:");
                System.out.println(String.join(".", enderecoBroadcast));
            }
            // realiza o cálculo da quantidade de hosts, feito por meio de um deslocamento de bits, equivalendo a 2 elevado a 32 menos a quantidade de bits da máscara (utilizando LONG para suportar uma quantidade maior de hosts), e se a máscara não for 31 ou 32, ele subtrai 2 da quantidade de hosts, pois o endereço de rede e o endereõ de broadcast não contam como hosts e depois o resultado é exibido no terminal
            long quantidadeHosts = 1L << (32 - mascara);
            if (!mascaraSemRedeOuBroadcast(mascara)) {
                quantidadeHosts -= 2;
            }
            System.out.println("Quantidade de hosts: " + quantidadeHosts);

            // calcula a faixa de hosts correspondente, chamando o método que faz o cálculo e exibindo no terminal, porém, se a máscara for 31 ou 32, ele apenas exibe o endereço de rede e o endereço de broadcast, pois não há faixa de hosts nesses casos
            if (mascara == 31) {
                System.out.println("Faixa de hosts:");
                System.out.println(String.join(".", enderecoRede) + " - " + String.join(".", enderecoBroadcast));
            } else if (mascara == 32) {
                System.out.println("Faixa de hosts:");
                System.out.println(String.join(".", enderecoRede));
            } else {
                montarfaixaHosts(enderecoRede, enderecoBroadcast);
            }
            // exibição de algumas linhas em branco apenas para separar cada consulta ao programa
            System.out.println(" ");
            System.out.println(" ");
            System.out.println(" ");
        }
    }

    // método que valida se o endereço IP é válido e se está em um formato IPV4 correto
    public static boolean validarIp(String ip) {
        // se não houver nenhum valor informado de endereço IP, ele retorna falso, pois isso não é válido
        if (ip == null) {
            return false;
        }

        // divide o endereço IP em octetos, separando-os por um ponto, depois verifica se ele é composto por 4 octetos, se não for, ele retorna falso
        String[] octetos = ip.trim().split("\\.", -1);
        if (octetos.length != 4) {
            return false;
        }

        // para cada octeto dentro da lista de octetos ele verifica se ele é composto por algarismos de 0 a 9 e se ele possui entre 1 a 3 algarismos, se não ele retorna falso
        for (String octeto : octetos) {
            if (!octeto.matches("[0-9]{1,3}")) {
                return false;
            }
            // converte os octetos de string para inteiro, verifica se eles estão no intervalo de 0 a 255, se não estiverem, ele retorna falso, caso haja algum erro na conversão, ele também retorna falso
            try {
                int valor = Integer.parseInt(octeto);
                if (valor < 0 || valor > 255) {
                    return false;
                }
            } catch (NumberFormatException erro) {
                return false;
            }
        }
        // depois de todas as exceções tratadas, se o endereço IP for de fato válido, ele retorna verdadeiro
        return true;
    }

    // método responsável por padronizar a máscara de sub-rede, transformando-a em um formato único só com a indicação de seu prefixo, independente se o usuário digitou a máscara em decimal ou com o prefixo CIDR
    private static int interpretarMascara(String entrada) {
        // essa condição verifica se a máscara foi digitada em decimal (presença de pontos)
        if (entrada.contains(".")) {
            // se a máscara foi digitada em decimal, ele manda ela para ser validada no método que valida IPs, pois o formato é muito semelhante, se for inválida, é retornado -1
            if (!validarIp(entrada)) {
                return -1;
            }
            // se a máscara for válida, ela é transformada em binário e depois juntada, e após isso ele faz uma verificação se todos os valores 1 estão à esquerda de todos os valores 0, se não estiverem é retornado -1
            String bits = String.join("", calcularEnderecoIpEmBin(entrada));
            if (bits.contains("01")) {
                return -1;
            }
            // verifica qual é a posição do primeiro 0 na máscara, que é igual a quanidade de bits 1, indicando o prefixo da máscara, se não houver zeros ele apenas retorna 32, a quantidade máxima de bits 1 possível
            int primeiroZero = bits.indexOf('0');
            return primeiroZero == -1 ? 32 : primeiroZero;
        }
        // verifica se a máscara foi digitada com o prefixo CIDR (presença de / no início), se sim, ele retira o /, apenas mostrando a parte que inícia a partir do indíce 1, que corresponde a apenas o número sem a barra
        if (entrada.startsWith("/")) {
            entrada = entrada.substring(1);
        }

        // verifica se a máscara é composta pelos números válidos, e se tem um ou dois algarismo, se não for, retorna -1
        if (!entrada.matches("[0-9]{1,2}")) {
            return -1;
        }
        // se a máscara tiver um formato válido, ela é transformada em inteiro e retornada
        return Integer.parseInt(entrada);
    }

    // método que verifica se o prefixo da máscara de sub-rede obtido no último método está dentro do intervalo permitido (0 a 32)
    public static boolean validarMascara(int mascara) {
        return mascara >= 0 && mascara <= 32;
    }

    // método que verifica se a máscara de sub-rede é 31 ou 32, pois nesses casos não há endereços de rede e broadcast
    private static boolean mascaraSemRedeOuBroadcast(int mascara) {
        return mascara == 31 || mascara == 32;
    }

    // método que recebe o endereço IP decimal e devolve um vetor que contém ele convertido em um vetor com os quatro octetos em binário
    public static String[] calcularEnderecoIpEmBin(String ip) {
        // criação de um vetor de strings que armazena os quatros octetos do IP em binário
        String[] ipBinario = new String[4];
        // vetor que divide os octetos, separando-os por um ponto, retirando espaços em branco
        String[] octetos = ip.trim().split("\\.");

        // para cada octeto, ele primeiro converte  para inteiro, depois converte para uma string com a representação em binário
        for (int i = 0; i < octetos.length; i++) {
            int octetoDecimal = Integer.parseInt(octetos[i]);
            String octetoBinario = Integer.toBinaryString(octetoDecimal);
    
            // enquanto o binário não possuir 8 bits, ele adiciona zeros à esqurda até completar 8, uma vez que essa adição não altera o valor final do octeto, apenas o formata corretamente
            while (octetoBinario.length() < 8) {
                octetoBinario = "0" + octetoBinario;
            }
            // o octeto em binário formatado é adicionado na posição correspondente que armazena o IP inteiro em binário
            ipBinario[i] = octetoBinario;
        }
        // retorna o vetor completo com os quatro octetos do IP em bin
        return ipBinario;

    }

    // método que calcula a máscara de sub-rede em binário, a partir do prefixo da máscara
    private static String[] calcularMascaraIp(int mascara) {
        String[] mascaraIPBin = new String[4]; // vetor que armazena os quatro octetos da máscara em binário
        int[] mascaraIP = new int[4]; // vetor que armazena os quatro octetos da máscara em decimal
        int bits = 0; // contador da quantidade de bits 1 adicionados na máscara

        // para cada octeto da máscara
        for (int i = 0; i < 4; i++) {
            // enquanto a quantidade de bits 1 adicionados for menor que a quantidade de bits totais da máscara, é adicionado 255 no respectivo octeto e é adicionado 8 ao contador de bits
            if (bits + 8 <= mascara) {
                mascaraIP[i] = 255;
                bits += 8;
                // se a quantidade de bits 1 adicionados for maior ou igual a quantidade de bits totais da máscara, é adicionado 0 no respectivo octeto e o contador de bits não é alterado
            } else {
                int diff = mascara - bits;
                int octetoDecimal = 0;
                for (int j = 0; j < diff; j++) {
                    octetoDecimal |= (1 << (7 - j));
                }
                mascaraIP[i] = octetoDecimal;
                bits += diff;
            }
        }
        // para cada octeto dentro da lista da máscara em decimal, é convertido em binário e formatado para que tenha 8 bits, adicionando zeros à esquerda, se necessário, e depois é adicionado no vetor que armazena a máscara em binário
        for (int i = 0; i < mascaraIP.length; i++) {
            String octetoBinario = Integer.toBinaryString(mascaraIP[i]);

            while (octetoBinario.length() < 8) {
                octetoBinario = "0" + octetoBinario;
            }
            mascaraIPBin[i] = octetoBinario;
        }
        return mascaraIPBin;
    }

    // método que calcula o endereço de rede, a partir do IP em binário e da máscara de sub-rede em binário, por meio de uma operação AND entre os dois
    private static String[] calcularEnderecoRede(String[] ipBinario, String[] mascaraIPBin) {
        // verifica se os vetores do IP e da máscara são nulos, lançando uma exceção por argumentos inadequados
        if (ipBinario == null || mascaraIPBin == null) {
            throw new IllegalArgumentException("Os vetores não podem ser nulos.");
        }
        // verifica se os vetores do IP e da máscara possuem o mesmo tamanho, lançando uma exceção por argumentos inadequados, caso não sejam
        if (ipBinario.length != mascaraIPBin.length) {
            throw new IllegalArgumentException("Os vetores devem ter o mesmo tamanho.");
        }

        String[] vetorC = new String[ipBinario.length]; //vetor que armazenará o resultado da operação AND entre o IP e a máscara (endereço de rede)

        // percorre um octeto do IP e um octeto da máscara por vez
        for (int i = 0; i < ipBinario.length; i++) {
            String octetoA = ipBinario[i];
            String octetoB = mascaraIPBin[i];

            // outra verificação para garantir que os octetos não sejam nulos e que tenham o mesmo tamanho, lançando uma exceção caso contrário
            if (octetoA == null || octetoB == null || octetoA.length() != octetoB.length()) {
                throw new IllegalArgumentException("Octetos inválidos ou com tamanhos diferentes no índice " + i);
            }
            // criação de uma String que pode ser progressivamente alterada, para facilitar o armazenamento do resultado da operação AND, bit a bit
            StringBuilder resultadoOcteto = new StringBuilder();

            // para cada bit dentro do octeto do IP e da máscara
            for (int j = 0; j < octetoA.length(); j++) {
                char bitA = octetoA.charAt(j);
                char bitB = octetoB.charAt(j);
                // se os dois bits forem 1, o resultado é 1, caso contrário, o resultado é obrigatoriamente 0 (operação AND), e cada iteração vai sendo adicionada no vetor do resultado, até o fim
                if (bitA == '1' && bitB == '1') {
                    resultadoOcteto.append('1');
                } else {
                    resultadoOcteto.append('0');
                }
            }
            vetorC[i] = resultadoOcteto.toString();
        }
        // retorna o vetor com os octetos do endereço de rede em decimal
        return binarioParaDecimal(vetorC);
    }

    // Método que calcula o endereço de broadcast a partir de uma operação OR entre o endereço de IP e a máscara de sub-rede invertida, ambos em binário
    private static String[] calcularEnderecoBroadcast(String[] mascaraIPBin, String[] ipBinario) {
        // verifica se os vetores da máscara e do IP são nulos, lançando uma exceção por argumentos inadequados
        if (mascaraIPBin == null || ipBinario == null) {
            throw new IllegalArgumentException("Os vetores não podem ser nulos.");
        }
        // verifica se os vetores da máscara e do IP possuem o mesmo tamanho, lançando uma exceção por argumentos inadequados, caso não sejam
        if (mascaraIPBin.length != ipBinario.length) {
            throw new IllegalArgumentException("Os vetores devem ter o mesmo tamanho.");
        }
        // cria um vetor que armazenará o resultado da operação OR entre o IP e a máscara invertida (endereço de broadcast)
        String[] vetorC = new String[mascaraIPBin.length];

        // para cada octeto da máscara e do IP
        for (int i = 0; i < mascaraIPBin.length; i++) {
            String octetoA = mascaraIPBin[i];
            String octetoB = ipBinario[i];
            // outra verificação para garantir que os octetos não sejam nulos e que tenham o mesmo tamanho, lançando uma exceção caso contrário
            if (octetoA == null || octetoB == null || octetoA.length() != octetoB.length()) {
                throw new IllegalArgumentException("Octetos inválidos ou com tamanhos diferentes no índice " + i);
            }
            // criação de uma String que pode ser progressivamente alterada, para facilitar o armazenamento do resultado da operação OR, bit a bit
            StringBuilder resultadoOcteto = new StringBuilder();

            // percorre bit a bit os octetos da máscara e do IP
            for (int j = 0; j < octetoA.length(); j++) {
                char bitA = octetoA.charAt(j);
                char bitB = octetoB.charAt(j);
                // inverte o bit da máscara, se for 1 vira 0, se for 0 vira 1 (operação NOT)
                char bitMascaraInversa = bitA == '1' ? '0' : '1';
                // se pelo menos um dos dois bit for 1 o resultado é 1, caso ambos forem 0, o resultado é 0
                if (bitB == '1' || bitMascaraInversa == '1') {
                    resultadoOcteto.append('1');
                } else {
                    resultadoOcteto.append('0');
                }
            }
            // cada octeto do resultado da operação é adicionado no vetor que armazenará o endereço de broadcast
            vetorC[i] = resultadoOcteto.toString();

        }
        // converte o endereço de broadcast de binário para decimal e retorna seu resultado
        return binarioParaDecimal(vetorC);
    }

    // método que converte os octetos de binário para decimal, recebendo um vetor de strings com os octetos em binário e retornando outro vetor de strings com os octetos em decimal
    public static String[] binarioParaDecimal(String[] octetosBinarios) {
        String[] octetosDecimais = new String[octetosBinarios.length]; // vetor que armazena os octetos em decimal

        // para cada octeto em binário, é convertido em decimal e adicionado no vetor criado anteriormente
        for (int i = 0; i < octetosBinarios.length; i++) {
            octetosDecimais[i] = String.valueOf(
                    Integer.parseInt(octetosBinarios[i], 2));
        }
        // retorna o vetor com os octetos em decimal
        return octetosDecimais;
    }

    // método que monta faixa de hosts, determinando o primeiro e o último host, já imprimindo no terminal diretamente
    private static void montarfaixaHosts(String[] enderecoRede, String[] enderecoBroadcast) {

        String[] primeiroHost = new String[4]; // vetor que armazena o primeiro host da faixa
        String[] ultimoHost = new String[4]; // vetor que armazena o último host da faixa

        // percorre cada octeto do endereço de rede e do endereço de broadcast
        for (int i = 0; i < 4; i++) {
            // transforma cada octeto dos endereços em inteiro, para permir o cálculo necessário
            int rede = Integer.parseInt(enderecoRede[i]);
            int broadcast = Integer.parseInt(enderecoBroadcast[i]);

            // se for o último octeto (índice 3) é somado 1 ao último octeto do endereço de rede e subtrai 1 do do último octeto do endereço de broadcast
            if (i == 3) { 
                primeiroHost[i] = String.valueOf(rede + 1);
                ultimoHost[i] = String.valueOf(broadcast - 1);
                // nos outros octetos, apenas copia os valores do endereço de rede e do endereço de broadcast
            } else {
                primeiroHost[i] = String.valueOf(rede);
                ultimoHost[i] = String.valueOf(broadcast);
            }
        }
        // exibe no terminal a faixa de hosts, mostrando o primeiro e o último host, separados por um traço
        System.out.println("Faixa de hosts:");
        System.out.println(String.join(".", primeiroHost) + " - " + String.join(".", ultimoHost));
    }
}
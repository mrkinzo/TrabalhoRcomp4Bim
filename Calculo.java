
import java.util.*;

public class Calculo {
    final static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        String ip;
        int mascara;
        String[] ipBinario;
        String[] mascaraIP;
        String[] mascaraIPBin;
        String[] enderecoRede;
        String[] enderecoBroadcast;

        entradaDados: while (true) {
            // ------entrada
            System.out.println("Digite o IP:");
            ip = scanner.nextLine();
            if (!validarIp(ip)) {
                limparBufferTeclado();
                System.out.println("Endereço IP inválido! Digite novamente o IP e a máscara.");
                continue entradaDados;
            }

            System.out.println("Digite a máscara de sub-rede (0 a 32):");
            String entradaMascara = scanner.nextLine();

            try {
                mascara = Integer.parseInt(entradaMascara);
            } catch (NumberFormatException erro) {
                limparBufferTeclado();
                System.out.println("Máscara inválida! Digite novamente o IP e a máscara.");
                continue entradaDados;
            }

            if (!validarMascara(mascara)) {
                limparBufferTeclado();
                System.out.println("Máscara inválida! Digite novamente o IP e a máscara.");
                continue entradaDados;
            }

            // ------endereco ip em binário----

            ipBinario = calcularEnderecoIpEmBin(ip);
            System.out.println("Endereço IP em binário:");
            System.out.println(String.join(".", ipBinario));
            // --------Macara ----
            System.out.println("Máscara de sub-rede:");
            System.out.println('/' + mascara);
            // ------Sub-rede----

            System.out.println("Máscara de sub-rede em binário:");
            // calcula mascara de rede
            mascaraIPBin = calcularMascaraIp(mascara);
            System.out.println(String.join(".", mascaraIPBin));
            // calcula a mascara de sub-rede em dec
            mascaraIP = binarioParaDecimal(mascaraIPBin);
            // imprime a máscara de sub-rede em decimal
            System.out.println("Máscara de sub-rede em decimal:");
            System.out.println(String.join(".", mascaraIP));

            enderecoRede = calcularEnderecoRede(ipBinario, mascaraIPBin);
            enderecoBroadcast = calcularEnderecoBroadcast(mascaraIPBin, ipBinario);

            if (mascaraSemRedeOuBroadcast(mascara)) {
                System.out.println("Endereço de rede:");
                System.out.println("Não há");

                System.out.println("Endereço de broadcast:");
                System.out.println("Não há");
            } else {
                // ------Endereço de rede----

                System.out.println("Endereço de rede:");
                System.out.println(String.join(".", enderecoRede));

                // ------Endereço de broadcast----

                System.out.println("Endereço de broadcast:");
                System.out.println(String.join(".", enderecoBroadcast));
            }

            // imprimir quantidade de hosts

            int quantidadeHosts = (int) Math.pow(2, 32 - mascara) - 2;
            System.out.println("Quantidade de hosts: " + quantidadeHosts);

            // imprimir faixa de hosts
            if (mascaraSemRedeOuBroadcast(mascara)) {
                System.out.println("Faixa de hosts:");
                System.out.println(ip.trim());
            } else {
                montarfaixaHosts(enderecoRede, enderecoBroadcast);
            }

            System.out.println(" ");
            System.out.println(" ");
            System.out.println(" ");
        }
    }

    public static boolean validarIp(String ip) {
        if (ip == null) {
            return false;
        }

        String[] octetos = ip.trim().split("\\.");
        if (octetos.length != 4) {
            return false;
        }

        for (String octeto : octetos) {
            try {
                int valor = Integer.parseInt(octeto);
                if (valor < 0 || valor > 255) {
                    return false;
                }
            } catch (NumberFormatException erro) {
                return false;
            }
        }

        return true;
    }

    private static void limparBufferTeclado() {
        // Todas as entradas são lidas com nextLine, então a linha inválida
        // já foi consumida e não existe conteúdo restante no buffer.
    }

    public static boolean validarMascara(int mascara) {
        return mascara >= 0 && mascara <= 32;
    }

    private static boolean mascaraSemRedeOuBroadcast(int mascara) {
        return mascara == 31 || mascara == 32;
    }

    public static String[] calcularEnderecoIpEmBin(String ip) {
        String[] ipBinario = new String[4];
        String[] octetos = ip.split("\\.");

        for (int i = 0; i < octetos.length; i++) {
            int octetoDecimal = Integer.parseInt(octetos[i]);
            String octetoBinario = Integer.toBinaryString(octetoDecimal);
            // Preenche com zeros à esquerda para garantir 8 bits
            while (octetoBinario.length() < 8) {
                octetoBinario = "0" + octetoBinario;
            }
            ipBinario[i] = octetoBinario;
        }

        return ipBinario;

    }

    private static String[] calcularMascaraIp(int mascara) {
        String[] mascaraIPBin = new String[4];
        int[] mascaraIP = new int[4];
        int bits = 0;
        for (int i = 0; i < 4; i++) {
            if (bits + 8 <= mascara) {
                mascaraIP[i] = 255;
                bits += 8;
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
        for (int i = 0; i < mascaraIP.length; i++) {
            String octetoBinario = Integer.toBinaryString(mascaraIP[i]);
            // Preenche com zeros à esquerda para garantir 8 bits
            while (octetoBinario.length() < 8) {
                octetoBinario = "0" + octetoBinario;
            }
            mascaraIPBin[i] = octetoBinario;
        }
        return mascaraIPBin;
    }

    private static String[] calcularEnderecoRede(String[] ipBinario, String[] mascaraIPBin) {

        if (ipBinario == null || mascaraIPBin == null) {
            throw new IllegalArgumentException("Os vetores não podem ser nulos.");
        }

        if (ipBinario.length != mascaraIPBin.length) {
            throw new IllegalArgumentException("Os vetores devem ter o mesmo tamanho.");
        }

        String[] vetorC = new String[ipBinario.length];

        // Percorre cada par de octetos nos vetores
        for (int i = 0; i < ipBinario.length; i++) {
            String octetoA = ipBinario[i];
            String octetoB = mascaraIPBin[i];

            if (octetoA == null || octetoB == null || octetoA.length() != octetoB.length()) {
                throw new IllegalArgumentException("Octetos inválidos ou com tamanhos diferentes no índice " + i);
            }

            StringBuilder resultadoOcteto = new StringBuilder();

            // Percorre cada bit dentro do octeto
            for (int j = 0; j < octetoA.length(); j++) {
                char bitA = octetoA.charAt(j);
                char bitB = octetoB.charAt(j);

                // Operação AND lógica entre os caracteres '1' e '0'
                if (bitA == '1' && bitB == '1') {
                    resultadoOcteto.append('1');
                } else {
                    resultadoOcteto.append('0');
                }
            }

            // Armazena o octeto resultante no terceiro vetor
            vetorC[i] = resultadoOcteto.toString();
        }

        return binarioParaDecimal(vetorC);
    }

    private static String[] calcularEnderecoBroadcast(String[] mascaraIPBin, String[] ipBinario) {
        if (mascaraIPBin == null || ipBinario == null) {
            throw new IllegalArgumentException("Os vetores não podem ser nulos.");
        }

        if (mascaraIPBin.length != ipBinario.length) {
            throw new IllegalArgumentException("Os vetores devem ter o mesmo tamanho.");
        }

        String[] vetorC = new String[mascaraIPBin.length];

        // Percorre cada par de octetos nos vetores
        for (int i = 0; i < mascaraIPBin.length; i++) {
            String octetoA = mascaraIPBin[i];
            String octetoB = ipBinario[i];

            if (octetoA == null || octetoB == null || octetoA.length() != octetoB.length()) {
                throw new IllegalArgumentException("Octetos inválidos ou com tamanhos diferentes no índice " + i);
            }

            StringBuilder resultadoOcteto = new StringBuilder();

            // Percorre cada bit dentro do octeto
            for (int j = 0; j < octetoA.length(); j++) {
                char bitA = octetoA.charAt(j);
                char bitB = octetoB.charAt(j);

                // Operação OR entre o IP e o inverso da máscara
                char bitMascaraInversa = bitA == '1' ? '0' : '1';
                if (bitB == '1' || bitMascaraInversa == '1') {
                    resultadoOcteto.append('1');
                } else {
                    resultadoOcteto.append('0');
                }
            }

            // Armazena o octeto resultante no terceiro vetor
            vetorC[i] = resultadoOcteto.toString();

        }

        return binarioParaDecimal(vetorC);
    }

    public static String[] binarioParaDecimal(String[] octetosBinarios) {
        String[] octetosDecimais = new String[octetosBinarios.length];

        for (int i = 0; i < octetosBinarios.length; i++) {
            octetosDecimais[i] = String.valueOf(
                    Integer.parseInt(octetosBinarios[i], 2));
        }

        return octetosDecimais;
    }

    private static void montarfaixaHosts(String[] enderecoRede, String[] enderecoBroadcast) {

        String[] primeiroHost = new String[4];
        String[] ultimoHost = new String[4];

        for (int i = 0; i < 4; i++) {
            int rede = Integer.parseInt(enderecoRede[i]);
            int broadcast = Integer.parseInt(enderecoBroadcast[i]);

            if (i == 3) { // Último octeto
                primeiroHost[i] = String.valueOf(rede + 1);
                ultimoHost[i] = String.valueOf(broadcast - 1);
            } else {
                primeiroHost[i] = String.valueOf(rede);
                ultimoHost[i] = String.valueOf(broadcast);
            }
        }
        System.out.println("Faixa de hosts:");
        System.out.println(String.join(".", primeiroHost) + " - " + String.join(".", ultimoHost));
    }
}

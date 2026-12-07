## Executar pelo Docker Hub

A imagem deve estar publicada em um repositório público no Docker Hub. Substitua `SEU_USUARIO` pelo nome da conta que publicou a imagem. Antes da publicação, os comandos abaixo não poderão baixar a imagem.

docker pull SEU_USUARIO/calculadora-ipv4:latest
docker run --rm -it SEU_USUARIO/calculadora-ipv4:latest


## Como utilizar

1. Digite um endereço IPv4, por exemplo `172.16.45.200`, e pressione Enter.
2. Digite a máscara, por exemplo `/20` ou `255.255.240.0`, e pressione Enter. Também é possível informar apenas `20`.
3. Confira as informações da sub-rede exibidas no terminal.
4. Digite outro endereço para realizar um novo cálculo ou `sair` para encerrar a aplicação.

## Gerar e publicar a imagem

Crie um repositório chamado `calculadora-ipv4` no Docker Hub com visibilidade **Public**. Abra o terminal na pasta que contém `Calculo.java` e `Dockerfile`. Substitua `SEU_USUARIO` pelo seu nome de usuário real nos comandos:

docker login
docker build -t SEU_USUARIO/calculadora-ipv4:latest .
docker push SEU_USUARIO/calculadora-ipv4:latest
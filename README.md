# Frango a Monstro

App de academia em forma de jogo. Abre no Safari do iPhone e usa **Compartilhar → Adicionar à Tela de Início**.
Os dados ficam salvos no próprio celular. Use **Progresso → Seus dados → Exportar backup** de vez em quando.

## Ranking online

O ranking da versão web usa um projeto Firebase (Authentication anônimo + Firestore). As regras do banco estão em `firestore.rules`.
Pra ligar, coloque o `apiKey` e o `projectId` do projeto na linha `const FB=` do `index.html` (são chaves públicas) e troque a versão no `sw.js`.
Cada pessoa escolhe um apelido pra entrar no ranking e pode entrar num grupo por código ou pelo link `?g=CODIGO`.

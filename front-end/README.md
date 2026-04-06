CalcInss Front-end (Angular 19+)

Este projeto é um scaffold mínimo para consumir a API backend do CalcInss.

Requisitos
- Node.js (>=18)
- npm
- Angular CLI (recomendado instalado globalmente): npm i -g @angular/cli@^19

Instalação e execução
1. Instalar dependências:
   npm install
2. Executar em modo dev (com proxy para o backend):
   npm start
   (equivalente a: ng serve --proxy-config proxy.conf.json)

Proxy
- `proxy.conf.json` encaminha chamadas começando com `/api` para o backend Java.

Observações
- Este scaffold fornece componentes básicos: listagem, formulário (create/edit) e cálculo do INSS.
- Ajuste estilos e layout conforme necessário.

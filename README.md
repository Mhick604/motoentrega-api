# 🧠 MotoEntrega IA - Backend (API REST)

Este é o servidor backend responsável por dar vida ao aplicativo **MotoEntrega IA**. Desenvolvido em **Java com Spring Boot**, ele atua como o cérebro do sistema, recebendo fotos das comandas, processando os textos via Inteligência Artificial (OCR) e devolvendo os dados estruturados para o aplicativo traçar as rotas otimizadas.

## 💡 O Papel do Backend
Enquanto o aplicativo (Frontend) cuida da câmera e do mapa, esta API RESTful garante que as regras de negócio sejam aplicadas com segurança. Ela recebe requisições do celular no meio da rua (via redes 4G/Ngrok), processa as imagens pesadas, salva as informações no banco de dados e gerencia a transição de status das entregas (de "Pendente" para "Pago/Finalizado").

## 🚀 Principais Funcionalidades

- **👁️ Visão Computacional (OCR):** Recebe imagens via `MultipartFile`, lê os recibos de entrega e extrai dados cruciais (Endereço, Cliente, Valor, Urgência).
- **📡 API RESTful:** Endpoints estruturados para comunicação fluida com o aplicativo móvel (Flutter).
- **🗄️ Gestão de Entregas:** Armazenamento e listagem de comandas separadas por status (Pendentes vs. Histórico Pago).
- **🗺️ Geocodificação Reversa:** Estruturação de dados de endereço (Rua, Número, Bairro) prontos para consumo por APIs de GPS (Mapbox/Google Maps).
- **💸 Acerto Financeiro:** Lógica de negócio para calcular a taxa de entrega e registrar o pagamento do entregador.

## 🛠️ Tecnologias Utilizadas

- **Linguagem:** Java
- **Framework:** Spring Boot (Spring Web, Spring Data JPA)
- **Integração IA:** Processamento de Imagens / OCR
- **Arquitetura:** MVC (Model, View, Controller) / REST API

## 🔌 Rotas da API (Endpoints)

Aqui estão os principais pontos de contato que o aplicativo usa para conversar com o servidor:

- `POST /api/comandas/ler-fotos` - Recebe as imagens da câmera e devolve os dados lidos pela IA.
- `GET /api/comandas/pendentes` - Lista todas as entregas que estão na mochila do motoboy.
- `GET /api/comandas/historico` - Lista as entregas já concluídas e pagas.
- `PUT /api/comandas/{id}/endereco` - Permite a correção manual de um endereço caso o GPS não encontre.
- `POST /api/comandas/{id}/pagar-motoboy` - Muda o status da entrega para finalizada e contabiliza o lucro.

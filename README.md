# 🛵 MotoEntrega API - Despacho Inteligente e Roteirização

![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=java&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.4.3-6DB33F?style=for-the-badge&logo=spring&logoColor=white)
![Google Gemini](https://img.shields.io/badge/Google_Gemini_AI-8E75B2?style=for-the-badge&logo=googlebard&logoColor=white)
![Mapbox](https://img.shields.io/badge/Mapbox-000000?style=for-the-badge&logo=mapbox&logoColor=white)

A **MotoEntrega API** é o motor de inteligência e logística por trás das operações de entrega rápida (last-mile). O sistema elimina o trabalho manual de inserção de moradas, utilizando Visão Computacional (IA) para ler recibos físicos, calculando rotas e precificando os fretes automaticamente num processo que demora apenas alguns segundos.

## ✨ Funcionalidades Principais

* 👁️ **Leitura de Comandas com IA (OCR via Gemini):** Recebe o upload de fotografias de recibos, envia para o modelo *gemini-2.5-flash* com *prompts* estritos que extraem e normalizam as moradas (convertendo "Av." em "Avenida", etc.) e devolve um JSON estruturado.
* 📍 **Geolocalização Inteligente (Mapbox API):** Transforma a morada lida pela IA em coordenadas exatas (Latitude e Longitude). Possui um algoritmo de *fallback* (Plano B) que procura apenas pelo nome da rua caso o número da porta não seja encontrado, garantindo que o despacho nunca falhe.
* 💰 **Precificação Dinâmica:** O `TabelaPrecoService` limpa os dados (removendo acentuação e espaços) e aplica regras de negócio para calcular a taxa de entrega exata com base nas zonas e bairros definidos.
* 🚦 **Algoritmo de Roteirização e Priorização:** Calcula a distância em linha reta (Fórmula de Haversine) entre o restaurante e o cliente. A API devolve as comandas prontas para entrega ordenadas primeiramente pela **Urgência** (tempo limite < 15 min) e, de seguida, pela **Distância**, simulando a lógica do Caixeiro Viajante.
* 💸 **Controle de Repasses:** Endpoints específicos para gerir os pagamentos (acertos de contas) entre a loja e o motoboy no final do turno.

## 🛠️ Arquitetura e Tecnologias

* **Java 17 & Spring Boot (Web, Data JPA)**
* **Integração de IA:** Google Generative Language API (Gemini).
* **Integração de Mapas:** Mapbox Geocoding API.
* **Parsers:** Jackson (ObjectMapper) para desserialização estrita de JSON gerado pela LLM.
* **Cálculo Espacial:** Matemática esférica aplicada no backend para distâncias em KM.

## ⚙️ Como Executar a API Localmente

### Pré-requisitos
* [JDK 17+](https://adoptium.net/) instalado.
* Chave de API do **Google AI Studio** (Gemini).
* Chave de API do **Mapbox**.

### Passo a Passo

1. **Clone o repositório:**
   ```bash
   git clone [https://github.com/SeuUsuario/motoentrega-api.git](https://github.com/SeuUsuario/motoentrega-api.git)
   cd motoentrega-api

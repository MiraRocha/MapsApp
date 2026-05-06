# 📍 Estudo de Google Maps com Jetpack Compose (MapsApp)

Este projeto foi desenvolvido como um laboratório de aprendizagem para explorar a integração do **Google Maps SDK** no ecossistema **Android Moderno**, utilizando **Jetpack Compose**, **Material 3** e práticas recomendadas de segurança.

## 🚀 Funcionalidades Implementadas

*   **Mapa Interativo:** Integração completa do componente `GoogleMap`.
*   **Gestão de Marcadores:**
    *   **Clique Simples:** Adiciona marcadores azuis no local tocado.
    *   **Clique Longo:** Adiciona marcadores vermelhos e foca a câmara automaticamente com animação.
    *   **Janela de Informação Personalizada:** Ao selecionar um marcador, surge um cartão (`Card`) com coordenadas e opção de remoção.
*   **Geometria e Desenho:**
    *   **Polyline:** Traçado de rotas entre Singapura, Kuala Lumpur e Banguecoque.
    *   **Polygon:** Desenho de uma área triangular com preenchimento semitransparente.
    *   **Ground Overlay:** Sobreposição de uma imagem estática (NYC) numa área específica do mapa.
*   **Controlo de Câmara:**
    *   Botão flutuante (`FAB`) para viajar rapidamente para Paris.
    *   Barra de ferramentas de topo para alternar entre tipos de mapa e reset de câmara.
*   **Tipos de Mapa:** Alternância dinâmica entre mapa **Normal**, **Satélite** e **Híbrido**.

## 🛡️ Segurança e Boas Práticas

O projeto utiliza o **Secrets Gradle Plugin** para proteger credenciais sensíveis.
*   A **Chave de API** não está exposta no código-fonte nem no `AndroidManifest.xml`.
*   O ficheiro `secrets.properties` é utilizado localmente e está incluído no `.gitignore` para evitar fugas acidentais para o GitHub.

## 🛠️ Configuração do Ambiente

Para correres este projeto localmente, segue estes passos:

1.  **Clona o repositório:**
    ```sh
    git clone https://github.com/teu-utilizador/MapsApp.git
    ```

2.  **Cria o ficheiro de segredos:**
    Na raiz do projeto (mesmo nível do `build.gradle.kts`), cria um ficheiro chamado `secrets.properties`.

3.  **Adiciona a tua Chave de API:**
    Dentro do ficheiro criado, adiciona a seguinte linha:
    ```properties
    MAPS_API_KEY=A_TUA_CHAVE_AQUI
    ```

4.  **Sincroniza o Gradle** e executa a aplicação num emulador com **Google Play Services** (Android 15 / SDK 36 recomendado).

## 📚 Conceitos Estudados

*   **Estado no Compose:** Utilização de `mutableStateListOf` para garantir que o mapa reage dinamicamente à adição de marcadores.
*   **Efeitos de Lado:** Uso de `rememberCoroutineScope` para gerir animações de câmara fora do fluxo principal.
*   **UI Declarativa:** Construção de interfaces complexas sobrepostas ao mapa usando `Box` e `Alignment`.
*   **Lifecycle:** Observação e gestão do estado do ciclo de vida do mapa dentro de composables.

---
<img width="531" height="1015" alt="Captura de ecrã 2026-05-06 102034" src="https://github.com/user-attachments/assets/c4ef44f1-dead-4cdd-9123-9a6bccacc040" />
<img width="483" height="920" alt="Captura de ecrã 2026-05-06 101941" src="https://github.com/user-attachments/assets/de267d11-2eff-4acb-9b76-b83847912a22" />
<img width="492" height="935" alt="Captura de ecrã 2026-05-06 101736" src="https://github.com/user-attachments/assets/93666a8e-c3a8-4b35-b904-9ec1115d3854" />



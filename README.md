# Activité Pratique N°2 : architecture micro-services agentique

**Mohammed ELJIHAD** · Master II-BDCC · ENSET Mohammedia · Module *Systèmes Distribués Agentiques* · Pr. Mohamed YOUSSFI

## Contexte

Cette application gère des **factures** qui contiennent des **produits** et appartiennent à des **clients**. Chaque domaine est un micro-service indépendant, avec sa propre base de données. Une infrastructure Spring Cloud les relie :

- une gateway, point d'entrée unique ;
- un annuaire Eureka ;
- une configuration centralisée dans Git ;
- des appels entre services avec OpenFeign.

L'architecture est ensuite rendue **agentique** : chaque service métier publie ses opérations comme outils **MCP**, et un agent IA (Spring AI + OpenAI) les utilise pour répondre en langage naturel. On peut discuter avec l'agent en REST, sur Telegram, sur Discord ou depuis le front Angular.

Ressources : [partie 1](https://www.youtube.com/watch?v=kOVHzN8I8e8) · [partie 2](https://www.youtube.com/watch?v=-iM3J_mgqlM) · [config service](https://www.youtube.com/watch?v=-G2rcLMO1gQ) · [agent MCP](https://www.youtube.com/watch?v=YAS0wduB8bM) · [dépôt de référence](https://github.com/mohamedYoussfi/micro-services-app)

## Stack et arborescence

| Élément | Version |
|---|---|
| Java | 21 |
| Spring Boot | 3.4.5 |
| Spring Cloud | 2024.0.1 (Gateway, Eureka, Config, OpenFeign) |
| Spring AI | 1.0.0 (OpenAI, serveur et client MCP) |
| TelegramBots / JDA | 8.3.0 / 5.6.1 |
| Angular | 19 |
| Base de données | H2 en mémoire (une par service) |

```
micro-services-app/
├── discovery-service/    Eureka Server ............................ :8761
├── config-service/       Spring Cloud Config Server ............... :9999
├── config-repo/          fichiers de configuration (lus dans ce dépôt Git)
├── gateway-service/      Spring Cloud Gateway ..................... :8888
├── customer-service/     clients  + serveur MCP ................... :8081
├── inventory-service/    produits + serveur MCP ................... :8082
├── billing-service/      factures + OpenFeign + serveur MCP ....... :8083
├── agent-service/        agent IA, client MCP, Telegram, Discord .. :8070
└── angular-front/        client web ............................... :4200
```

## Architecture

```
  Angular :4200 ──┐   Telegram ──┐   Discord ──┐
                  ▼              ▼             ▼
          ┌──────────────┐   ┌────────────────────────────────┐
          │ gateway :8888│──►│ agent-service :8070             │
          └──────┬───────┘   │ ChatClient (OpenAI) + client MCP│
                 │ lb://     └───────┬──────────┬─────────┬────┘
                 │                   │ MCP (SSE) │         │
     ┌───────────┼──────────────┬────┴─────┐ ┌──┴────┐ ┌──┴────┐
     ▼           ▼              ▼          ▼ ▼       ▼ ▼       ▼
 customer-service :8081   inventory-service :8082   billing-service :8083
   H2 customer-db            H2 product-db             H2 bill-db
          ▲                        ▲                         │
          └──────── OpenFeign ─────┴─────────────────────────┘

  Tous les services s'enregistrent dans Eureka (:8761)
  et lisent leur configuration dans config-service (:9999) ← config-repo (Git)
```

## 1. customer-service

Il gère les clients `Customer` (id, name, email), stockés dans H2 et exposés par Spring Data REST sur `/api/customers`.
- **Projection :** `fullCustomer`.
- **Recherche :** `findByNameContainsIgnoreCase`.
- **Identifiants :** `RestConfig` les expose dans le JSON, car OpenFeign en a besoin côté facturation.
- **Données de test :** 3 clients créés au démarrage.

## 2. inventory-service

Il gère les produits `Product` (id UUID, name, price, quantity), exposés sur `/api/products`.
- **Recherche :** `findByQuantityLessThan`, pour le stock bas.
- **Données de test :** 3 produits créés au démarrage.

## 3. La gateway Spring Cloud Gateway

`gateway-service` (port 8888) est le seul point d'entrée des clients. Elle est réactive (WebFlux) et autorise le front Angular en CORS (`globalcors`).

## 4. Routage statique

Le profil `static` (`application-static.yml`) route vers des adresses fixes :

| Route | Chemin | Cible |
|---|---|---|
| r1 | `/api/customers/**` | `http://localhost:8081` |
| r2 | `/api/products/**` | `http://localhost:8082` |
| r3 | `/api/bills/**`, `/api/fullBill/**` | `http://localhost:8083` |

Lancement : `mvn spring-boot:run -Dspring-boot.run.profiles=static`.

## 5. L'annuaire Eureka

`discovery-service` (`@EnableEurekaServer`, port 8761). Tous les autres services sont clients Eureka et s'y enregistrent sous leur `spring.application.name`. Tableau de bord : `http://localhost:8761`.

## 6. Routage dynamique

Les routes se résolvent par Eureka, sans aucune adresse en dur :

- **Routes nommées :** `application.yml` utilise `lb://CUSTOMER-SERVICE`, `lb://INVENTORY-SERVICE`, `lb://BILLING-SERVICE` et `lb://AGENT-SERVICE`. La répartition de charge se fait côté client.
- **Routes générées :** le bean `DiscoveryClientRouteDefinitionLocator` crée automatiquement une route par service enregistré. Exemple : `http://localhost:8888/customer-service/api/customers`.

## 7. billing-service avec OpenFeign

- `Bill` (id, billingDate, customerId, productItems) et `ProductItem` (productId, quantity, unitPrice) sont stockés localement.
- Le client et les produits ne sont stockés que par leur id. Ils sont récupérés à la demande par deux clients déclaratifs : `CustomerRestClient` et `ProductRestClient` (`@FeignClient(name = "customer-service")` …).
- `BillService` assemble la **facture complète**. Elle est exposée sur `GET /api/fullBill/{id}` et `GET /api/fullBill/customer/{customerId}`.
- Au démarrage, une facture est créée par client, avec tous les produits en quantité aléatoire. Il faut donc lancer billing **après** customer et inventory.

## 8. Le service de configuration

`config-service` (`@EnableConfigServer`, port 9999) lit les fichiers du dossier **`config-repo/` de ce dépôt GitHub** :

| Fichier | Contenu |
|---|---|
| `application.properties` | paramètres communs (`global.params.p1`, `p2`) |
| `customer-service.properties` | `customer.params.x`, `y` |
| `customer-service-dev.properties` | valeurs du profil `dev` |
| `inventory-service.properties`, `billing-service.properties` | paramètres propres |

- **Côté services :** chacun importe sa configuration avec `spring.config.import=optional:configserver:http://localhost:9999`.
- **Vérification :** dans customer-service, `GET /testConfig1` et `GET /testConfig2` affichent les valeurs reçues.
- **Rechargement à chaud :** après un commit dans `config-repo`, un `POST /actuator/refresh` sur customer-service recharge les valeurs (`@RefreshScope`), sans redémarrage.

Pour un dépôt local : `CONFIG_REPO_URI=file:///chemin/vers/micro-services-app`.

## 9. Architecture agentique : agent IA relié par MCP

**Côté micro-services (serveurs MCP).** Chaque service métier ajoute `spring-ai-starter-mcp-server-webmvc` et publie des méthodes `@Tool`, enregistrées par un `MethodToolCallbackProvider` (endpoint SSE `/sse`) :

| Service | Outils MCP |
|---|---|
| customer-service | `getAllCustomers`, `getCustomerById`, `searchCustomers`, `addCustomer` |
| inventory-service | `getAllProducts`, `getProductById`, `getLowStockProducts`, `addProduct` |
| billing-service | `getBillById`, `getCustomerBills` |

**Côté agent (client MCP).** `agent-service` utilise `spring-ai-starter-mcp-client` et ouvre une connexion SSE vers chaque service (`spring.ai.mcp.client.sse.connections.*`). Le `ChatClient` Spring AI reçoit tous ces outils (`defaultToolCallbacks`), un prompt système qui interdit d'inventer des données, et une mémoire de conversation (`MessageChatMemoryAdvisor`, 20 messages par conversation). Le modèle choisit lui-même les outils à appeler.

```bash
curl "http://localhost:8888/chat?query=Quels%20produits%20ont%20moins%20de%2010%20unités%20en%20stock%20?"
```

## 10. Clients Telegram et Discord

| Client | Classe | Activation |
|---|---|---|
| Telegram | `TelegramBot` (TelegramBots 8, long polling) | variable `TELEGRAM_BOT_TOKEN` (créée avec @BotFather) |
| Discord | `DiscordBot` (JDA) | variable `DISCORD_BOT_TOKEN` ; activer l'intent « Message Content » dans le portail développeur |

- **Activation :** chaque bot ne démarre que si son jeton est défini.
- **Mémoire :** chaque chat Telegram ou salon Discord a sa propre conversation avec l'agent.
- **Longueur :** les réponses sont tronquées aux limites des plateformes (4 096 et 2 000 caractères).

## 11. Client Angular

`angular-front` (Angular 19, composants standalone) passe uniquement par la gateway :

| Page | Contenu |
|---|---|
| Clients | liste, lien vers les factures du client |
| Produits | catalogue et stock |
| Factures d'un client | liste avec totaux |
| Détail d'une facture | client, lignes, montants, total |
| Assistant IA | chat avec l'agent (route `/chat` de la gateway) |

## Lancement

Ordre de démarrage (chaque service : `mvn spring-boot:run` dans son dossier) :

```bash
# 1. Infrastructure
discovery-service     # http://localhost:8761
config-service

# 2. Services métier
customer-service
inventory-service
billing-service       # après customer et inventory (jeu de factures)

# 3. Agent (les services MCP doivent déjà tourner)
export OPENAI_API_KEY=...            # jamais dans le dépôt
export TELEGRAM_BOT_TOKEN=...        # optionnel
export DISCORD_BOT_TOKEN=...         # optionnel
agent-service

# 4. Gateway et front
gateway-service       # http://localhost:8888
cd angular-front && npm install && npm start    # http://localhost:4200
```

Tests rapides :

```bash
curl localhost:8888/api/customers
curl localhost:8888/api/products
curl localhost:8888/api/fullBill/1
curl localhost:8888/customer-service/api/customers        # route dynamique
curl localhost:8081/testConfig2                           # configuration centralisée
```

## Captures

Captures prises en lançant réellement les 7 services et le front (Java 21, `mvn package`, puis `java -jar`, dans l'ordre ci-dessus).

**Eureka** : les 6 services sont enregistrés.
![Eureka](captures/01-eureka.png)

**Gateway, route dynamique nommée** : `GET :8888/api/customers` (`lb://CUSTOMER-SERVICE`).
![Gateway](captures/02-gateway-customers.png)

**Gateway, profil `static`** : `GET /api/products` routé vers `http://localhost:8082` (instance lancée sur le port 8889 pour la démonstration).
![Route statique](captures/02b-route-statique.png)

**Route générée par `DiscoveryClientRouteDefinitionLocator`** : `/customer-service/api/customers`.
![Route dynamique](captures/03-route-dynamique.png)

**Facture complète** `/api/fullBill/1` : le client et les produits sont récupérés par OpenFeign.
![Facture](captures/04-fullbill.png)

**Config Server** : `/customer-service/default`, lu dans `config-repo` sur GitHub.
![Config](captures/05-config-server.png)

**Rechargement à chaud** : commit dans `config-repo`, `POST /actuator/refresh`, puis les nouvelles valeurs sans redémarrage.
![Refresh](captures/06-config-refresh.png)

**Agent** : au démarrage, agent-service se connecte en MCP aux trois serveurs (customer, inventory, billing).
![MCP](captures/07-agent-mcp.png)

**Front Angular** : clients, factures d'un client, détail d'une facture, produits.
![Clients](captures/08-angular-clients.png)
![Factures](captures/09-angular-factures.png)
![Détail](captures/10-angular-facture-detail.png)
![Produits](captures/11-angular-produits.png)

### À compléter : conversations avec l'agent IA

Ces captures demandent une clé OpenAI et des jetons de bots, qui ne sont pas dans le dépôt :

- [ ] Agent : une question en REST (`/chat`)
- [ ] Agent sur Telegram
- [ ] Agent sur Discord
- [ ] Front Angular : page Assistant IA

## Conclusion

Chaque service reste autonome : il a son domaine, sa base et son cycle de déploiement.
- **Gateway, Eureka et Config Server** apportent l'infrastructure commune : point d'entrée, découverte et configuration.
- **OpenFeign** rend les appels inter-services aussi simples qu'une interface Java.
- **MCP** ajoute une couche d'intelligence sans toucher au métier. Les services publient leurs opérations, et un seul agent les combine pour répondre à des questions qu'aucun service ne traite seul, comme « le total des factures de Salma ».

Pistes d'amélioration :
- **Résilience :** circuit breaker (Resilience4J) sur les appels Feign.
- **Sécurité :** sécuriser la gateway (Keycloak / OAuth2).
- **Données :** passer à des bases persistantes.

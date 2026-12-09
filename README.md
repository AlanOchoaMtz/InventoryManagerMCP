# Inventory Manager MCP (TRUPPER)

Manage clients, products and orders through a chat. Three services work together:

| Service | Folder | Tech | Role |
|---|---|---|---|
| Java API + MCP server | `src/` | Spring Boot 3.5, Spring AI, H2 | CRUD REST API and 14 MCP tools at `/sse` |
| Chat API | `backend/` | Python, FastAPI | MCP client that runs the Claude tool-calling loop |
| Chat UI | `frontend/` | React, Tailwind, nginx | Web chat |

`React  ->  FastAPI  ->  (MCP over SSE)  ->  Java  ->  H2`

---

# English

## Requirements
- **Docker Desktop**, installed and running (nothing else is needed: Java, Python and Node run inside the containers).
- An **Anthropic API key** (`sk-ant-...`).
- Windows PowerShell to use `start.ps1` (on Mac/Linux see "Without the script").
- Internet access on the first run (downloads images and dependencies).

## Quick start
**1. Get the project**
```powershell
git clone https://github.com/AlanOchoaMtz/InventoryManagerMCP.git
cd InventoryManagerMCP
```

**2. Add your API key to the `.env` file (before running)**
```powershell
Copy-Item .env.example .env
notepad .env
```
In `.env`, paste your key after the equals sign, with no quotes or spaces, then save:
```
ANTHROPIC_API_KEY=sk-ant-your-key-here
```
`.env` is git-ignored, so the key is never uploaded. If you skip this step, `start.ps1` will ask for the key instead.

**3. Run**
```powershell
.\start.ps1
```
1. The script creates `.env` if it is missing and **asks for your API key on every start** (press Enter to keep the one saved in `.env`).
2. It builds and starts the three containers, then waits until they are ready.
3. Open **http://localhost:5173** and chat, for example: "list products" or "create an order with 3 Martillo for client 1".

Other commands:
```powershell
.\start.ps1 -Logs    # start and follow the logs
.\start.ps1 -Down    # stop everything (the database volume is kept)
```

| URL | What |
|---|---|
| http://localhost:5173 | Chat (React) |
| http://localhost:8000/api/health | FastAPI health (shows MCP connection and tool count) |
| http://localhost:8080/swagger-ui.html | Java REST API docs |
| http://localhost:8080/h2-console | H2 console (JDBC URL `jdbc:h2:file:./data/trupper`, user `sa`, empty password) |

## Configuration
Everything is read from one file, the root **`.env`** (git-ignored; template in `.env.example`):

| Variable | Default | Meaning |
|---|---|---|
| `ANTHROPIC_API_KEY` | (empty, required) | Your Anthropic key. Never commit it. |
| `ANTHROPIC_MODEL` | `claude-sonnet-5-5` | Claude model |
| `AI_PROVIDER` | `anthropic` | `anthropic` or `openai` (Java chat endpoint only) |
| `FRONTEND_PORT` / `BACKEND_PORT` / `JAVA_PORT` | `5173` / `8000` / `8080` | Host ports |

The browser never receives the API key: React only calls `/api`, which nginx forwards to FastAPI.

## Without the script (Mac / Linux)
```bash
cp .env.example .env        # then edit .env and set ANTHROPIC_API_KEY
docker compose up --build -d
docker compose down         # to stop
```

## Without Docker
Requires Java 21, Maven 3.9+, Python 3.11+ and Node 20+. Put `ANTHROPIC_API_KEY` in the root `.env`, then in three terminals:
```bash
mvn spring-boot:run                                                          # Java, :8080
cd backend && pip install -r requirements.txt && uvicorn app.main:app --port 8000
cd frontend && npm install && npm run dev                                    # :5173
```

## Troubleshooting
- **"Docker is installed but not running"**: open Docker Desktop and run the script again.
- **Port already in use**: stop local Java/Vite processes or change the ports in `.env`.
- **"Anthropic rejected the API key (401)"**: run `.\start.ps1` and paste a valid key.

## API and MCP tools
- CRUD: `/api/clients`, `/api/products`, `/api/orders`, `/api/order-details` (also `GET /api/orders/{id}/details`). Products have a unique `code`.
- MCP server (SSE): `http://localhost:8080/sse`, no authentication, so keep it on localhost. Tools: `createOrder`, `listOrders`, `getOrder`, `deleteOrder`; `listProducts`, `searchProduct`, `createProduct`, `updateProduct`, `deleteProduct`; `listClients`, `searchClient`, `createClient`, `updateClient`, `deleteClient`. `update*` tools only require the `id`.
- Try it with `npx @modelcontextprotocol/inspector` or `claude mcp add --transport sse trupper http://localhost:8080/sse`.
- Tests: `mvn test`.

---

# Español

## Requisitos
- **Docker Desktop**, instalado y abierto (no hace falta nada más: Java, Python y Node corren dentro de los contenedores).
- Una **API key de Anthropic** (`sk-ant-...`).
- PowerShell de Windows para usar `start.ps1` (en Mac/Linux ver "Sin el script").
- Conexión a internet la primera vez (descarga imágenes y dependencias).

## Inicio rápido
**1. Obtén el proyecto**
```powershell
git clone https://github.com/AlanOchoaMtz/InventoryManagerMCP.git
cd InventoryManagerMCP
```

**2. Agrega tu API key en el archivo `.env` (antes de ejecutar)**
```powershell
Copy-Item .env.example .env
notepad .env
```
En `.env`, pega tu clave después del signo igual, sin comillas ni espacios, y guarda:
```
ANTHROPIC_API_KEY=sk-ant-tu-clave-aqui
```
`.env` está ignorado por git, así que la clave nunca se sube. Si omites este paso, `start.ps1` te pedirá la clave.

**3. Ejecuta**
```powershell
.\start.ps1
```
1. El script crea `.env` si no existe y **pide la API key en cada arranque** (Enter conserva la que está guardada en `.env`).
2. Construye y levanta los tres contenedores, y espera a que estén listos.
3. Abre **http://localhost:5173** y escribe en el chat, por ejemplo: "lista los productos" o "crea una orden con 3 Martillo para el cliente 1".

Otros comandos:
```powershell
.\start.ps1 -Logs    # arranca y sigue los logs
.\start.ps1 -Down    # detiene todo (el volumen de la base de datos se conserva)
```

| URL | Qué es |
|---|---|
| http://localhost:5173 | Chat (React) |
| http://localhost:8000/api/health | Estado de FastAPI (muestra la conexión MCP y el número de tools) |
| http://localhost:8080/swagger-ui.html | Documentación de la API REST de Java |
| http://localhost:8080/h2-console | Consola H2 (JDBC URL `jdbc:h2:file:./data/trupper`, usuario `sa`, sin contraseña) |

## Configuración
Todo se lee de un solo archivo, el **`.env`** de la raíz (ignorado por git; plantilla en `.env.example`):

| Variable | Valor por defecto | Significado |
|---|---|---|
| `ANTHROPIC_API_KEY` | (vacía, obligatoria) | Tu clave de Anthropic. Nunca la subas al repositorio. |
| `ANTHROPIC_MODEL` | `claude-sonnet-5-5` | Modelo de Claude |
| `AI_PROVIDER` | `anthropic` | `anthropic` u `openai` (solo el endpoint de chat de Java) |
| `FRONTEND_PORT` / `BACKEND_PORT` / `JAVA_PORT` | `5173` / `8000` / `8080` | Puertos del equipo |

El navegador nunca recibe la API key: React solo llama a `/api`, que nginx reenvía a FastAPI.

## Sin el script (Mac / Linux)
```bash
cp .env.example .env        # luego edita .env y define ANTHROPIC_API_KEY
docker compose up --build -d
docker compose down         # para detener
```

## Sin Docker
Requiere Java 21, Maven 3.9+, Python 3.11+ y Node 20+. Pon `ANTHROPIC_API_KEY` en el `.env` de la raíz y, en tres terminales:
```bash
mvn spring-boot:run                                                          # Java, :8080
cd backend && pip install -r requirements.txt && uvicorn app.main:app --port 8000
cd frontend && npm install && npm run dev                                    # :5173
```

## Solución de problemas
- **"Docker is installed but not running"**: abre Docker Desktop y vuelve a ejecutar el script.
- **Puerto en uso**: detén los procesos locales de Java/Vite o cambia los puertos en `.env`.
- **"Anthropic rejected the API key (401)"**: ejecuta `.\start.ps1` y pega una clave válida.

## API y tools MCP
- CRUD: `/api/clients`, `/api/products`, `/api/orders`, `/api/order-details` (también `GET /api/orders/{id}/details`). Los productos tienen un `code` único.
- Servidor MCP (SSE): `http://localhost:8080/sse`, sin autenticación, así que mantenlo en localhost. Tools: `createOrder`, `listOrders`, `getOrder`, `deleteOrder`; `listProducts`, `searchProduct`, `createProduct`, `updateProduct`, `deleteProduct`; `listClients`, `searchClient`, `createClient`, `updateClient`, `deleteClient`. Las tools `update*` solo requieren el `id`.
- Pruébalo con `npx @modelcontextprotocol/inspector` o `claude mcp add --transport sse trupper http://localhost:8080/sse`.
- Pruebas: `mvn test`.

# RAG (Spring AI + OpenAI gpt-4o-mini + pgvector)

## Prérequis
- Java 21
- Maven 3.9+
- Docker (pour Postgres + pgvector)
- Variable d'environnement `SPRING_AI_OPENAI_API_KEY`

## Lancer Postgres + pgvector
```bash
docker run -d --name postgres -p 5432:5432   -e POSTGRES_USER=postgres -e POSTGRES_PASSWORD=postgres   pgvector/pgvector:pg16
```

> Si vous voyez une erreur pour `latest`, utilisez un tag explicite comme `:pg16`.

## Démarrer l'app
```bash
export SPRING_AI_OPENAI_API_KEY=sk-...   # Windows PowerShell: $Env:SPRING_AI_OPENAI_API_KEY="sk-..."
./mvnw spring-boot:run   # ou: mvn spring-boot:run
```

## Tester
```bash
# ingestion
curl -X POST "http://localhost:8080/rag/ingest?id=guide" -H "Content-Type: text/plain" --data-binary @README.md

# recherche
curl "http://localhost:8080/rag/search?q=Spring%20AI"

# réponse RAG
curl "http://localhost:8080/rag/ask?q=Explique%20le%20RAG"
```

# RAG Knowledge Base Module

## Database Design

The RAG module stores structured metadata in MySQL and semantic vectors in Elasticsearch.

Tables:

- `kb_space`: logical knowledge base space, such as payment customer SOP.
- `kb_document`: uploaded document metadata, file hash, status and chunk count.
- `kb_document_chunk`: normalized chunk text and chunk order.

SQL:

- `docker/mysql/init/002_knowledge_schema.sql`

## Elasticsearch Mapping

Index:

- `kb_document_chunk_index`

Mapping:

- `docker/elasticsearch/kb_document_chunk_mapping.json`

Important fields:

- `content`: text used for display and future hybrid search.
- `content_vector`: `dense_vector`, default dimension `1536`, cosine similarity.
- `space_id`: knowledge space filter.
- `enabled`: soft availability flag for retrieval.

## Test Data

Sample Markdown SOP:

- `test-data/refund-failure-sop.md`

## API Flow

Upload:

```bash
curl -X POST "http://localhost:8080/api/knowledge/upload" \
  -H "Authorization: Bearer <token>" \
  -F "spaceId=1" \
  -F "tags=refund,sop,payment" \
  -F "file=@test-data/refund-failure-sop.md"
```

Search:

```bash
curl -X POST "http://localhost:8080/api/knowledge/search" \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d "{\"query\":\"退款失败 BALANCE_NOT_ENOUGH 怎么处理？\",\"spaceId\":1,\"topK\":5}"
```

Chat:

```bash
curl -X POST "http://localhost:8080/api/chat" \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d "{\"question\":\"订单10086退款失败怎么办？\",\"spaceId\":1,\"topK\":5}"
```

## Why Chunk This Way

The current chunk strategy uses a target size of `800` characters and an overlap of `120` characters.

Reasons:

- `800` characters is small enough to keep retrieval focused and large enough to preserve payment SOP steps.
- Sentence and paragraph boundaries are preferred, so chunks do not cut business rules in the middle.
- `120` characters of overlap reduces context loss between adjacent chunks, especially for cause and action pairs.

## What Embedding Does

Embedding converts chunk text and user queries into high-dimensional vectors. Similar meaning produces nearby vectors, so the system can retrieve knowledge even when the user does not use the exact same words as the SOP.

## Why Elasticsearch Vector

Elasticsearch is a strong fit for enterprise knowledge bases because it supports:

- vector retrieval with `dense_vector`;
- metadata filtering by space, role, department, tags and status;
- future hybrid search with BM25 plus vector score;
- one operational stack for full-text search, vector search and observability.

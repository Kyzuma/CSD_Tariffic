from pinecone import Pinecone
import os
import dotenv
import pandas as pd

dotenv.load_dotenv()


pc = Pinecone(
        api_key=os.environ.get("PINECONE_API_KEY")
    )

index_name = "hs-code-index"

# Create index if it doesn't exist
existing_indexes = [idx.name for idx in pc.list_indexes()]
if index_name not in existing_indexes:
    pc.create_index_for_model(
        name=index_name,
        cloud="aws",
        region="us-east-1",
        embed={
            "model":"llama-text-embed-v2",
            "field_map":{"text": "description"}
        }
    )
else:
    print(f"Index {index_name} already exists, skipping creation...")

index = pc.Index(index_name)

# Get hscode csv
hs_docs = pd.read_excel("hscode.xlsx", dtype={"HS6": str})

print(hs_docs.head())


# Convert DataFrame to list of dictionaries
hs_docs_list = hs_docs.to_dict('records')

# # Upsert into Pinecone
# vectors = []
# for data in hs_docs_list:
#     # Clean the data to avoid NaN values
#     hs_code = str(data["HS6"]) if pd.notna(data["HS6"]) else ""
#     description = str(data["HS Description"]) if pd.notna(data["HS Description"]) else ""
    
#     # Skip if essential data is missing
#     if not hs_code or not description or hs_code == "nan" or description == "nan":
#         continue
        
#     vectors.append({
#         "id": hs_code,
#         "description": description,
#         "metadata": hs_code + " " + description,
#     })

# # Batch upsert
# batch_size = 50
# for i in range(0, len(vectors), batch_size):
#     batch = vectors[i:i + batch_size]
#     index.upsert_records(records=batch, namespace="hs_code")
#     print(f"Upserted batch {i//batch_size + 1}")

# print(f"Successfully upserted {len(vectors)} vectors to Pinecone")
# index.upsert_records(records=vectors, namespace="hs_code")
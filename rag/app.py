from flask import Flask, request, jsonify
from flask_cors import CORS
from flasgger import Swagger
from hscodeRAG import hscodeRAG
from langchain_google_genai import ChatGoogleGenerativeAI
from pinecone import Pinecone
import os
import dotenv

dotenv.load_dotenv()

# Create Flask app
app = Flask(__name__)

# Enable CORS for all routes
CORS(
    app,
    resources={
        r"/*": {
            "origins": [
                "http://localhost:5173",
                "https://tariff.kainoaho.com",
                "https://trade-term-hub.kainoaho.com",
                "http://trade-term-hub.kainoaho.com",
            ]
        }
    },  # restrict to your frontend origin
    supports_credentials=True,  # ensure Access-Control-Allow-Credentials: true
    allow_headers=["*"],
    methods=["GET", "POST", "OPTIONS"],
)

# Initialize Swagger
swagger = Swagger(
    app,
    template={
        "swagger": "2.0",
        "info": {
            "title": "HS Code RAG API",
            "description": "API for HS Code prediction using Retrieval-Augmented Generation (RAG) with Google Gemini and Pinecone",
        },
        "basePath": "/",
        "schemes": ["http", "https"],
        "tags": [
            {"name": "Health Check", "description": "API healthcheck endpoint"},
            {
                "name": "HS Code Prediction",
                "description": "HS Code prediction using RAG",
            },
        ],
    },
)

# Use Google Gemini instead of HuggingFace
# You'll need to set GOOGLE_API_KEY in your .env file
llm = ChatGoogleGenerativeAI(
    model="gemini-2.5-flash-lite",
    google_api_key=os.environ.get("GOOGLE_API_KEY"),
    temperature=0.8,
)

# Pinecone
pc = Pinecone(api_key=os.environ.get("PINECONE_API_KEY"))
index = pc.Index("hs-code-index")


# Routes
@app.route("/health")
def home():
    """
    Health Check Endpoint
    This endpoint checks if the API is running and healthy.
    ---
    tags:
      - Health Check
    responses:
      200:
        description: API is running successfully
        schema:
          type: object
          properties:
            message:
              type: string
              example: "WORKING!"
        examples:
          application/json:
            message: "WORKING!"
    """
    return jsonify(
        {
            "message": "WORKING!",
        }
    )


@app.route("/predict", methods=["POST"])
def health_check():
    """
    Predict HS Code using RAG
    This endpoint uses Retrieval-Augmented Generation to predict the appropriate HS Code based on a product description.
    ---
    tags:
      - HS Code Prediction
    consumes:
      - application/json
    produces:
      - application/json
    parameters:
      - in: body
        name: body
        description: Product description to predict HS Code
        required: true
        schema:
          type: object
          required:
            - request
          properties:
            request:
              type: string
              description: Product description or query
              example: "Laptop computers with 16GB RAM and 512GB SSD"
    responses:
      200:
        description: Successful prediction
        schema:
          type: object
          properties:
            status:
              type: string
              description: Status of the request
              example: "success"
            query:
              type: string
              description: The original query sent by the user
              example: "Laptop computers with 16GB RAM and 512GB SSD"
            hscode:
              type: string
              description: The predicted HS Code
              example: "847130"
        examples:
          application/json:
            status: "success"
            query: "Laptop computers with 16GB RAM and 512GB SSD"
            hscode: "847130"
      400:
        description: Bad request - missing or invalid input
        schema:
          type: object
          properties:
            error:
              type: string
              description: Error message
              example: "Missing 'request' field in body"
        examples:
          application/json:
            error: "Missing 'request' field in body"
      500:
        description: Internal server error
        schema:
          type: object
          properties:
            error:
              type: string
              description: Error type
              example: "Internal server error"
            query:
              type: string
              description: The original query
            hscode:
              type: string
              description: Empty HS code (error case)
            message:
              type: string
              description: Detailed error message
        examples:
          application/json:
            error: "Internal server error"
            query: "Sample query"
            hscode: ""
            message: "Detailed error description"
    """

    try:
        # Get the body of the request
        body = request.get_json()

        # Check if request body exists and has the 'request' field
        if not body:
            return jsonify({"error": "No JSON body provided"}), 400

        if "request" not in body:
            return jsonify({"error": "Missing 'request' field in body"}), 400

        query = body["request"]

        # Call the RAG function with the initialized vectorstore and llm
        hscode = hscodeRAG(query, index, llm)

        response = {
            "status": "success",
            "query": query,
            "hscode": hscode,
        }

        return jsonify(response)

    except Exception as e:
        return jsonify(
            {
                "error": "Internal server error",
                "query": query,
                "hscode": "",
                "message": str(e),
            }
        ), 500


if __name__ == "__main__":
    # Run the app
    app.run(host="0.0.0.0", port=5000, debug=False)

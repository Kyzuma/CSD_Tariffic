from flask import Flask, request, jsonify
from flask_cors import CORS
from hscodeRAG import hscodeRAG
from langchain_google_genai import ChatGoogleGenerativeAI
from pinecone import Pinecone
import os
import dotenv

dotenv.load_dotenv()

# Create Flask app
app = Flask(__name__)

# Enable CORS for all routes
CORS(app)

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
@app.route('/')
def home():
    """Home page route"""
    return jsonify({
        "message": "WORKING!",
    })

@app.route('/predict', methods=['POST'])
def health_check():
    """RAG Endpoint"""
    
    try:
        # Get the body of the request
        body = request.get_json()
        
        # Check if request body exists and has the 'request' field
        if not body:
            return jsonify({"error": "No JSON body provided"}), 400
        
        if 'request' not in body:
            return jsonify({"error": "Missing 'request' field in body"}), 400
        
        query = body['request']

        # Call the RAG function with the initialized vectorstore and llm
        hscode = hscodeRAG(query, index, llm)

        response = {
            "status": "success",
            "query": query,
            "hscode": hscode,
        }
        
        return jsonify(response)
        
    except Exception as e:
        return jsonify({
            "error": "Internal server error",
            "query": query,
            "hscode": "",
            "message": str(e)
        }), 500

if __name__ == '__main__':
    # Run the app
    app.run(host='0.0.0.0', port=5000, debug=False)

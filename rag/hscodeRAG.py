def hscodeRAG(query, vectorstore, llm):
    """
    RAG function that retrieves relevant documents from vectorstore and generates response using LLM
    """

    try:
        # Retrieve relevant documents from the vectorstore
        relevant_docs = vectorstore.search(
            namespace="hs_code",
            query={"inputs": {"text": query}, "top_k": 5},
        )
        
        context = relevant_docs["result"]["hits"]


        # Create a prompt that includes the context and the user query
        prompt = f"""
            Based on the product name given by the user, and the possible hs codes from the context, please return the most relevant hs code.
            If you can't identify a specific HS code from the context, please suggest one.

            User Product Name: 
            {query}

            Context:
            {context}

            Return format:
            "<HS Code>"

            """

        # Get response from the LLM with the enhanced prompt
        response = llm.invoke(prompt)

        return response.content
    except Exception as e:
        print(f"Error in hscodeRAG: {e}")
        return "Error in hscodeRAG"

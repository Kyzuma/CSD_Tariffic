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
        Based on the product name given by the user and the possible HS codes from the context, return the THREE most relevant HS codes.

        User Product Name: 
        {query}

        Context:
        {context}

        Requirements:
        - Return exactly 3 HS codes, ranked by relevance (most relevant first)
        - If you can't find 3 relevant codes in the context, suggest appropriate ones
        - Return only the 6-digit HS code numbers

        Return format:
        "[<HS Code>", "<HS Code>", "<HS Code>]"
        """

        # Get response from the LLM with the enhanced prompt
        response = llm.invoke(prompt)
        print(response)

        return response.content
    except Exception as e:
        print(f"Error in hscodeRAG: {e}")
        return "Error in hscodeRAG"

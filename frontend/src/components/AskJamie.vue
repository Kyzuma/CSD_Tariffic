<template>
  <div class="search-container">
    <div class="search-section">
      <h1>Search</h1>
      <form @submit.prevent="submitRequest" class="search-form">
        <input
          v-model="searchQuery"
          type="text"
          placeholder="Enter your search query..."
          class="search-input"
          :disabled="loading"
        />
        <button type="submit" class="submit-btn" :disabled="loading || !searchQuery.trim()">
          {{ loading ? 'Searching...' : 'Enter' }}
        </button>
      </form>
    </div>

    <div v-if="error" class="error-message">
      <p>Error: {{ error }}</p>
    </div>

    <div v-if="responseData" class="results-section">
      <h2>Results</h2>
      <div class="json-display">
        <pre>{{ JSON.stringify(responseData, null, 2) }}</pre>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'SearchComponent',
  data() {
    return {
      searchQuery: '',
      responseData: null,
      loading: false,
      error: null
    }
  },
  methods: {
    async submitRequest() {
      if (!this.searchQuery.trim()) return;

      this.loading = true;
      this.error = null;
      this.responseData = null;

      try {

        // where should i send this thing to 😭
        const response = await fetch('/api/search', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
          },
          body: JSON.stringify({
            request: this.searchQuery
          })
        });

        if (!response.ok) {
          throw new Error(`HTTP error! status: ${response.status}`);
        }

        const data = await response.json();
        this.responseData = data;
      } catch (err) {
        this.error = err.message;
        console.error('Request failed:', err);
      } finally {
        this.loading = false;
      }
    }
  }
}
</script>

<style scoped>
.search-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
}

.search-section {
  margin-bottom: 30px;
}

h1 {
  color: #333;
  margin-bottom: 20px;
  text-align: center;
}

.search-form {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

.search-input {
  flex: 1;
  padding: 12px 16px;
  font-size: 16px;
  border: 2px solid #ddd;
  border-radius: 8px;
  outline: none;
  transition: border-color 0.3s ease;
}

.search-input:focus {
  border-color: #007bff;
}

.search-input:disabled {
  background-color: #f5f5f5;
  cursor: not-allowed;
}

.submit-btn {
  padding: 12px 24px;
  font-size: 16px;
  background-color: #007bff;
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  transition: background-color 0.3s ease;
  white-space: nowrap;
}

.submit-btn:hover:not(:disabled) {
  background-color: #0056b3;
}

.submit-btn:disabled {
  background-color: #6c757d;
  cursor: not-allowed;
}

.error-message {
  background-color: #f8d7da;
  border: 1px solid #f5c6cb;
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 20px;
  color: #721c24;
}

.results-section {
  margin-top: 30px;
}

h2 {
  color: #333;
  margin-bottom: 15px;
}

.json-display {
  background-color: #f8f9fa;
  border: 1px solid #dee2e6;
  border-radius: 8px;
  padding: 16px;
  overflow-x: auto;
}

.json-display pre {
  margin: 0;
  font-family: 'Courier New', Courier, monospace;
  font-size: 14px;
  line-height: 1.4;
  color: #333;
  white-space: pre-wrap;
  word-wrap: break-word;
}

@media (max-width: 600px) {
  .search-form {
    flex-direction: column;
  }
  
  .submit-btn {
    align-self: stretch;
  }
}
</style>
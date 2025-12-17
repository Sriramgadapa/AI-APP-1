import { GoogleGenerativeAI } from '@google/generative-ai';

/**
 * GeminiService: Wrapper for Google Gemini API in web frontend
 * Provides AI capabilities for the NeuroCore web interface
 */
class GeminiService {
  constructor() {
    // Initialize with API key from environment variable
    const apiKey = import.meta.env.VITE_GEMINI_API_KEY;
    
    if (!apiKey) {
      console.warn('Gemini API key not found. Please set VITE_GEMINI_API_KEY in .env file');
    }
    
    this.genAI = new GoogleGenerativeAI(apiKey || '');
    this.model = this.genAI.getGenerativeModel({ model: 'gemini-1.5-flash' });
  }

  /**
   * Generate content from a text prompt
   * @param {string} prompt - The text prompt to send to Gemini
   * @returns {Promise<string>} The generated text response
   */
  async generateContent(prompt) {
    try {
      console.log('Sending prompt to Gemini:', prompt);
      const result = await this.model.generateContent(prompt);
      const response = await result.response;
      const text = response.text();
      console.log('Gemini response:', text);
      return text;
    } catch (error) {
      console.error('Gemini API error:', error);
      throw new Error(`Gemini API error: ${error.message}`);
    }
  }

  /**
   * Generate content with streaming response
   * @param {string} prompt - The text prompt to send to Gemini
   * @param {function} onChunk - Callback function for each chunk
   */
  async generateContentStream(prompt, onChunk) {
    try {
      const result = await this.model.generateContentStream(prompt);
      
      for await (const chunk of result.stream) {
        const chunkText = chunk.text();
        if (onChunk) {
          onChunk(chunkText);
        }
      }
    } catch (error) {
      console.error('Gemini streaming error:', error);
      throw new Error(`Gemini streaming error: ${error.message}`);
    }
  }

  /**
   * Analyze automation command
   * @param {string} command - User command to analyze
   * @returns {Promise<Object>} Command analysis with intent, apps, actions
   */
  async analyzeCommand(command) {
    const prompt = `
      Analyze this automation command and extract the following:
      1. Primary intent (what the user wants to do)
      2. Target apps (which apps to use)
      3. Actions (what actions to perform)
      4. Parameters (any specific values like times, names, etc.)
      
      Command: "${command}"
      
      Respond in JSON format:
      {
        "intent": "description of intent",
        "apps": ["app1", "app2"],
        "actions": ["action1", "action2"],
        "parameters": {"key": "value"}
      }
    `;

    try {
      const response = await this.generateContent(prompt);
      // Parse JSON response
      const jsonMatch = response.match(/\{[\s\S]*\}/);
      if (jsonMatch) {
        return JSON.parse(jsonMatch[0]);
      }
      return {
        intent: 'unknown',
        apps: [],
        actions: [],
        parameters: {}
      };
    } catch (error) {
      console.error('Failed to analyze command:', error);
      return {
        intent: 'unknown',
        apps: [],
        actions: [],
        parameters: {}
      };
    }
  }

  /**
   * Generate natural language response
   * @param {string} context - Context for the response
   * @param {string} query - User query
   * @returns {Promise<string>} Generated response
   */
  async generateResponse(context, query) {
    const prompt = `
      Context: ${context}
      User query: ${query}
      
      Provide a helpful, concise response as the NeuroCore AI assistant.
    `;

    return await this.generateContent(prompt);
  }

  /**
   * Correct logic errors in user input
   * @param {string} input - User input to correct
   * @returns {Promise<string>} Corrected input
   */
  async correctLogicErrors(input) {
    const prompt = `
      Correct any logic errors in this input:
      "${input}"
      
      Common errors to fix:
      - Invalid times (e.g., 16:60 -> 17:00)
      - Invalid dates (e.g., 32nd December -> 1st January)
      - Hour overflow (e.g., 25 hours -> 1 day 1 hour)
      
      Return only the corrected input, nothing else.
    `;

    return await this.generateContent(prompt);
  }

  /**
   * Generate command suggestions based on context
   * @param {string} partialCommand - Partial command typed by user
   * @returns {Promise<Array<string>>} Array of suggested commands
   */
  async suggestCommands(partialCommand) {
    const prompt = `
      Based on this partial command: "${partialCommand}"
      
      Suggest 3-5 complete automation commands that the user might want to execute.
      Focus on common tasks like:
      - Opening apps
      - Sending messages
      - Playing media
      - Multi-app workflows
      
      Return only the commands, one per line.
    `;

    try {
      const response = await this.generateContent(prompt);
      return response.split('\n').filter(line => line.trim().length > 0);
    } catch (error) {
      console.error('Failed to generate suggestions:', error);
      return [];
    }
  }
}

// Export singleton instance
export default new GeminiService();

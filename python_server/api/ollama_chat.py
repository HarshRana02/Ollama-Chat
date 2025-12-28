# This Flask server acts as a backend for an Android chat application.
# Processes chat messages from an Android app and responds using the Ollama API.

'''
Flask: flask application for flask server
request: to handle incoming HTTP requests
jsonify: to handle JSON responses

Ollama: ollama client for interacting with the Ollama API
'''
from flask import Flask, request, jsonify
import ollama
import os
import dotenv

dotenv.load_dotenv()

'''
Initialize Flask application
'''
app = Flask(__name__)

'''
Define chat route. Handles POST requests from the Android app.
'''
@app.route('/chat', methods=['POST'])
def chat(): # This function executes every time a POST request is made to /chat
    '''
    Handles incoming chat messages from the Android app in JSON and convert them into dictionary
    '''
    try:
        data = request.get_json()
        if not data:
            return jsonify({"Error": "Invalid JSON payload"}), 400
        '''
        Extracts the 'message' field from the JSON data like {"message": "Hello, how are you?"}
        '''
        user_message = data.get("message")
    except Exception:
        return jsonify({"Error": "Bad Request"}), 400

    if not user_message:
        return jsonify({"Error": "No message provided"}), 400
    
    try:
        '''
        response = ollama.chat(): this function communicates eith the ollama API
        model="gemma:2b": specifies the model to use for generating responses
        messages=[{"role": "user", "content": user_message},]: This is the actual message payload sent to the model.
        '''
        response = ollama.chat(model="gemma:2b", messages=[{"role": "user", "content": user_message},])
        '''
        If the call is successful, this line extracts the model's reply from the response dictionary and sends it back to the Android app in JSON format.
        '''
        if 'message' in response and 'content' in response['message']:
            return jsonify({"reply": response['message']['content']})
        else:
            return jsonify({"error": "Invalid response format from Ollama"}), 500
    
    except Exception as e:
        print(f"Error: {e}")
        return jsonify({"error": "Failed to connnect to Ollama"}), 500

if __name__=="__main__":
    '''
    host='0.0.0.0': This allows the server on the same local network 
    port=5000: This specifies the port on which the server will listen for incoming requests.
    '''
    app.run(host='0.0.0.0', port=5002)
from flask import Flask, render_template, request, jsonify
import requests

app = Flask(__name__)

BACKEND_URL = "http://localhost:8080"  # Spring Boot backend

@app.route('/')
def index():
    return render_template('index.html')

@app.route("/api/transactions", methods=["GET"])
def get_transactions():
    try:
        response = requests.get(f"{BACKEND_URL}/api/transactions")
        response.raise_for_status()
        return jsonify(response.json())
    except Exception as e:
        print(str(e))
        return jsonify({"error": str(e)}), 500

@app.route("/api/transactions", methods=["POST"])
def add_transaction():
    try:
        data = request.json
        response = requests.post(f"{BACKEND_URL}/api/transactions", json=data)
        response.raise_for_status()
        return jsonify(response.json())
    except Exception as e:
        print(str(e))
        return jsonify({"error": str(e)}), 500

if __name__ == "__main__":
    app.run(debug=True, port=5000)

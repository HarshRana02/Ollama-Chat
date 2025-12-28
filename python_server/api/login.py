# LOGIN Flask API

from flask import Flask, request, jsonify
from flask_sqlalchemy import SQLAlchemy
from werkzeug.security import check_password_hash
from sqlalchemy.exc import SQLAlchemyError
import os
import dotenv

dotenv.load_dotenv()

app = Flask(__name__)

# Database Configuration

db_user = os.getenv("DB_USER")
db_password = os.getenv("DB_PASSWORD")
db_host = os.getenv("DB_HOST")
db_port = os.getenv("DB_PORT")
db_name = os.getenv("DB_NAME")

app.config['SQLALCHEMY_DATABASE_URI'] = (f"postgresql://{db_user}:{db_password}@{db_host}:{db_port}/{db_name}")

app.config['SQLALCHEMY_TRACK_MODIFICATIONS'] = False

db = SQLAlchemy(app)

class User(db.Model):
    id = db.Column(db.Integer, primary_key=True)
    email = db.Column(db.String(180), unique=True, nullable=False)
    phone_number = db.Column(db.String(20), unique=True, nullable=True)
    username = db.Column(db.String(50), unique=False, nullable=False)
    password_hash = db.Column(db.String(256), nullable=False)
    ip_address = db.Column(db.String(45), unique=True, nullable=True)

@app.route('/', methods=['GET'])
def home(): 
    return "Hello"

@app.route('/login', methods=['POST'])
def login():
    try:
        data = request.get_json()
        if not data:
            return jsonify({"Error": "Invalid JSON payload"}), 400
            
        email = data.get('email')
        password = data.get('password')

        if not email:
            return jsonify({"Error": "Email required"}), 400
        if not password:
            return jsonify({"Error": "Password required"}), 400

        user = User.query.filter_by(email=email).first()
        
        if not user or not check_password_hash(user.password_hash, password):
            return jsonify({"Error": "Invalid email or password"}), 401
        
        return jsonify({"message": "Login successful"}), 200

    except SQLAlchemyError as e:
        return jsonify({"Error": "Database error occurred"}), 500
    except Exception as e:
        return jsonify({"Error": f"An unexpected error occurred: {str(e)}"}), 500

if __name__ == '__main__':
    with app.app_context():
        db.create_all()
    app.run(host='0.0.0.0', port=5001)
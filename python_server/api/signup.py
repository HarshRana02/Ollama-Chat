# SIGNUP Flask API

from flask import Flask, request, jsonify
from flask_sqlalchemy import SQLAlchemy
from sqlalchemy.exc import SQLAlchemyError, IntegrityError
from werkzeug.security import generate_password_hash, check_password_hash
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

    def set_password(self, password):
        self.password_hash = generate_password_hash(password)

    def check_password(self, password):
        return check_password_hash(self.password_hash, password)
    
@app.route('/signup', methods=['POST'])
def signup():
    try:
        data = request.get_json()
        if not data:
            return jsonify({"Error": "Invalid JSON payload"}), 400

        username = data.get('username')
        email = data.get('email')
        password = data.get('password')

        if not username:
            return jsonify({"Error": "Username required"}), 400
        if not email:
            return jsonify({"Error": "Email required"}), 400
        if not password:
            return jsonify({"Error": "Password required"}), 400

        if User.query.filter_by(email=email).first():
            return jsonify({"Error": "Email already exists"}), 409
        if User.query.filter_by(username=username).first():
            return jsonify({"Error": "Username already exists"}), 409

        new_user = User(username=username, email=email)
        new_user.set_password(password)
        
        db.session.add(new_user)
        db.session.commit()

        return jsonify({"message": "User created successfully"}), 201

    except IntegrityError:
        db.session.rollback()
        return jsonify({"Error": "Database integrity error (duplicate data)"}), 409
    except SQLAlchemyError as e:
        db.session.rollback()
        return jsonify({"Error": "Database error occurred"}), 500
    except Exception as e:
        return jsonify({"Error": f"An unexpected error occurred: {str(e)}"}), 500

if __name__ == '__main__':
    with app.app_context():
        db.create_all()
    app.run(host='0.0.0.0', port=5000)
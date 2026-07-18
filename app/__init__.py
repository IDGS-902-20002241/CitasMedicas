from flask import Flask, jsonify
from flask_cors import CORS

from .config import Config
from .extensions import db, migrate
from .routes.citas import citas_bp


def create_app():
    app = Flask(__name__)
    app.config.from_object(Config)

    db.init_app(app)
    migrate.init_app(app, db)
    CORS(app)

    app.register_blueprint(citas_bp)

    @app.get("/")
    def inicio():
        return jsonify(
            {
                "mensaje": "API de citas médicas funcionando",
                "documentacion": "/api/citas",
            }
        )

    @app.errorhandler(404)
    def recurso_no_encontrado(_error):
        return jsonify({"error": "Recurso no encontrado"}), 404

    @app.errorhandler(405)
    def metodo_no_permitido(_error):
        return jsonify({"error": "Método HTTP no permitido"}), 405

    @app.errorhandler(500)
    def error_interno(_error):
        db.session.rollback()
        return jsonify({"error": "Error interno del servidor"}), 500

    return app


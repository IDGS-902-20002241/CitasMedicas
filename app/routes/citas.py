import re
from datetime import datetime

from flask import Blueprint, jsonify, request
from sqlalchemy.exc import SQLAlchemyError

from ..extensions import db
from ..models import Cita


citas_bp = Blueprint("citas", __name__, url_prefix="/api")

ESTADOS_VALIDOS = {"PENDIENTE", "CONFIRMADA", "ATENDIDA", "CANCELADA"}
CORREO_REGEX = re.compile(r"^[^\s@]+@[^\s@]+\.[^\s@]+$")
TELEFONO_REGEX = re.compile(r"^[0-9+()\-\s]{7,20}$")


def texto_limpio(datos, campo):
    valor = datos.get(campo)
    return valor.strip() if isinstance(valor, str) else valor


def convertir_fecha(valor):
    try:
        return datetime.strptime(valor, "%Y-%m-%d").date()
    except (TypeError, ValueError):
        return None


def convertir_hora(valor):
    try:
        return datetime.strptime(valor, "%H:%M").time()
    except (TypeError, ValueError):
        return None


def validar_datos(datos, es_actualizacion=False):
    errores = {}
    campos_obligatorios = [
        "paciente_nombre",
        "paciente_telefono",
        "medico",
        "especialidad",
        "fecha",
        "hora",
        "motivo",
    ]

    if not es_actualizacion:
        for campo in campos_obligatorios:
            if not texto_limpio(datos, campo):
                errores[campo] = "Este campo es obligatorio"

    if "paciente_nombre" in datos:
        nombre = texto_limpio(datos, "paciente_nombre")
        if not nombre:
            errores["paciente_nombre"] = "El nombre es obligatorio"
        elif len(nombre) < 3:
            errores["paciente_nombre"] = "Debe contener al menos 3 caracteres"
        elif len(nombre) > 120:
            errores["paciente_nombre"] = "No debe superar 120 caracteres"

    if "paciente_telefono" in datos:
        telefono = texto_limpio(datos, "paciente_telefono")
        if not telefono:
            errores["paciente_telefono"] = "El teléfono es obligatorio"
        elif not TELEFONO_REGEX.fullmatch(telefono):
            errores["paciente_telefono"] = "Ingresa un teléfono válido"

    if "paciente_correo" in datos:
        correo = texto_limpio(datos, "paciente_correo")
        if correo and not CORREO_REGEX.fullmatch(correo):
            errores["paciente_correo"] = "Ingresa un correo válido"
        elif correo and len(correo) > 120:
            errores["paciente_correo"] = "No debe superar 120 caracteres"

    for campo, limite in (("medico", 120), ("especialidad", 100), ("motivo", 300)):
        if campo in datos:
            valor = texto_limpio(datos, campo)
            if not valor:
                errores[campo] = "Este campo es obligatorio"
            elif len(valor) < 3:
                errores[campo] = "Debe contener al menos 3 caracteres"
            elif len(valor) > limite:
                errores[campo] = f"No debe superar {limite} caracteres"

    if "fecha" in datos and not convertir_fecha(datos.get("fecha")):
        errores["fecha"] = "Usa el formato YYYY-MM-DD"

    if "hora" in datos and not convertir_hora(datos.get("hora")):
        errores["hora"] = "Usa el formato HH:MM"

    if "estado" in datos:
        estado = str(datos.get("estado", "")).strip().upper()
        if estado not in ESTADOS_VALIDOS:
            errores["estado"] = (
                "Debe ser PENDIENTE, CONFIRMADA, ATENDIDA o CANCELADA"
            )

    return errores


def aplicar_datos(cita, datos):
    campos_texto = [
        "paciente_nombre",
        "paciente_telefono",
        "paciente_correo",
        "medico",
        "especialidad",
        "motivo",
    ]
    for campo in campos_texto:
        if campo in datos:
            valor = texto_limpio(datos, campo)
            setattr(cita, campo, valor or None if campo == "paciente_correo" else valor)

    if "fecha" in datos:
        cita.fecha = convertir_fecha(datos["fecha"])
    if "hora" in datos:
        cita.hora = convertir_hora(datos["hora"])
    if "estado" in datos:
        cita.estado = str(datos["estado"]).strip().upper()


@citas_bp.get("/salud")
def comprobar_salud():
    return jsonify({"estado": "ok", "mensaje": "Servidor Flask disponible"})


@citas_bp.get("/citas")
def listar_citas():
    citas = Cita.query.order_by(Cita.fecha.asc(), Cita.hora.asc()).all()
    return jsonify([cita.to_dict() for cita in citas])


@citas_bp.get("/citas/<int:cita_id>")
def obtener_cita(cita_id):
    cita = db.get_or_404(Cita, cita_id, description="Cita no encontrada")
    return jsonify(cita.to_dict())


@citas_bp.post("/citas")
def crear_cita():
    datos = request.get_json(silent=True)
    if not isinstance(datos, dict):
        return jsonify({"error": "Debes enviar un objeto JSON válido"}), 400

    errores = validar_datos(datos)
    if errores:
        return jsonify({"error": "Datos inválidos", "detalles": errores}), 400

    cita = Cita()
    aplicar_datos(cita, datos)
    if "estado" not in datos:
        cita.estado = "PENDIENTE"

    try:
        db.session.add(cita)
        db.session.commit()
        return jsonify({"mensaje": "Cita creada correctamente", "cita": cita.to_dict()}), 201
    except SQLAlchemyError:
        db.session.rollback()
        return jsonify({"error": "No fue posible guardar la cita"}), 500


@citas_bp.put("/citas/<int:cita_id>")
def actualizar_cita(cita_id):
    cita = db.get_or_404(Cita, cita_id, description="Cita no encontrada")
    datos = request.get_json(silent=True)
    if not isinstance(datos, dict) or not datos:
        return jsonify({"error": "Debes enviar datos JSON para actualizar"}), 400

    errores = validar_datos(datos, es_actualizacion=True)
    if errores:
        return jsonify({"error": "Datos inválidos", "detalles": errores}), 400

    aplicar_datos(cita, datos)
    try:
        db.session.commit()
        return jsonify(
            {"mensaje": "Cita actualizada correctamente", "cita": cita.to_dict()}
        )
    except SQLAlchemyError:
        db.session.rollback()
        return jsonify({"error": "No fue posible actualizar la cita"}), 500


@citas_bp.delete("/citas/<int:cita_id>")
def eliminar_cita(cita_id):
    cita = db.get_or_404(Cita, cita_id, description="Cita no encontrada")
    try:
        db.session.delete(cita)
        db.session.commit()
        return jsonify({"mensaje": "Cita eliminada correctamente"})
    except SQLAlchemyError:
        db.session.rollback()
        return jsonify({"error": "No fue posible eliminar la cita"}), 500


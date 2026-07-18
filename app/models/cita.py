from datetime import datetime, timezone

from ..extensions import db


class Cita(db.Model):
    __tablename__ = "citas"

    id = db.Column(db.Integer, primary_key=True)
    paciente_nombre = db.Column(db.String(120), nullable=False)
    paciente_telefono = db.Column(db.String(20), nullable=False)
    paciente_correo = db.Column(db.String(120), nullable=True)
    medico = db.Column(db.String(120), nullable=False)
    especialidad = db.Column(db.String(100), nullable=False)
    fecha = db.Column(db.Date, nullable=False, index=True)
    hora = db.Column(db.Time, nullable=False)
    motivo = db.Column(db.String(300), nullable=False)
    estado = db.Column(db.String(20), nullable=False, default="PENDIENTE")
    creado_en = db.Column(
        db.DateTime,
        nullable=False,
        default=lambda: datetime.now(timezone.utc).replace(tzinfo=None),
    )
    actualizado_en = db.Column(
        db.DateTime,
        nullable=False,
        default=lambda: datetime.now(timezone.utc).replace(tzinfo=None),
        onupdate=lambda: datetime.now(timezone.utc).replace(tzinfo=None),
    )

    def to_dict(self):
        return {
            "id": self.id,
            "paciente_nombre": self.paciente_nombre,
            "paciente_telefono": self.paciente_telefono,
            "paciente_correo": self.paciente_correo,
            "medico": self.medico,
            "especialidad": self.especialidad,
            "fecha": self.fecha.isoformat(),
            "hora": self.hora.strftime("%H:%M"),
            "motivo": self.motivo,
            "estado": self.estado,
            "creado_en": self.creado_en.isoformat(timespec="seconds"),
            "actualizado_en": self.actualizado_en.isoformat(timespec="seconds"),
        }


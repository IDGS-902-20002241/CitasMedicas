# API REST de citas médicas

Backend de la práctica Android + Flask. Implementa CRUD de citas médicas con
Flask, SQLAlchemy, Flask-Migrate, PyMySQL y MySQL de WAMP.

## 1. Crear la base en MySQL de WAMP

Abre la consola de MySQL desde WAMP y ejecuta:

```sql
CREATE DATABASE citas_medicas
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

SHOW DATABASES;
```

También puedes copiar y ejecutar el contenido del archivo `crear_base.sql`.

## 2. Preparar el proyecto en CMD

```bat
cd api_citas_medicas
py -m venv env
env\Scripts\activate
python -m pip install --upgrade pip
pip install -r requirements.txt
copy .env.example .env
```

En la configuración normal de WAMP, `root` no tiene contraseña. Si tu MySQL sí
tiene contraseña, abre `.env` y escríbela en `MYSQL_PASSWORD`.

## 3. Crear la tabla desde el ORM

```bat
flask --app run.py db init
flask --app run.py db migrate -m "Crear tabla citas"
flask --app run.py db upgrade
```

`db init` solamente se ejecuta una vez. En cambios futuros se usan únicamente
`db migrate` y `db upgrade`.

## 4. Iniciar la API

```bat
flask --app run.py run --host=0.0.0.0 --port=5000 --debug
```

Prueba en el navegador: <http://127.0.0.1:5000/api/citas>

Para comprobar que la tabla fue creada, vuelve a la consola de MySQL:

```sql
USE citas_medicas;
SHOW TABLES;
DESCRIBE citas;
SELECT * FROM citas;
```

## Rutas

| Método | Ruta | Acción |
|---|---|---|
| GET | `/api/citas` | Listar citas |
| GET | `/api/citas/1` | Consultar una cita |
| POST | `/api/citas` | Crear una cita |
| PUT | `/api/citas/1` | Editar una cita |
| DELETE | `/api/citas/1` | Eliminar una cita |
| GET | `/api/salud` | Verificar el servidor |

## JSON para registrar una cita

```json
{
  "paciente_nombre": "Ana López",
  "paciente_telefono": "4771234567",
  "paciente_correo": "ana@example.com",
  "medico": "Dra. Laura Pérez",
  "especialidad": "Medicina general",
  "fecha": "2026-08-20",
  "hora": "10:30",
  "motivo": "Dolor de cabeza",
  "estado": "PENDIENTE"
}
```

Estados permitidos: `PENDIENTE`, `CONFIRMADA`, `ATENDIDA` y `CANCELADA`.

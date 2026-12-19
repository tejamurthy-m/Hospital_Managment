"""
Localhost-only Web Server for City Care Hospital Management System.
Uses Python standard library only (http.server + sqlite3) and binds strictly to 127.0.0.1.
"""

import hashlib
import json
import os
import secrets
import sqlite3
from datetime import date
from http import cookies
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.parse import parse_qs, urlparse

HOST = "127.0.0.1"
PORT = int(os.environ.get("HMS_PORT", "8080"))
BASE_DIR = os.path.dirname(os.path.abspath(__file__))
DB_PATH = os.path.join(BASE_DIR, "hospital_management.db")
INDEX_PATH = os.path.join(BASE_DIR, "index.html")

SESSIONS: dict[str, dict[str, str]] = {}


def get_db() -> sqlite3.Connection:
    conn = sqlite3.connect(DB_PATH)
    conn.row_factory = sqlite3.Row
    conn.execute("PRAGMA foreign_keys = ON;")
    return conn


def init_db() -> None:
    """Create tables and seed sample data if the database is empty."""
    conn = get_db()
    try:
        conn.executescript(
            """
            CREATE TABLE IF NOT EXISTS users (
                user_id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT NOT NULL UNIQUE,
                password_hash TEXT NOT NULL,
                role TEXT NOT NULL DEFAULT 'staff'
            );

            CREATE TABLE IF NOT EXISTS patients (
                patient_id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                age INTEGER NOT NULL,
                gender TEXT NOT NULL,
                phone TEXT NOT NULL,
                address TEXT NOT NULL,
                disease TEXT NOT NULL
            );

            CREATE TABLE IF NOT EXISTS doctors (
                doctor_id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                specialization TEXT NOT NULL,
                phone TEXT NOT NULL,
                consultation_fee REAL NOT NULL
            );

            CREATE TABLE IF NOT EXISTS appointments (
                appointment_id INTEGER PRIMARY KEY AUTOINCREMENT,
                patient_id INTEGER NOT NULL,
                doctor_id INTEGER NOT NULL,
                appointment_date TEXT NOT NULL,
                appointment_time TEXT NOT NULL,
                status TEXT NOT NULL DEFAULT 'Scheduled'
                    CHECK (status IN ('Scheduled', 'Completed', 'Cancelled')),
                FOREIGN KEY (patient_id) REFERENCES patients(patient_id) ON DELETE RESTRICT ON UPDATE CASCADE,
                FOREIGN KEY (doctor_id) REFERENCES doctors(doctor_id) ON DELETE RESTRICT ON UPDATE CASCADE
            );

            CREATE TABLE IF NOT EXISTS bills (
                bill_id INTEGER PRIMARY KEY AUTOINCREMENT,
                patient_id INTEGER NOT NULL,
                appointment_id INTEGER NOT NULL,
                consultation_fee REAL NOT NULL,
                additional_charges REAL NOT NULL DEFAULT 0.00,
                total_amount REAL NOT NULL,
                bill_date TEXT NOT NULL,
                FOREIGN KEY (patient_id) REFERENCES patients(patient_id) ON DELETE RESTRICT ON UPDATE CASCADE,
                FOREIGN KEY (appointment_id) REFERENCES appointments(appointment_id) ON DELETE RESTRICT ON UPDATE CASCADE
            );
            """
        )

        # Migrate existing users table if role column is missing
        cols = [r[1] for r in conn.execute("PRAGMA table_info(users)").fetchall()]
        if "role" not in cols:
            conn.execute("ALTER TABLE users ADD COLUMN role TEXT NOT NULL DEFAULT 'staff'")
            conn.execute("UPDATE users SET role = 'admin' WHERE username = 'admin'")

        user_count = conn.execute("SELECT COUNT(*) FROM users").fetchone()[0]
        if user_count == 0:
            conn.executemany(
                "INSERT INTO users (username, password_hash, role) VALUES (?, ?, ?)",
                [
                    ("admin", "240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9", "admin"),
                    ("staff", "10176e7b7b24d317acfcf8d2064cfd2f24e154f7b5a96603077d5ef813d6a6b6", "staff"),
                ],
            )
            conn.executemany(
                "INSERT INTO patients (name, age, gender, phone, address, disease) VALUES (?, ?, ?, ?, ?, ?)",
                [
                    ("Aarav Sharma", 29, "Male", "9876543210", "MG Road, Bengaluru", "Seasonal Fever"),
                    ("Priya Nair", 34, "Female", "9845012345", "Indiranagar, Bengaluru", "Migraine"),
                    ("Rohan Verma", 45, "Male", "9900112233", "Jayanagar, Bengaluru", "Hypertension"),
                    ("Sneha Kulkarni", 22, "Female", "9741258963", "Koramangala, Bengaluru", "Allergic Rhinitis"),
                    ("Vikram Rao", 56, "Male", "9632587410", "Malleshwaram, Bengaluru", "Knee Joint Pain"),
                ],
            )
            conn.executemany(
                "INSERT INTO doctors (name, specialization, phone, consultation_fee) VALUES (?, ?, ?, ?)",
                [
                    ("Dr. Ananya Mehta", "General Medicine", "9880011223", 500.00),
                    ("Dr. Karthik Reddy", "Cardiology", "9880044556", 900.00),
                    ("Dr. Divya Iyer", "Neurology", "9880077889", 850.00),
                    ("Dr. Arjun Menon", "Orthopedics", "9880099001", 750.00),
                ],
            )
            conn.executemany(
                "INSERT INTO appointments (patient_id, doctor_id, appointment_date, appointment_time, status) VALUES (?, ?, ?, ?, ?)",
                [
                    (1, 1, "2026-12-18", "10:00:00", "Completed"),
                    (2, 3, "2026-12-18", "11:30:00", "Completed"),
                    (3, 2, "2026-12-20", "09:30:00", "Scheduled"),
                    (4, 1, "2026-12-20", "14:00:00", "Scheduled"),
                    (5, 4, "2026-12-17", "16:00:00", "Cancelled"),
                ],
            )
            conn.executemany(
                "INSERT INTO bills (patient_id, appointment_id, consultation_fee, additional_charges, total_amount, bill_date) VALUES (?, ?, ?, ?, ?, ?)",
                [
                    (1, 1, 500.00, 250.00, 750.00, "2026-12-18"),
                    (2, 2, 850.00, 400.00, 1250.00, "2026-12-18"),
                ],
            )
        conn.commit()
    finally:
        conn.close()


class HMSHandler(BaseHTTPRequestHandler):
    def log_message(self, format: str, *args) -> None:
        # Keep console output concise
        pass

    def _send_json(self, status: int, payload: object, extra_headers: dict[str, str] | None = None) -> None:
        body = json.dumps(payload).encode("utf-8")
        self.send_response(status)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(body)))
        self.send_header("Cache-Control", "no-store")
        if extra_headers:
            for k, v in extra_headers.items():
                self.send_header(k, v)
        self.end_headers()
        self.wfile.write(body)

    def _read_json(self) -> dict:
        length = int(self.headers.get("Content-Length", "0"))
        if length <= 0:
            return {}
        raw = self.rfile.read(length).decode("utf-8")
        return json.loads(raw) if raw else {}

    def _current_user(self) -> dict[str, str] | None:
        cookie_header = self.headers.get("Cookie", "")
        if not cookie_header:
            return None
        c = cookies.SimpleCookie()
        c.load(cookie_header)
        morsel = c.get("hms_session")
        if not morsel:
            return None
        return SESSIONS.get(morsel.value)

    def _require_auth(self) -> dict[str, str] | None:
        user = self._current_user()
        if not user:
            self._send_json(401, {"error": "Unauthorized. Please log in."})
            return None
        return user

    def _require_admin(self) -> dict[str, str] | None:
        user = self._require_auth()
        if not user:
            return None
        if user.get("role") != "admin":
            self._send_json(403, {"error": "Forbidden: Admin role required for this action."})
            return None
        return user

    def do_GET(self) -> None:
        parsed = urlparse(self.path)
        path = parsed.path
        query = parse_qs(parsed.query)

        if path == "/" or path == "/index.html":
            with open(INDEX_PATH, "rb") as f:
                data = f.read()
            self.send_response(200)
            self.send_header("Content-Type", "text/html; charset=utf-8")
            self.send_header("Content-Length", str(len(data)))
            self.end_headers()
            self.wfile.write(data)
            return

        if path == "/api/me":
            user = self._current_user()
            if not user:
                self._send_json(401, {"authenticated": False})
            else:
                self._send_json(200, {"authenticated": True, "username": user["username"], "role": user["role"]})
            return

        if not path.startswith("/api/"):
            self._send_json(404, {"error": "Not found"})
            return

        if not self._require_auth():
            return

        conn = get_db()
        try:
            if path == "/api/stats":
                stats = {
                    "total_patients": conn.execute("SELECT COUNT(*) FROM patients").fetchone()[0],
                    "total_doctors": conn.execute("SELECT COUNT(*) FROM doctors").fetchone()[0],
                    "total_appointments": conn.execute("SELECT COUNT(*) FROM appointments").fetchone()[0],
                    "completed_appointments": conn.execute(
                        "SELECT COUNT(*) FROM appointments WHERE status = 'Completed'"
                    ).fetchone()[0],
                    "total_revenue": float(
                        conn.execute("SELECT COALESCE(SUM(total_amount), 0) FROM bills").fetchone()[0]
                    ),
                }
                self._send_json(200, stats)

            elif path == "/api/patients":
                q = query.get("q", [""])[0].strip()
                if q:
                    like = f"%{q}%"
                    rows = conn.execute(
                        "SELECT * FROM patients WHERE name LIKE ? OR phone LIKE ? OR disease LIKE ? ORDER BY patient_id DESC",
                        (like, like, like),
                    ).fetchall()
                else:
                    rows = conn.execute("SELECT * FROM patients ORDER BY patient_id DESC").fetchall()
                self._send_json(200, [dict(r) for r in rows])

            elif path == "/api/doctors":
                q = query.get("q", [""])[0].strip()
                if q:
                    like = f"%{q}%"
                    rows = conn.execute(
                        "SELECT * FROM doctors WHERE name LIKE ? OR specialization LIKE ? OR phone LIKE ? ORDER BY doctor_id DESC",
                        (like, like, like),
                    ).fetchall()
                else:
                    rows = conn.execute("SELECT * FROM doctors ORDER BY doctor_id DESC").fetchall()
                self._send_json(200, [dict(r) for r in rows])

            elif path == "/api/appointments":
                rows = conn.execute(
                    """
                    SELECT a.*, p.name AS patient_name, d.name AS doctor_name,
                           d.specialization AS specialization, d.consultation_fee AS consultation_fee
                    FROM appointments a
                    JOIN patients p ON a.patient_id = p.patient_id
                    JOIN doctors d ON a.doctor_id = d.doctor_id
                    ORDER BY a.appointment_date DESC, a.appointment_time DESC, a.appointment_id DESC
                    """
                ).fetchall()
                self._send_json(200, [dict(r) for r in rows])

            elif path == "/api/bills":
                rows = conn.execute(
                    """
                    SELECT b.*, p.name AS patient_name, d.name AS doctor_name,
                           a.appointment_date AS appointment_date
                    FROM bills b
                    JOIN patients p ON b.patient_id = p.patient_id
                    JOIN appointments a ON b.appointment_id = a.appointment_id
                    JOIN doctors d ON a.doctor_id = d.doctor_id
                    ORDER BY b.bill_id DESC
                    """
                ).fetchall()
                self._send_json(200, [dict(r) for r in rows])

            else:
                self._send_json(404, {"error": "Unknown endpoint"})
        finally:
            conn.close()

    def do_POST(self) -> None:
        path = urlparse(self.path).path
        data = self._read_json()

        if path == "/api/login":
            username = str(data.get("username", "")).strip()
            password = str(data.get("password", ""))
            if not username or not password:
                self._send_json(400, {"error": "Username and password are required."})
                return
            pw_hash = hashlib.sha256(password.encode("utf-8")).hexdigest()
            conn = get_db()
            try:
                row = conn.execute(
                    "SELECT username, role FROM users WHERE username = ? AND password_hash = ?",
                    (username, pw_hash),
                ).fetchone()
            finally:
                conn.close()
            if not row:
                self._send_json(401, {"error": "Invalid username or password."})
                return
            token = secrets.token_hex(24)
            SESSIONS[token] = {"username": row["username"], "role": row["role"]}
            self._send_json(
                200,
                {"username": row["username"], "role": row["role"]},
                {"Set-Cookie": f"hms_session={token}; HttpOnly; Path=/; SameSite=Lax"},
            )
            return

        if path == "/api/logout":
            cookie_header = self.headers.get("Cookie", "")
            if cookie_header:
                c = cookies.SimpleCookie()
                c.load(cookie_header)
                if "hms_session" in c:
                    SESSIONS.pop(c["hms_session"].value, None)
            self._send_json(
                200,
                {"ok": True},
                {"Set-Cookie": "hms_session=; HttpOnly; Path=/; Max-Age=0"},
            )
            return

        if not self._require_auth():
            return

        conn = get_db()
        try:
            if path == "/api/patients":
                name = str(data.get("name", "")).strip()
                age = int(data.get("age", 0))
                gender = str(data.get("gender", "")).strip()
                phone = str(data.get("phone", "")).strip()
                address = str(data.get("address", "")).strip()
                disease = str(data.get("disease", "")).strip()
                if not all([name, gender, phone, address, disease]) or age <= 0 or age > 150:
                    self._send_json(400, {"error": "All patient fields are required and age must be 1-150."})
                    return
                cur = conn.execute(
                    "INSERT INTO patients (name, age, gender, phone, address, disease) VALUES (?, ?, ?, ?, ?, ?)",
                    (name, age, gender, phone, address, disease),
                )
                conn.commit()
                self._send_json(201, {"patient_id": cur.lastrowid})

            elif path == "/api/doctors":
                if self._current_user().get("role") != "admin":
                    self._send_json(403, {"error": "Forbidden: Only admins can add doctors."})
                    return
                name = str(data.get("name", "")).strip()
                spec = str(data.get("specialization", "")).strip()
                phone = str(data.get("phone", "")).strip()
                fee = float(data.get("consultation_fee", -1))
                if not all([name, spec, phone]) or fee < 0:
                    self._send_json(400, {"error": "All doctor fields are required and fee must be >= 0."})
                    return
                cur = conn.execute(
                    "INSERT INTO doctors (name, specialization, phone, consultation_fee) VALUES (?, ?, ?, ?)",
                    (name, spec, phone, fee),
                )
                conn.commit()
                self._send_json(201, {"doctor_id": cur.lastrowid})

            elif path == "/api/appointments":
                patient_id = int(data.get("patient_id", 0))
                doctor_id = int(data.get("doctor_id", 0))
                appt_date = str(data.get("appointment_date", "")).strip()
                appt_time = str(data.get("appointment_time", "")).strip()
                status = str(data.get("status", "Scheduled")).strip() or "Scheduled"
                if patient_id <= 0 or doctor_id <= 0 or not appt_date or not appt_time:
                    self._send_json(400, {"error": "Patient, doctor, date, and time are required."})
                    return
                if len(appt_time) == 5:
                    appt_time += ":00"
                cur = conn.execute(
                    "INSERT INTO appointments (patient_id, doctor_id, appointment_date, appointment_time, status) VALUES (?, ?, ?, ?, ?)",
                    (patient_id, doctor_id, appt_date, appt_time, status),
                )
                conn.commit()
                self._send_json(201, {"appointment_id": cur.lastrowid})

            elif path == "/api/bills":
                appointment_id = int(data.get("appointment_id", 0))
                additional_charges = float(data.get("additional_charges", 0))
                bill_date = str(data.get("bill_date", "")).strip() or date.today().isoformat()
                if appointment_id <= 0 or additional_charges < 0:
                    self._send_json(400, {"error": "Valid appointment and non-negative additional charges are required."})
                    return
                appt = conn.execute(
                    """
                    SELECT a.patient_id, d.consultation_fee
                    FROM appointments a
                    JOIN doctors d ON a.doctor_id = d.doctor_id
                    WHERE a.appointment_id = ?
                    """,
                    (appointment_id,),
                ).fetchone()
                if not appt:
                    self._send_json(404, {"error": "Appointment not found."})
                    return
                consultation_fee = float(appt["consultation_fee"])
                total_amount = consultation_fee + additional_charges
                cur = conn.execute(
                    """
                    INSERT INTO bills (patient_id, appointment_id, consultation_fee, additional_charges, total_amount, bill_date)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """,
                    (appt["patient_id"], appointment_id, consultation_fee, additional_charges, total_amount, bill_date),
                )
                conn.execute(
                    "UPDATE appointments SET status = 'Completed' WHERE appointment_id = ?",
                    (appointment_id,),
                )
                conn.commit()
                self._send_json(201, {"bill_id": cur.lastrowid, "total_amount": total_amount})

            else:
                self._send_json(404, {"error": "Unknown endpoint"})
        except (ValueError, sqlite3.IntegrityError) as exc:
            self._send_json(400, {"error": str(exc)})
        finally:
            conn.close()

    def do_PUT(self) -> None:
        if not self._require_auth():
            return
        path = urlparse(self.path).path
        data = self._read_json()
        parts = [p for p in path.split("/") if p]
        if len(parts) != 3 or parts[0] != "api":
            self._send_json(404, {"error": "Unknown endpoint"})
            return
        resource, item_id = parts[1], int(parts[2])

        conn = get_db()
        try:
            if resource == "patients":
                conn.execute(
                    "UPDATE patients SET name=?, age=?, gender=?, phone=?, address=?, disease=? WHERE patient_id=?",
                    (
                        str(data["name"]).strip(),
                        int(data["age"]),
                        str(data["gender"]).strip(),
                        str(data["phone"]).strip(),
                        str(data["address"]).strip(),
                        str(data["disease"]).strip(),
                        item_id,
                    ),
                )
            elif resource == "doctors":
                if self._current_user().get("role") != "admin":
                    self._send_json(403, {"error": "Forbidden: Only admins can edit doctors."})
                    return
                conn.execute(
                    "UPDATE doctors SET name=?, specialization=?, phone=?, consultation_fee=? WHERE doctor_id=?",
                    (
                        str(data["name"]).strip(),
                        str(data["specialization"]).strip(),
                        str(data["phone"]).strip(),
                        float(data["consultation_fee"]),
                        item_id,
                    ),
                )
            elif resource == "appointments":
                status = str(data.get("status", "")).strip()
                if status not in ("Scheduled", "Completed", "Cancelled"):
                    self._send_json(400, {"error": "Invalid status."})
                    return
                conn.execute(
                    "UPDATE appointments SET status=? WHERE appointment_id=?",
                    (status, item_id),
                )
            else:
                self._send_json(404, {"error": "Unknown resource"})
                return
            conn.commit()
            self._send_json(200, {"ok": True})
        except (KeyError, ValueError, sqlite3.IntegrityError) as exc:
            self._send_json(400, {"error": str(exc)})
        finally:
            conn.close()

    def do_DELETE(self) -> None:
        if not self._require_admin():
            return
        path = urlparse(self.path).path
        parts = [p for p in path.split("/") if p]
        if len(parts) != 3 or parts[0] != "api":
            self._send_json(404, {"error": "Unknown endpoint"})
            return
        resource, item_id = parts[1], int(parts[2])

        table_pk = {
            "patients": ("patients", "patient_id"),
            "doctors": ("doctors", "doctor_id"),
            "appointments": ("appointments", "appointment_id"),
            "bills": ("bills", "bill_id"),
        }.get(resource)

        if not table_pk:
            self._send_json(404, {"error": "Unknown resource"})
            return

        table, pk = table_pk
        conn = get_db()
        try:
            conn.execute(f"DELETE FROM {table} WHERE {pk} = ?", (item_id,))
            conn.commit()
            self._send_json(200, {"ok": True})
        except sqlite3.IntegrityError:
            self._send_json(409, {"error": "Cannot delete record because it is referenced by other records."})
        finally:
            conn.close()


def main() -> None:
    init_db()
    server = ThreadingHTTPServer((HOST, PORT), HMSHandler)
    print(f"City Care Hospital Management System running at http://{HOST}:{PORT}")
    print("Press Ctrl+C to stop.")
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        pass
    finally:
        server.server_close()


if __name__ == "__main__":
    main()

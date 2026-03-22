import sqlite3
from datetime import datetime

class DatabaseManager:
    def __init__(self, db_name="data/app_data.db"):
        self.conn = sqlite3.connect(db_name, check_same_thread=False)
        self.cursor = self.conn.cursor()
        self._create_tables()

    def _create_tables(self):
        # Tabla para Notas y Calendario
        self.cursor.execute('''CREATE TABLE IF NOT EXISTS notes 
                            (id INTEGER PRIMARY KEY, date TEXT, content TEXT)''')
        
        # Tabla para Planner Diario (Activo)
        self.cursor.execute('''CREATE TABLE IF NOT EXISTS planner 
                            (id INTEGER PRIMARY KEY, task TEXT, completed INTEGER)''')
        
        # Tabla para Historial (Tareas finalizadas de días anteriores)
        self.cursor.execute('''CREATE TABLE IF NOT EXISTS history 
                            (id INTEGER PRIMARY KEY, date TEXT, task TEXT, status INTEGER)''')
        
        # Tabla para Seguimiento de Agua y Perro
        self.cursor.execute('''CREATE TABLE IF NOT EXISTS reminders 
                            (id INTEGER PRIMARY KEY, type TEXT, count INTEGER, last_update TEXT)''')
        self.conn.commit()

    def reset_daily_planner(self):
        # Mueve lo actual al historial antes de borrar
        today = datetime.now().strftime("%Y-%m-%d")
        self.cursor.execute("SELECT task, completed FROM planner")
        tasks = self.cursor.fetchall()
        
        for task in tasks:
            self.cursor.execute("INSERT INTO history (date, task, status) VALUES (?, ?, ?)", 
                                (today, task[0], task[1]))
        
        self.cursor.execute("DELETE FROM planner")
        self.cursor.execute("UPDATE reminders SET count = 0")
        self.conn.commit()

    def close(self):
        self.conn.close()
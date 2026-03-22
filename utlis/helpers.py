import datetime
from data.database import DatabaseManager

class AppAutomation:
    def __init__(self):
        self.db = DatabaseManager()

    def check_daily_reset(self):
        """Verifica si es un nuevo día para reiniciar el planner e historial"""
        today = datetime.datetime.now().strftime("%Y-%m-%d")
        
        # Consultamos la última actualización de los recordatorios (usada como marca de tiempo)
        self.db.cursor.execute("SELECT last_update FROM reminders WHERE id=1")
        last_date_row = self.db.cursor.fetchone()
        last_date = last_date_row[0] if last_date_row else None

        if last_date and last_date != today:
            # Es un nuevo día: Ejecutamos el guardado en historial y limpieza
            self.db.reset_daily_planner()
            
            # Actualizamos la marca de tiempo para el nuevo día
            self.db.cursor.execute(
                "UPDATE reminders SET last_update = ? WHERE id IN (1, 2)", 
                (today,)
            )
            self.db.conn.commit()
            return True # Indica que hubo un reset
            
        elif not last_date:
            # Primera vez que se usa la app: Inicializamos fechas
            self.db.cursor.execute("INSERT OR IGNORE INTO reminders (id, type, count, last_update) VALUES (1, 'water', 0, ?)", (today,))
            self.db.cursor.execute("INSERT OR IGNORE INTO reminders (id, type, count, last_update) VALUES (2, 'dog', 0, ?)", (today,))
            self.db.conn.commit()
            
        return False